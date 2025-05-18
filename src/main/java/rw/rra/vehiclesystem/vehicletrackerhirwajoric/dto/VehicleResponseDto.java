package rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VehicleResponseDto {
    private Long id;
    private String chassisNumber;
    private String manufactureCompany;
    private Integer manufactureYear;
    private Double price;
    private String modelName;
    private VehicleOwnerResponseDto currentOwner;
    private PlateNumberResponseDto currentPlateNumber;
} 