package rw.rra.vehiclesystem.vehicletrackerhirwajoric.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.VehicleOwner;

import java.util.Optional;

@Repository
public interface VehicleOwnerRepository extends JpaRepository<VehicleOwner, Long> {
    Optional<VehicleOwner> findByNationalId(String nationalId);
    Optional<VehicleOwner> findByPhoneNumber(String phoneNumber);
    Page<VehicleOwner> findByNationalIdContaining(String nationalId, Pageable pageable);
    Page<VehicleOwner> findByPhoneNumberContaining(String phoneNumber, Pageable pageable);
} 