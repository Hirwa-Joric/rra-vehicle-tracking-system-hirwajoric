package rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class VehicleRequestDto {
    @NotBlank(message = "Chassis number is required")
    private String chassisNumber;

    @NotBlank(message = "Manufacture company is required")
    private String manufactureCompany;

    @NotNull(message = "Manufacture year is required")
    @Positive(message = "Manufacture year must be positive")
    private Integer manufactureYear;

    @NotNull(message = "Price is required")
    @Positive(message = "Price must be positive")
    private Double price;

    @NotBlank(message = "Model name is required")
    private String modelName;

    @NotBlank(message = "Owner's national ID is required")
    private String ownerNationalId;

    @NotBlank(message = "Plate number is required")
    private String plateNumberString;
} 