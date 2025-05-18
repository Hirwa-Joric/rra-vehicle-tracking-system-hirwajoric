package rw.rra.vehiclesystem.vehicletrackerhirwajoric.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.PlateNumberResponseDto;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.VehicleOwnerResponseDto;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.VehicleRequestDto;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.VehicleResponseDto;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.VehicleTransferRequestDto;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.exception.ResourceNotFoundException;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.PlateNumber;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.PlateNumber.PlateStatus;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.Vehicle;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.VehicleOwner;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.VehicleTransferLog;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.repository.PlateNumberRepository;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.repository.VehicleOwnerRepository;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.repository.VehicleRepository;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.repository.VehicleTransferLogRepository;

import java.time.LocalDateTime;

@Service
public class VehicleService {
    private static final Logger logger = LoggerFactory.getLogger(VehicleService.class);

    @Autowired
    private VehicleRepository vehicleRepository;

    @Autowired
    private VehicleOwnerRepository vehicleOwnerRepository;

    @Autowired
    private PlateNumberRepository plateNumberRepository;

    @Autowired
    private VehicleTransferLogRepository transferLogRepository;

    @Autowired
    private VehicleOwnerService vehicleOwnerService;

    @Autowired
    private PlateNumberService plateNumberService;

    @Transactional
    public VehicleResponseDto registerVehicle(VehicleRequestDto requestDto) {
        logger.info("Registering new vehicle with chassis number: {}", requestDto.getChassisNumber());
        
        // Check if vehicle with same chassis number already exists
        if (vehicleRepository.findByChassisNumber(requestDto.getChassisNumber()).isPresent()) {
            logger.error("Vehicle with chassis number {} already exists", requestDto.getChassisNumber());
            throw new IllegalArgumentException("Vehicle with this chassis number already exists");
        }

        // Get the owner
        VehicleOwner owner = vehicleOwnerRepository.findByNationalId(requestDto.getOwnerNationalId())
                .orElseThrow(() -> new ResourceNotFoundException("Owner not found with national ID: " + requestDto.getOwnerNationalId()));

        // Get the plate number
        PlateNumber plateNumber = plateNumberRepository.findByPlateNumberString(requestDto.getPlateNumberString())
                .orElseThrow(() -> new ResourceNotFoundException("Plate number not found: " + requestDto.getPlateNumberString()));

        // Verify plate number belongs to this owner and is available
        if (!plateNumber.getOwner().getId().equals(owner.getId())) {
            logger.error("Plate number {} does not belong to owner with ID {}", plateNumber.getPlateNumberString(), owner.getId());
            throw new IllegalArgumentException("Plate number does not belong to this owner");
        }

        if (plateNumber.getStatus() != PlateStatus.AVAILABLE) {
            logger.error("Plate number {} is not available", plateNumber.getPlateNumberString());
            throw new IllegalArgumentException("Plate number is not available (already in use)");
        }

        // Create the vehicle
        Vehicle vehicle = new Vehicle();
        vehicle.setChassisNumber(requestDto.getChassisNumber());
        vehicle.setManufactureCompany(requestDto.getManufactureCompany());
        vehicle.setManufactureYear(requestDto.getManufactureYear());
        vehicle.setPrice(requestDto.getPrice());
        vehicle.setModelName(requestDto.getModelName());
        vehicle.setCurrentOwner(owner);
        vehicle.setCurrentPlateNumber(plateNumber);

        // Update plate number status
        plateNumber.setStatus(PlateStatus.IN_USE);
        plateNumberRepository.save(plateNumber);

        // Save the vehicle
        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        logger.info("Vehicle registered successfully with ID: {}", savedVehicle.getId());

        // Create a transfer log (initial registration)
        VehicleTransferLog transferLog = new VehicleTransferLog();
        transferLog.setTransferDate(LocalDateTime.now());
        transferLog.setVehicle(savedVehicle);
        transferLog.setPreviousOwner(null); // No previous owner for a new registration
        transferLog.setNewOwner(owner);
        transferLog.setPreviousPlateNumber(null); // No previous plate for a new registration
        transferLog.setNewPlateNumber(plateNumber.getPlateNumberString());
        transferLog.setPurchaseAmount(requestDto.getPrice());
        transferLogRepository.save(transferLog);
        logger.info("Vehicle transfer log created for initial registration, log ID: {}", transferLog.getId());

        // Return response
        return mapToResponseDto(savedVehicle);
    }

