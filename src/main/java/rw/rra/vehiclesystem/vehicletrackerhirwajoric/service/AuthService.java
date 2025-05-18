package rw.rra.vehiclesystem.vehicletrackerhirwajoric.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.config.JwtUtils;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.JwtResponse;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.LoginRequest;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.dto.SignupRequest;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.User;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.repository.UserRepository;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.security.UserDetailsImpl;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtils jwtUtils;

    public boolean registerUser(SignupRequest signupRequest) {
        // Check if username or email is already in use
        if (userRepository.existsByEmail(signupRequest.getEmail())) {
            return false;
        }

        if (userRepository.existsByNationalId(signupRequest.getNationalId())) {
            return false;
        }

        // Create new user
        User user = new User();
        user.setNames(signupRequest.getNames());
        user.setEmail(signupRequest.getEmail());
        user.setPhone(signupRequest.getPhone());
        user.setNationalId(signupRequest.getNationalId());
        user.setPassword(passwordEncoder.encode(signupRequest.getPassword()));

        Set<String> strRoles = signupRequest.getRoles();
        Set<String> roles = new HashSet<>();

        if (strRoles == null || strRoles.isEmpty()) {
            roles.add("ROLE_STANDARD");
        } else {
            strRoles.forEach(role -> {
                if ("admin".equalsIgnoreCase(role)) {
                    roles.add("ROLE_ADMIN");
                } else {
                    roles.add("ROLE_STANDARD");
                }
            });
        }

        user.setRoles(roles);
        userRepository.save(user);

        return true;
    }

    public JwtResponse authenticateUser(LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getEmailOrNationalId(), loginRequest.getPassword()));

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        List<String> roles = userDetails.getAuthorities().stream()
                .map(item -> item.getAuthority())
                .collect(Collectors.toList());

        return new JwtResponse(
                jwt,
                userDetails.getId(),
                userDetails.getNames(),
                userDetails.getEmail(),
                userDetails.getNationalId(),
                userDetails.getPhone(),
                roles);
    }
} 