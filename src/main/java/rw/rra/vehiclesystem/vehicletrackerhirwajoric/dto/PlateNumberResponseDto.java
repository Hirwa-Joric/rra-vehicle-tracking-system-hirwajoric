package rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.PlateNumber.PlateStatus;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlateNumberResponseDto {
    private Long id;
    private String plateNumberString;
    private LocalDate issuedDate;
    private PlateStatus status;
    private VehicleOwnerResponseDto owner;
} 