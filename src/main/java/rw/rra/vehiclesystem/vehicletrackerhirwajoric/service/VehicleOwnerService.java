package rw.rra.vehiclesystem.vehicletrackerhirwajoric.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.VehicleOwnerRequestDto;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.VehicleOwnerResponseDto;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.exception.ResourceNotFoundException;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.VehicleOwner;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.repository.VehicleOwnerRepository;

@Service
public class VehicleOwnerService {
    private static final Logger logger = LoggerFactory.getLogger(VehicleOwnerService.class);

    @Autowired
    private VehicleOwnerRepository vehicleOwnerRepository;

    public VehicleOwnerResponseDto registerOwner(VehicleOwnerRequestDto requestDto) {
        logger.info("Registering vehicle owner with national ID: {}", requestDto.getNationalId());
        
        // Check if owner with same national ID already exists
        if (vehicleOwnerRepository.findByNationalId(requestDto.getNationalId()).isPresent()) {
            logger.error("Owner with national ID {} already exists", requestDto.getNationalId());
            throw new IllegalArgumentException("Owner with this national ID already exists");
        }
        
        // Map DTO to entity
        VehicleOwner vehicleOwner = new VehicleOwner();
        vehicleOwner.setOwnerNames(requestDto.getOwnerNames());
        vehicleOwner.setNationalId(requestDto.getNationalId());
        vehicleOwner.setPhoneNumber(requestDto.getPhoneNumber());
        vehicleOwner.setAddress(requestDto.getAddress());
        
        // Save owner
        VehicleOwner savedOwner = vehicleOwnerRepository.save(vehicleOwner);
        logger.info("Vehicle owner registered successfully with ID: {}", savedOwner.getId());
        
        // Map entity to response DTO
        return mapToResponseDto(savedOwner);
    }

    public Page<VehicleOwnerResponseDto> getAllOwners(Pageable pageable) {
        logger.info("Retrieving all vehicle owners with pagination");
        return vehicleOwnerRepository.findAll(pageable)
                .map(this::mapToResponseDto);
    }

    public Page<VehicleOwnerResponseDto> searchOwners(String nationalId, String phoneNumber, Pageable pageable) {
        logger.info("Searching vehicle owners by nationalId: {} or phoneNumber: {}", nationalId, phoneNumber);
        
        if (nationalId != null && !nationalId.isEmpty()) {
            return vehicleOwnerRepository.findByNationalIdContaining(nationalId, pageable)
                    .map(this::mapToResponseDto);
        } else if (phoneNumber != null && !phoneNumber.isEmpty()) {
            return vehicleOwnerRepository.findByPhoneNumberContaining(phoneNumber, pageable)
                    .map(this::mapToResponseDto);
        } else {
            return getAllOwners(pageable);
        }
    }

    public VehicleOwnerResponseDto getOwnerById(Long id) {
        logger.info("Retrieving vehicle owner with ID: {}", id);
        return vehicleOwnerRepository.findById(id)
                .map(this::mapToResponseDto)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle owner not found with id: " + id));
    }

    public VehicleOwnerResponseDto getOwnerByNationalId(String nationalId) {
        logger.info("Retrieving vehicle owner with national ID: {}", nationalId);
        return vehicleOwnerRepository.findByNationalId(nationalId)
                .map(this::mapToResponseDto)
                .orElseThrow(() -> new ResourceNotFoundException("Vehicle owner not found with national ID: " + nationalId));
    }

    private VehicleOwnerResponseDto mapToResponseDto(VehicleOwner vehicleOwner) {
        VehicleOwnerResponseDto responseDto = new VehicleOwnerResponseDto();
        responseDto.setId(vehicleOwner.getId());
        responseDto.setOwnerNames(vehicleOwner.getOwnerNames());
        responseDto.setNationalId(vehicleOwner.getNationalId());
        responseDto.setPhoneNumber(vehicleOwner.getPhoneNumber());
        responseDto.setAddress(vehicleOwner.getAddress());
        return responseDto;
    }
} 