    @Transactional
    public VehicleResponseDto transferVehicle(VehicleTransferRequestDto requestDto) {
        logger.info("Transferring vehicle with chassis number: {} to new owner with national ID: {}", 
                requestDto.getChassisNumber(), requestDto.getNewOwnerNationalId());

        // Get the vehicle
        Vehicle vehicle = vehicleRepository.findByChassisNumber(requestDto.getChassisNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with chassis number: " + requestDto.getChassisNumber()));

        // Get the new owner
        VehicleOwner newOwner = vehicleOwnerRepository.findByNationalId(requestDto.getNewOwnerNationalId())
                .orElseThrow(() -> new ResourceNotFoundException("New owner not found with national ID: " + requestDto.getNewOwnerNationalId()));

        // Get the new plate number
        PlateNumber newPlateNumber = plateNumberRepository.findByPlateNumberString(requestDto.getNewPlateNumberString())
                .orElseThrow(() -> new ResourceNotFoundException("New plate number not found: " + requestDto.getNewPlateNumberString()));

        // Verify new plate number belongs to new owner and is available
        if (!newPlateNumber.getOwner().getId().equals(newOwner.getId())) {
            logger.error("New plate number {} does not belong to new owner with ID {}", newPlateNumber.getPlateNumberString(), newOwner.getId());
            throw new IllegalArgumentException("New plate number does not belong to the new owner");
        }

        if (newPlateNumber.getStatus() != PlateStatus.AVAILABLE) {
            logger.error("New plate number {} is not available", newPlateNumber.getPlateNumberString());
            throw new IllegalArgumentException("New plate number is not available (already in use)");
        }

        // Store old values for the transfer log
        VehicleOwner previousOwner = vehicle.getCurrentOwner();
        PlateNumber previousPlateNumber = vehicle.getCurrentPlateNumber();
        String previousPlateNumberString = previousPlateNumber.getPlateNumberString();

        // Update the previous plate number status to AVAILABLE
        previousPlateNumber.setStatus(PlateStatus.AVAILABLE);
        plateNumberRepository.save(previousPlateNumber);
        logger.info("Previous plate number {} status set to AVAILABLE", previousPlateNumberString);

        // Update the new plate number status to IN_USE
        newPlateNumber.setStatus(PlateStatus.IN_USE);
        plateNumberRepository.save(newPlateNumber);
        logger.info("New plate number {} status set to IN_USE", newPlateNumber.getPlateNumberString());

        // Update the vehicle
        vehicle.setCurrentOwner(newOwner);
        vehicle.setCurrentPlateNumber(newPlateNumber);
        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        logger.info("Vehicle transferred successfully, new owner ID: {}, new plate number: {}", 
                newOwner.getId(), newPlateNumber.getPlateNumberString());

        // Create a transfer log
        VehicleTransferLog transferLog = new VehicleTransferLog();
        transferLog.setTransferDate(LocalDateTime.now());
        transferLog.setVehicle(updatedVehicle);
        transferLog.setPreviousOwner(previousOwner);
        transferLog.setNewOwner(newOwner);
        transferLog.setPreviousPlateNumber(previousPlateNumberString);
        transferLog.setNewPlateNumber(newPlateNumber.getPlateNumberString());
        transferLog.setPurchaseAmount(requestDto.getPurchaseAmount());
        transferLogRepository.save(transferLog);
        logger.info("Vehicle transfer log created, log ID: {}", transferLog.getId());

        // Return response
        return mapToResponseDto(updatedVehicle);
    }

    public Page<VehicleResponseDto> getAllVehicles(Pageable pageable) {
        logger.info("Getting all vehicles with pagination");
        return vehicleRepository.findAll(pageable)
                .map(this::mapToResponseDto);
    }

    public Page<VehicleResponseDto> searchVehiclesByOwnerNationalId(String nationalId, Pageable pageable) {
        logger.info("Searching vehicles by owner's national ID: {}", nationalId);
        return vehicleRepository.findByCurrentOwner_NationalId(nationalId, pageable)
                .map(this::mapToResponseDto);
    }

    public Page<VehicleResponseDto> searchVehiclesByPlateNumber(String plateNumberString, Pageable pageable) {
        logger.info("Searching vehicles by plate number: {}", plateNumberString);
        return vehicleRepository.findByCurrentPlateNumber_PlateNumberString(plateNumberString, pageable)
                .map(this::mapToResponseDto);
    }

    public VehicleResponseDto getVehicleByChassisNumber(String chassisNumber) {
        logger.info("Getting vehicle by chassis number: {}", chassisNumber);
        return vehicleRepository.findByChassisNumber(chassisNumber)
                .map(this::mapToResponseDto)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle not found with chassis number: " + chassisNumber));
    }

    public Page<Object> getVehicleOwnershipHistory(String identifier, String type, Pageable pageable) {
        logger.info("Getting vehicle ownership history for {} by {}", type, identifier);
        
        switch (type.toLowerCase()) {
            case "chassis":
                // Get history directly via chassis number
                return transferLogRepository.findByVehicle_ChassisNumberOrderByTransferDateDesc(identifier, pageable)
                        .map(log -> mapTransferLogToHistory(log));
            case "plate":
                // Get history for either current plate number or previous plate number
                return transferLogRepository.findByNewPlateNumberOrderByTransferDateDesc(identifier, pageable)
                        .map(log -> mapTransferLogToHistory(log));
            default:
                throw new IllegalArgumentException("Invalid search type. Must be 'chassis' or 'plate'");
        }
    }

    private Object mapTransferLogToHistory(VehicleTransferLog log) {
        // This would typically return a more structured DTO for ownership history
        // Simplified version for brevity
        return new Object() {
            public String getChassisNumber() {
                return log.getVehicle().getChassisNumber();
            }
            
            public String getTransferDate() {
                return log.getTransferDate().toString();
            }
            
            public String getPreviousOwnerName() {
                return log.getPreviousOwner() != null ? log.getPreviousOwner().getOwnerNames() : "Initial Registration";
            }
            
            public String getPreviousOwnerNationalId() {
                return log.getPreviousOwner() != null ? log.getPreviousOwner().getNationalId() : null;
            }
            
            public String getNewOwnerName() {
                return log.getNewOwner().getOwnerNames();
            }
            
            public String getNewOwnerNationalId() {
                return log.getNewOwner().getNationalId();
            }
            
            public String getPreviousPlateNumber() {
                return log.getPreviousPlateNumber();
            }
            
            public String getNewPlateNumber() {
                return log.getNewPlateNumber();
            }
            
            public Double getPurchaseAmount() {
                return log.getPurchaseAmount();
            }
        };
    }

    private VehicleResponseDto mapToResponseDto(Vehicle vehicle) {
        VehicleOwnerResponseDto ownerDto = new VehicleOwnerResponseDto();
        ownerDto.setId(vehicle.getCurrentOwner().getId());
        ownerDto.setOwnerNames(vehicle.getCurrentOwner().getOwnerNames());
        ownerDto.setNationalId(vehicle.getCurrentOwner().getNationalId());
        ownerDto.setPhoneNumber(vehicle.getCurrentOwner().getPhoneNumber());
        ownerDto.setAddress(vehicle.getCurrentOwner().getAddress());
        
        PlateNumberResponseDto plateNumberDto = new PlateNumberResponseDto();
        plateNumberDto.setId(vehicle.getCurrentPlateNumber().getId());
        plateNumberDto.setPlateNumberString(vehicle.getCurrentPlateNumber().getPlateNumberString());
        plateNumberDto.setIssuedDate(vehicle.getCurrentPlateNumber().getIssuedDate());
        plateNumberDto.setStatus(vehicle.getCurrentPlateNumber().getStatus());
        // Not setting the owner in plate to avoid circular reference
        
        VehicleResponseDto responseDto = new VehicleResponseDto();
        responseDto.setId(vehicle.getId());
        responseDto.setChassisNumber(vehicle.getChassisNumber());
        responseDto.setManufactureCompany(vehicle.getManufactureCompany());
        responseDto.setManufactureYear(vehicle.getManufactureYear());
        responseDto.setPrice(vehicle.getPrice());
        responseDto.setModelName(vehicle.getModelName());
        responseDto.setCurrentOwner(ownerDto);
        responseDto.setCurrentPlateNumber(plateNumberDto);
        
        return responseDto;
    }
} 