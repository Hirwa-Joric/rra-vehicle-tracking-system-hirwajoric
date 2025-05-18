package rw.rra.vehiclesystem.vehicletrackerhirwajoric.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.model.User;
import rw.rra.vehiclesystem.vehicletrackerhirwajoric.repository.UserRepository;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    UserRepository userRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String usernameOrNationalId) throws UsernameNotFoundException {
        User user = userRepository.findByEmailOrNationalId(usernameOrNationalId, usernameOrNationalId)
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found with username or national ID: " + usernameOrNationalId));

        return UserDetailsImpl.build(user);
    }
} 