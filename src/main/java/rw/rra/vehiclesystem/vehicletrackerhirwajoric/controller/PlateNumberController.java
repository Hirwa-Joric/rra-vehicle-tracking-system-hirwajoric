package rw.rra.vehiclesystem.vehicletrackerhirwajoric.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.PlateNumberRequestDto;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.PlateNumberResponseDto;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.service.PlateNumberService;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/plates")
@Tag(name = "Plate Numbers", description = "Plate Numbers management APIs")
@PreAuthorize("hasRole('ADMIN')")
public class PlateNumberController {
    @Autowired
    private PlateNumberService plateNumberService;

    @PostMapping
    @Operation(summary = "Register plate number", description = "Create a new plate number for an owner")
    @ApiResponse(responseCode = "200", description = "Plate number registered successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input or plate number already exists")
    @ApiResponse(responseCode = "404", description = "Owner not found")
    public ResponseEntity<PlateNumberResponseDto> registerPlateNumber(@Valid @RequestBody PlateNumberRequestDto requestDto) {
        return ResponseEntity.ok(plateNumberService.registerPlateNumber(requestDto));
    }

    @GetMapping("/owner/{nationalId}")
    @Operation(summary = "Get plate numbers by owner", description = "Retrieve all plate numbers for a specific owner")
    @ApiResponse(responseCode = "200", description = "Plate numbers retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Owner not found")
    public ResponseEntity<Page<PlateNumberResponseDto>> getPlateNumbersByOwner(
            @PathVariable String nationalId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(plateNumberService.getPlateNumbersByOwner(nationalId, pageable));
    }

    @GetMapping("/owner/{nationalId}/available")
    @Operation(summary = "Get available plate numbers by owner", description = "Retrieve all available plate numbers for a specific owner")
    @ApiResponse(responseCode = "200", description = "Available plate numbers retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Owner not found")
    public ResponseEntity<Page<PlateNumberResponseDto>> getAvailablePlateNumbersByOwner(
            @PathVariable String nationalId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(plateNumberService.getAvailablePlateNumbersByOwner(nationalId, pageable));
    }

    @GetMapping("/{plateNumberString}")
    @Operation(summary = "Get plate number by plate number string", description = "Retrieve a plate number by its plate number string")
    @ApiResponse(responseCode = "200", description = "Plate number retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Plate number not found")
    public ResponseEntity<PlateNumberResponseDto> getPlateNumberByPlateNumberString(@PathVariable String plateNumberString) {
        return ResponseEntity.ok(plateNumberService.getPlateNumberByPlateNumberString(plateNumberString));
    }
} 