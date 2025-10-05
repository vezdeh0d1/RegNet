package de.sopro;

import de.sopro.model.entity.Account;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AccountUserDetailsServiceTest {

    @Autowired
    private AccountUserDetailsService service;

    @Test
    void loadUserByUsername_shouldReturnUserDetails() {
        UserDetails user = service.loadUserByUsername("user1");
        assertEquals("user1", user.getUsername());
        assertTrue(user.getAuthorities().stream()
                      .anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void loadUserByUsername_nonExisting_shouldThrow() {
        assertThrows(UsernameNotFoundException.class,
                     () -> service.loadUserByUsername("unknown"));
    }
}
