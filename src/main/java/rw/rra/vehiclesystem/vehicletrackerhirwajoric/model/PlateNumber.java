package rw.rra.vehiclesystem.vehicletrackerhirwajoric.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "plate_numbers")
public class PlateNumber {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String plateNumberString;
    
    @Column(nullable = false)
    private LocalDate issuedDate;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PlateStatus status;
    
    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    private VehicleOwner owner;
    
    public enum PlateStatus {
        AVAILABLE,
        IN_USE
    }
} 