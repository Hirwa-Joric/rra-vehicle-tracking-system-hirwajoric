package rw.rra.vehiclesystem.vehicletrackerhirwajoric.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.JwtResponse;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.LoginRequest;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.MessageResponse;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.SignupRequest;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Authentication management APIs")
public class AuthController {
    @Autowired
    private AuthService authService;

    @PostMapping("/signup")
    @Operation(summary = "Register new user", description = "Create a new user account")
    @ApiResponse(responseCode = "200", description = "User registered successfully")
    @ApiResponse(responseCode = "400", description = "User already exists")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest) {
        if (authService.registerUser(signUpRequest)) {
            return ResponseEntity.ok(new MessageResponse("User registered successfully!"));
        } else {
            return ResponseEntity.badRequest().body(new MessageResponse("Error: Email or National ID is already in use!"));
        }
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user", description = "Login with email/national ID and password")
    @ApiResponse(responseCode = "200", description = "Authentication successful")
    @ApiResponse(responseCode = "401", description = "Authentication failed")
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest) {
        JwtResponse jwtResponse = authService.authenticateUser(loginRequest);
        return ResponseEntity.ok(jwtResponse);
    }
} 