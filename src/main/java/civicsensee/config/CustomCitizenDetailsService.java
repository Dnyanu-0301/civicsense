
package civicsensee.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import civicsensee.entity.User;
import civicsensee.repository.UserRepository;

@Service
public class CustomCitizenDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        User citizen = userRepository.findByEmail(email);

        if (citizen == null) {
            throw new UsernameNotFoundException("Citizen not found");
        }

        return org.springframework.security.core.userdetails.User
                .withUsername(citizen.getEmail())
                .password(citizen.getPassword())
                .roles("CITIZEN")
                .build();
    }
}
