package de.sopro.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import de.sopro.model.JsonUtil;
import de.sopro.model.RegisterDTO;
import de.sopro.model.entity.Account;
import de.sopro.model.entity.User;
import de.sopro.repository.AccountRepository;
import de.sopro.repository.UserRepository;

import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
public class LoginController {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // Konstruktor-Injektion
    public LoginController(AccountRepository accountRepository, UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/api/login")
public Map<String, Object> loginInfo(Authentication authentication) {
    if (authentication == null) return Map.of("error", "Not authenticated");

    String username = authentication.getName();
    String role = authentication.getAuthorities().stream()
                        .findFirst()
                        .map(a -> a.getAuthority().replace("ROLE_", "").toLowerCase())
                        .orElse("none");

    Account account = accountRepository.findByEmail(username)
                        .orElseThrow();

    String targetPath = "/login/" + role + "/" + account.getAccountID();
    return Map.of(
        "username", username,
        "userID", account.getAccountID(),
        "role", role,
        "targetPath", targetPath
    );

    
}

@GetMapping("/api/login/admin") public String adminEndpoint() { return "Admin Content"; }

    @PostMapping("/api/register")
    public ResponseEntity<Map<String, String>>  registerUserAccount(@RequestBody RegisterDTO register_dto) {
        String vorname = register_dto.getFirstName();
        String nachname = register_dto.getLastName();  
        String email = register_dto.getEmail();   
        String passwort = register_dto.getPassword(); 
        String adresse = register_dto.getAddress();  

        if (userRepository.existsByEmail(email)) {
            return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(Map.of("error", "Email wird bereits verwendet"));
        }

        String verschlüsseltPasswort = passwordEncoder.encode(passwort);
        User user = new User(vorname, nachname, email, verschlüsseltPasswort, adresse );
        userRepository.save(user);


        return ResponseEntity.ok(Map.of("message", "Benutzer erfolgreich erstellt"));
    }
    

}
