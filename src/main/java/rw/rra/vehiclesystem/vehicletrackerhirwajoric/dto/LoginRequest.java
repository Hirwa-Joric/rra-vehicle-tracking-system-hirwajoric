package rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank
    private String emailOrNationalId;

    @NotBlank
    private String password;
} 