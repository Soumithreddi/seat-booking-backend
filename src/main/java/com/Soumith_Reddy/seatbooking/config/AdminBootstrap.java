package com.Soumith_Reddy.seatbooking.config;

import com.Soumith_Reddy.seatbooking.entity.Role;
import com.Soumith_Reddy.seatbooking.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminBootstrap implements CommandLineRunner {
    private final UserRepository userRepository;

    @Value("${app.admin-email:}")
    private String adminEmail;

    @Override
    public void run(String... args) {
        if (adminEmail == null || adminEmail.isBlank()) return;
        userRepository.findByEmail(adminEmail).ifPresent(user -> {
            if (user.getRole() != Role.ADMIN) {
                user.setRole(Role.ADMIN);
                userRepository.save(user);
            }
        });
    }
}