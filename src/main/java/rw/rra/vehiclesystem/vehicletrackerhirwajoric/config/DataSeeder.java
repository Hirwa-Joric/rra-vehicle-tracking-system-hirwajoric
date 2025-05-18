package rw.rra.vehiclesystem.vehicletrackerhirwajoric.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.User;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.repository.UserRepository;

import java.util.HashSet;
import java.util.Set;

@Component
public class DataSeeder implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        seedAdminUser();
    }

    private void seedAdminUser() {
        // Check if admin user already exists
        if (!userRepository.existsByEmail("admin@rra.gov.rw")) {
            // Create admin user
            User adminUser = new User();
            adminUser.setNames("Admin User");
            adminUser.setEmail("admin@rra.gov.rw");
            adminUser.setPhone("0788123456");
            adminUser.setNationalId("1234567890123456");
            adminUser.setPassword(passwordEncoder.encode("admin123"));
            
            Set<String> roles = new HashSet<>();
            roles.add("ROLE_ADMIN");
            adminUser.setRoles(roles);
            
            userRepository.save(adminUser);
            
            System.out.println("Admin user created successfully!");
        } else {
            // Admin already exists, no need to print anything
        }
    }
} 