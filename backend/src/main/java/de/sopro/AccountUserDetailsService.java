package de.sopro;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import de.sopro.model.entity.Account;
import de.sopro.repository.AdminRepository;
import de.sopro.repository.UserRepository;
import de.sopro.repository.ReporterRepository;


import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.authority.SimpleGrantedAuthority;


@Service
public class AccountUserDetailsService implements UserDetailsService {

    private final AdminRepository adminRepository;
    private final UserRepository userRepository;
    private final ReporterRepository reporterRepository;
    
    public AccountUserDetailsService(AdminRepository adminRepository,
                                    UserRepository userRepository,
                                    ReporterRepository reporterRepository) {
        this.adminRepository = adminRepository;
        this.userRepository = userRepository;
        this.reporterRepository = reporterRepository;
    }

    
    
    @Override
public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
    Account account = adminRepository.findByEmail(email)
                       .or(() -> userRepository.findByEmail(email))
                       .or(() -> reporterRepository.findByEmail(email))
                       .orElseThrow(() -> new UsernameNotFoundException("User not found"));

    return org.springframework.security.core.userdetails.User.builder()
            .username(account.getUsername())
            .password(account.getPassword())  // gehashed
            .roles(account.getRole())
            .build();
}

}