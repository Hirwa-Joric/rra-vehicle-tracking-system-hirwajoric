package rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private Long id;
    private String names;
    private String email;
    private String nationalId;
    private String phone;
    private List<String> roles;
    
    public JwtResponse(String token, Long id, String names, String email, String nationalId, String phone, List<String> roles) {
        this.token = token;
        this.id = id;
        this.names = names;
        this.email = email;
        this.nationalId = nationalId;
        this.phone = phone;
        this.roles = roles;
    }
} 