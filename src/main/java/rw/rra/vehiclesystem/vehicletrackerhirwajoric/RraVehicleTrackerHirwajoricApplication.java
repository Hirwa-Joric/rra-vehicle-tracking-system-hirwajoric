package rw.rra.vehiclesystem.vehicletrackerhirwajoric;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;

@SpringBootApplication
@EnableJpaRepositories
@EnableTransactionManagement
@OpenAPIDefinition
public class RraVehicleTrackerHirwajoricApplication {

    public static void main(String[] args) {
        SpringApplication.run(RraVehicleTrackerHirwajoricApplication.class, args);
    }

}
