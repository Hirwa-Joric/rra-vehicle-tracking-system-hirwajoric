package rw.rra.vehiclesystem.vehicletrackerhirwajoric.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "vehicles")
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String chassisNumber;
    
    @Column(nullable = false)
    private String manufactureCompany;
    
    @Column(nullable = false)
    private Integer manufactureYear;
    
    @Column(nullable = false)
    private Double price;
    
    @Column(nullable = false)
    private String modelName;
    
    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    private VehicleOwner currentOwner;
    
    @OneToOne
    @JoinColumn(name = "plate_number_id", nullable = false)
    private PlateNumber currentPlateNumber;
} 