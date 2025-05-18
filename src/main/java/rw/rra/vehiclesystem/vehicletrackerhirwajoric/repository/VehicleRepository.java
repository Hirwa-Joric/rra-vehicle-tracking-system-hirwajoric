package rw.rra.vehiclesystem.vehicletrackerhirwajoric.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.PlateNumber;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.Vehicle;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.VehicleOwner;

import java.util.Optional;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    Optional<Vehicle> findByChassisNumber(String chassisNumber);
    Optional<Vehicle> findByCurrentPlateNumber(PlateNumber plateNumber);
    Page<Vehicle> findByCurrentOwner(VehicleOwner owner, Pageable pageable);
    Page<Vehicle> findByCurrentOwner_NationalId(String nationalId, Pageable pageable);
    Page<Vehicle> findByCurrentPlateNumber_PlateNumberString(String plateNumberString, Pageable pageable);
} 