package com.example.ecommerce.config;

import com.example.ecommerce.entity.Role;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

/**
 * Seeds a default admin account on first startup so the API is immediately
 * testable without a manual SQL insert.
 *
 * Default admin credentials (change in production!):
 *   email:    admin@example.com
 *   password: Admin@12345
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@example.com")) {
            User admin = User.builder()
                    .fullName("System Administrator")
                    .email("admin@example.com")
                    .password(passwordEncoder.encode("Admin@12345"))
                    .roles(Set.of(Role.ROLE_ADMIN, Role.ROLE_CUSTOMER))
                    .enabled(true)
                    .build();
            userRepository.save(admin);
        }
    }
}
