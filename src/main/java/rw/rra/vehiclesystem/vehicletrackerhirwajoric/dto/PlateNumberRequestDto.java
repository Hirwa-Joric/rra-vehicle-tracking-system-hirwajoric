package rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class PlateNumberRequestDto {
    @NotBlank(message = "Owner National ID is required")
    private String ownerNationalId;
    
    @NotBlank(message = "Plate number is required")
    private String plateNumberString;
    
    @NotNull(message = "Issued date is required")
    private LocalDate issuedDate;
} 