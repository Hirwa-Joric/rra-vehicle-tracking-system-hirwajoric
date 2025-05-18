package rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VehicleOwnershipHistoryDto {
    private String chassisNumber;
    private LocalDateTime transferDate;
    private String previousOwnerName;
    private String previousOwnerNationalId;
    private String newOwnerName;
    private String newOwnerNationalId;
    private String previousPlateNumber;
    private String newPlateNumber;
    private Double purchaseAmount;
} 