package rw.rra.vehiclesystem.vehicletrackerhirwajoric.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.PlateNumber;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.VehicleOwner;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.PlateNumber.PlateStatus;

import java.util.Optional;

@Repository
public interface PlateNumberRepository extends JpaRepository<PlateNumber, Long> {
    Page<PlateNumber> findByOwner(VehicleOwner owner, Pageable pageable);
    Optional<PlateNumber> findByPlateNumberString(String plateNumberString);
    Page<PlateNumber> findByOwnerAndStatus(VehicleOwner owner, PlateStatus status, Pageable pageable);
} 