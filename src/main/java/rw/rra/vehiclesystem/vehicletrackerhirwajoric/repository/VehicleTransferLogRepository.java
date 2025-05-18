package rw.rra.vehiclesystem.vehicletrackerhirwajoric.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.Vehicle;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.VehicleTransferLog;

@Repository
public interface VehicleTransferLogRepository extends JpaRepository<VehicleTransferLog, Long> {
    Page<VehicleTransferLog> findByVehicleOrderByTransferDateDesc(Vehicle vehicle, Pageable pageable);
    Page<VehicleTransferLog> findByVehicle_ChassisNumberOrderByTransferDateDesc(String chassisNumber, Pageable pageable);
    Page<VehicleTransferLog> findByNewPlateNumberOrderByTransferDateDesc(String plateNumber, Pageable pageable);
    Page<VehicleTransferLog> findByPreviousPlateNumberOrderByTransferDateDesc(String plateNumber, Pageable pageable);
} 