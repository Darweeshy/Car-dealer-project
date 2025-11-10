package com.example.inventory_service.config;

import com.example.inventory_service.model.User;
import com.example.inventory_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Data seeder to create GLOBAL_ADMIN user at startup
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Check if GLOBAL_ADMIN user already exists
        if (userRepository.findByUsername("admin").isEmpty()) {
            User adminUser = User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123")) // In production, use secure password
                    .role("ROLE_GLOBAL_ADMIN")
                    .build();
            
            userRepository.save(adminUser);
            log.info("Created GLOBAL_ADMIN user: admin/admin123");
        } else {
            log.info("GLOBAL_ADMIN user already exists");
        }
    }
}

