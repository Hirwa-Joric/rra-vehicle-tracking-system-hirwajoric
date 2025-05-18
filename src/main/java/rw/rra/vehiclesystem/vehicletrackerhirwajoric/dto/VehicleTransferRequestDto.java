package rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class VehicleTransferRequestDto {
    @NotBlank(message = "Chassis number is required")
    private String chassisNumber;
    
    @NotBlank(message = "New owner's national ID is required")
    private String newOwnerNationalId;
    
    @NotBlank(message = "New plate number is required")
    private String newPlateNumberString;
    
    @NotNull(message = "Purchase amount is required")
    @Positive(message = "Purchase amount must be positive")
    private Double purchaseAmount;
} 