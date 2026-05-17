package com.hospital.config;

import com.hospital.dto.RegisterRequest;
import com.hospital.model.Role;
import com.hospital.repository.UserRepository;
import com.hospital.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DatabaseSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AuthService authService;

    @Override
    public void run(String... args) {
        if (!userRepository.existsByEmail("admin@hospital.com")) {
            log.info("Seeding default ADMIN user...");
            RegisterRequest adminReq = new RegisterRequest();
            adminReq.setName("System Admin");
            adminReq.setEmail("admin@hospital.com");
            adminReq.setPassword("admin123");
            adminReq.setRole(Role.ROLE_ADMIN.name());
            authService.registerUser(adminReq);
        }

        if (!userRepository.existsByEmail("nurse@hospital.com")) {
            log.info("Seeding default NURSE user...");
            RegisterRequest nurseReq = new RegisterRequest();
            nurseReq.setName("Head Nurse");
            nurseReq.setEmail("nurse@hospital.com");
            nurseReq.setPassword("nurse123");
            nurseReq.setRole(Role.ROLE_NURSE.name());
            authService.registerUser(nurseReq);
        }
    }
}
