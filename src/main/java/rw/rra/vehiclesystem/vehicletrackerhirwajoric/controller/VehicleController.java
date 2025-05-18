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
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.VehicleRequestDto;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.VehicleResponseDto;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.VehicleTransferRequestDto;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.service.VehicleService;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/vehicles")
@Tag(name = "Vehicles", description = "Vehicle management APIs")
@PreAuthorize("hasRole('ADMIN')")
public class VehicleController {
    @Autowired
    private VehicleService vehicleService;

    @PostMapping
    @Operation(summary = "Register vehicle", description = "Create a new vehicle with owner and plate number")
    @ApiResponse(responseCode = "200", description = "Vehicle registered successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input or vehicle already exists")
    @ApiResponse(responseCode = "404", description = "Owner or plate number not found")
    public ResponseEntity<VehicleResponseDto> registerVehicle(@Valid @RequestBody VehicleRequestDto requestDto) {
        return ResponseEntity.ok(vehicleService.registerVehicle(requestDto));
    }

    @PostMapping("/transfer")
    @Operation(summary = "Transfer vehicle", description = "Transfer a vehicle to a new owner with a new plate number")
    @ApiResponse(responseCode = "200", description = "Vehicle transferred successfully")
    @ApiResponse(responseCode = "400", description = "Invalid input")
    @ApiResponse(responseCode = "404", description = "Vehicle, owner, or plate number not found")
    public ResponseEntity<VehicleResponseDto> transferVehicle(@Valid @RequestBody VehicleTransferRequestDto requestDto) {
        return ResponseEntity.ok(vehicleService.transferVehicle(requestDto));
    }

    @GetMapping
    @Operation(summary = "Get all vehicles", description = "Retrieve all vehicles with pagination")
    @ApiResponse(responseCode = "200", description = "Retrieved vehicles successfully")
    public ResponseEntity<Page<VehicleResponseDto>> getAllVehicles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        
        Sort.Direction direction = sortDir.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        
        return ResponseEntity.ok(vehicleService.getAllVehicles(pageable));
    }

    @GetMapping("/search/owner/{nationalId}")
    @Operation(summary = "Search vehicles by owner's national ID", description = "Retrieve all vehicles owned by a person with the given national ID")
    @ApiResponse(responseCode = "200", description = "Retrieved vehicles successfully")
    public ResponseEntity<Page<VehicleResponseDto>> searchVehiclesByOwnerNationalId(
            @PathVariable String nationalId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(vehicleService.searchVehiclesByOwnerNationalId(nationalId, pageable));
    }

    @GetMapping("/search/plate/{plateNumber}")
    @Operation(summary = "Search vehicles by plate number", description = "Retrieve the vehicle with the given plate number")
    @ApiResponse(responseCode = "200", description = "Retrieved vehicle successfully")
    public ResponseEntity<Page<VehicleResponseDto>> searchVehiclesByPlateNumber(
            @PathVariable String plateNumber,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(vehicleService.searchVehiclesByPlateNumber(plateNumber, pageable));
    }

    @GetMapping("/chassis/{chassisNumber}")
    @Operation(summary = "Get vehicle by chassis number", description = "Retrieve a vehicle by its chassis number")
    @ApiResponse(responseCode = "200", description = "Vehicle retrieved successfully")
    @ApiResponse(responseCode = "404", description = "Vehicle not found")
    public ResponseEntity<VehicleResponseDto> getVehicleByChassisNumber(@PathVariable String chassisNumber) {
        return ResponseEntity.ok(vehicleService.getVehicleByChassisNumber(chassisNumber));
    }

    @GetMapping("/history")
    @Operation(summary = "Get vehicle ownership history", description = "Retrieve the ownership history of a vehicle identified by chassis number or plate number")
    @ApiResponse(responseCode = "200", description = "History retrieved successfully")
    @ApiResponse(responseCode = "400", description = "Invalid search type")
    @ApiResponse(responseCode = "404", description = "Vehicle not found")
    public ResponseEntity<Page<Object>> getVehicleOwnershipHistory(
            @RequestParam String identifier,
            @RequestParam String type, // 'chassis' or 'plate'
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(vehicleService.getVehicleOwnershipHistory(identifier, type, pageable));
    }
} 