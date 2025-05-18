package rw.rra.vehiclesystem.vehicletrackerhirwajoric.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.User;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    Optional<User> findByNationalId(String nationalId);
    Boolean existsByEmail(String email);
    Boolean existsByNationalId(String nationalId);
    Optional<User> findByEmailOrNationalId(String email, String nationalId);
} 