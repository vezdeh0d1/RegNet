package de.sopro;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // HTTP Basic Auth aktivieren
            .httpBasic(Customizer.withDefaults())
            .authorizeHttpRequests(auth -> auth
                // öffentliche Endpoints
                .requestMatchers("/api/hello").permitAll()
                .requestMatchers("/h2-console/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/register").permitAll()
                

                // Login Endpoint: geschützt, damit Basic Auth greift
                .requestMatchers("/api/login").authenticated()

                // rollenbasierte Endpoints
                .requestMatchers("/api/login/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/login/user/**").hasRole("USER")
                .requestMatchers("/api/login/reporter/**").hasRole("REPORTER")

                // alle anderen Endpoints authentifiziert
                .anyRequest().authenticated()
            )
            // CSRF für H2 und Formulare deaktivieren
            .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**", "/api/formulare/**" , "/api/register/**"))
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }

}