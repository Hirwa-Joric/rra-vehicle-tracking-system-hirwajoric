package rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Set;

@Data
public class SignupRequest {
    @NotBlank
    @Size(min = 3, max = 100)
    private String names;

    @NotBlank
    @Size(max = 50)
    @Email
    private String email;

    @NotBlank
    @Size(min = 10, max = 15)
    private String phone;

    @NotBlank
    @Size(min = 16, max = 16)
    private String nationalId;

    @NotBlank
    @Size(min = 6, max = 40)
    private String password;
    
    private Set<String> roles;
} 