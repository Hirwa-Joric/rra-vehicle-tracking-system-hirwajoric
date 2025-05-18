package rw.rra.vehiclesystem.vehicletrackerhirwajoric.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "vehicle_transfer_logs")
public class VehicleTransferLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private LocalDateTime transferDate;
    
    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;
    
    @ManyToOne
    @JoinColumn(name = "previous_owner_id")
    private VehicleOwner previousOwner;
    
    @ManyToOne
    @JoinColumn(name = "new_owner_id", nullable = false)
    private VehicleOwner newOwner;
    
    @Column
    private String previousPlateNumber;
    
    @Column(nullable = false)
    private String newPlateNumber;
    
    @Column(nullable = false)
    private Double purchaseAmount;
} 