package com.api.StorageManagement.StorageManagement.config;

import com.api.StorageManagement.StorageManagement.entity.Role;
import com.api.StorageManagement.StorageManagement.entity.User;
import com.api.StorageManagement.StorageManagement.repository.RoleRepository;
import com.api.StorageManagement.StorageManagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

/**
 * Bootstraps the initial ADMIN user on first startup.
 * Idempotent — will not create a duplicate if the admin already exists.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username}")
    private String adminUsername;

    @Value("${app.admin.password}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.existsByUsername(adminUsername)) {
            log.info("Admin user '{}' already exists — skipping bootstrap", adminUsername);
            return;
        }

        Role adminRole = roleRepository.findByName("ADMIN")
                .orElseThrow(() -> new RuntimeException(
                        "ADMIN role not found. Ensure Flyway migrations have run."));

        User admin = User.builder()
                .username(adminUsername)
                .email(adminUsername + "@system.local")
                .password(passwordEncoder.encode(adminPassword))
                .enabled(true)
                .roles(new HashSet<>(Set.of(adminRole)))
                .build();

        userRepository.save(admin);
        log.info("✅ Admin user '{}' created successfully", adminUsername);
    }
}
