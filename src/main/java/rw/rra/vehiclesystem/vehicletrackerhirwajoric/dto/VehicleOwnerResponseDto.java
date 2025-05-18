package rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class VehicleOwnerResponseDto {
    private Long id;
    private String ownerNames;
    private String nationalId;
    private String phoneNumber;
    private String address;
} 