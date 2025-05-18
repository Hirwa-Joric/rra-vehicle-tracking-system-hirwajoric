package rw.rra.vehiclesystem.vehicletrackerhirwajoric.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.VehicleOwnerRequestDto;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.VehicleOwnerResponseDto;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.service.VehicleOwnerService;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/owners")
@Tag(name = "Vehicle Owners", description = "Vehicle Owners management APIs")
@PreAuthorize("hasRole('ADMIN')")
public class VehicleOwnerController {
    @Autowired
    private VehicleOwnerService vehicleOwnerService;

    @PostMapping
    @Operation(summary = "Register vehicle owner", description = "Create a new vehicle owner")
    @ApiResponse(responseCode = "200", description = "Vehicle owner registered successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input or owner already exists")
    public ResponseEntity<VehicleOwnerResponseDto> registerOwner(@Valid @RequestBody VehicleOwnerRequestDto requestDto) {
        return ResponseEntity.ok(vehicleOwnerService.registerOwner(requestDto));
    }

    @GetMapping
    @Operation(summary = "Get all vehicle owners", description = "Retrieve all vehicle owners with pagination")
    @ApiResponse(responseCode = "200", description = "Retrieved vehicle owners successfully")
    public ResponseEntity<Page<VehicleOwnerResponseDto>> getAllOwners(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        Sort.Direction direction = sortDir.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        
        return ResponseEntity.ok(vehicleOwnerService.getAllOwners(pageable));
    }

    @GetMapping("/search")
    @Operation(summary = "Search vehicle owners", description = "Search vehicle owners by national ID or phone number")
    @ApiResponse(responseCode = "200", description = "Search results retrieved successfully")
    public ResponseEntity<Page<VehicleOwnerResponseDto>> searchOwners(
            @RequestParam(required = false) String nationalId,
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(vehicleOwnerService.searchOwners(nationalId, phoneNumber, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get vehicle owner by ID", description = "Retrieve a vehicle owner by their ID")
    @ApiResponse(responseCode = "200", description = "Vehicle owner retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Vehicle owner not found")
    public ResponseEntity<VehicleOwnerResponseDto> getOwnerById(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleOwnerService.getOwnerById(id));
    }

    @GetMapping("/nationalId/{nationalId}")
    @Operation(summary = "Get vehicle owner by national ID", description = "Retrieve a vehicle owner by their national ID")
    @ApiResponse(responseCode = "200", description = "Vehicle owner retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Vehicle owner not found")
    public ResponseEntity<VehicleOwnerResponseDto> getOwnerByNationalId(@PathVariable String nationalId) {
        return ResponseEntity.ok(vehicleOwnerService.getOwnerByNationalId(nationalId));
    }
} 