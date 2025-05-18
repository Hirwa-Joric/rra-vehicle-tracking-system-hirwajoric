package rw.rra.vehiclesystem.vehicletrackerhirwajoric.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.PlateNumberRequestDto;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.PlateNumberResponseDto;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.VehicleOwnerResponseDto;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.exception.ResourceNotFoundException;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.PlateNumber;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.PlateNumber.PlateStatus;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.VehicleOwner;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.repository.PlateNumberRepository;

@Service
public class PlateNumberService {
    private static final Logger logger = LoggerFactory.getLogger(PlateNumberService.class);

    @Autowired
    private PlateNumberRepository plateNumberRepository;

    @Autowired
    private VehicleOwnerService vehicleOwnerService;

    public PlateNumberResponseDto registerPlateNumber(PlateNumberRequestDto requestDto) {
        logger.info("Registering new plate number: {}", requestDto.getPlateNumberString());
        
        // Check if plate number already exists
        if (plateNumberRepository.findByPlateNumberString(requestDto.getPlateNumberString()).isPresent()) {
            logger.error("Plate number {} already exists", requestDto.getPlateNumberString());
            throw new IllegalArgumentException("Plate number already exists");
        }
        
        // Get the vehicle owner
        VehicleOwnerResponseDto ownerResponseDto = vehicleOwnerService.getOwnerByNationalId(requestDto.getOwnerNationalId());
        VehicleOwner owner = new VehicleOwner();
        owner.setId(ownerResponseDto.getId());
        owner.setOwnerNames(ownerResponseDto.getOwnerNames());
        owner.setNationalId(ownerResponseDto.getNationalId());
        owner.setPhoneNumber(ownerResponseDto.getPhoneNumber());
        owner.setAddress(ownerResponseDto.getAddress());
        
        // Create the plate number
        PlateNumber plateNumber = new PlateNumber();
        plateNumber.setPlateNumberString(requestDto.getPlateNumberString());
        plateNumber.setIssuedDate(requestDto.getIssuedDate());
        plateNumber.setStatus(PlateStatus.AVAILABLE); // New plate numbers are initially available
        plateNumber.setOwner(owner);
        
        // Save the plate number
        PlateNumber savedPlateNumber = plateNumberRepository.save(plateNumber);
        logger.info("Plate number registered successfully with ID: {}", savedPlateNumber.getId());
        
        // Return the response DTO
        return mapToResponseDto(savedPlateNumber);
    }

    public Page<PlateNumberResponseDto> getPlateNumbersByOwner(String ownerNationalId, Pageable pageable) {
        logger.info("Getting plate numbers for owner with national ID: {}", ownerNationalId);
        
        // Get the vehicle owner
        VehicleOwnerResponseDto ownerResponseDto = vehicleOwnerService.getOwnerByNationalId(ownerNationalId);
        VehicleOwner owner = new VehicleOwner();
        owner.setId(ownerResponseDto.getId());
        
        // Return the plate numbers
        return plateNumberRepository.findByOwner(owner, pageable)
                .map(this::mapToResponseDto);
    }

    public Page<PlateNumberResponseDto> getAvailablePlateNumbersByOwner(String ownerNationalId, Pageable pageable) {
        logger.info("Getting available plate numbers for owner with national ID: {}", ownerNationalId);
        
        // Get the vehicle owner
        VehicleOwnerResponseDto ownerResponseDto = vehicleOwnerService.getOwnerByNationalId(ownerNationalId);
        VehicleOwner owner = new VehicleOwner();
        owner.setId(ownerResponseDto.getId());
        
        // Return the available plate numbers
        return plateNumberRepository.findByOwnerAndStatus(owner, PlateStatus.AVAILABLE, pageable)
                .map(this::mapToResponseDto);
    }

    public PlateNumberResponseDto getPlateNumberByPlateNumberString(String plateNumberString) {
        logger.info("Getting plate number: {}", plateNumberString);
        
        return plateNumberRepository.findByPlateNumberString(plateNumberString)
                .map(this::mapToResponseDto)
                .orElseThrow(() -> new ResourceNotFoundException("Plate number not found: " + plateNumberString));
    }

    private PlateNumberResponseDto mapToResponseDto(PlateNumber plateNumber) {
        VehicleOwnerResponseDto ownerDto = new VehicleOwnerResponseDto();
        ownerDto.setId(plateNumber.getOwner().getId());
        ownerDto.setOwnerNames(plateNumber.getOwner().getOwnerNames());
        ownerDto.setNationalId(plateNumber.getOwner().getNationalId());
        ownerDto.setPhoneNumber(plateNumber.getOwner().getPhoneNumber());
        ownerDto.setAddress(plateNumber.getOwner().getAddress());
        
        PlateNumberResponseDto responseDto = new PlateNumberResponseDto();
        responseDto.setId(plateNumber.getId());
        responseDto.setPlateNumberString(plateNumber.getPlateNumberString());
        responseDto.setIssuedDate(plateNumber.getIssuedDate());
        responseDto.setStatus(plateNumber.getStatus());
        responseDto.setOwner(ownerDto);
        
        return responseDto;
    }
} 