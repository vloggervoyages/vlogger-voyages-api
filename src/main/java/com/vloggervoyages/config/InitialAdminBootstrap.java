package com.vloggervoyages.config;

import com.vloggervoyages.entity.StaffRole;
import com.vloggervoyages.entity.StaffUser;
import com.vloggervoyages.repository.StaffUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class InitialAdminBootstrap implements ApplicationRunner {

    private final StaffUserRepository staffUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap-admin.email:}")
    private String adminEmail;

    @Value("${app.bootstrap-admin.password:}")
    private String adminPassword;

    @Override
    public void run(ApplicationArguments args) {
        boolean hasEmail = adminEmail != null && !adminEmail.isBlank();
        boolean hasPassword = adminPassword != null && !adminPassword.isBlank();
        if (!hasEmail && !hasPassword) {
            return;
        }
        if (!hasEmail || !hasPassword) {
            throw new IllegalStateException("Both bootstrap admin environment variables must be set together");
        }
        if (staffUserRepository.count() != 0) {
            return;
        }

        StaffUser admin = new StaffUser();
        admin.setFullName("System Administrator");
        admin.setEmail(adminEmail.trim().toLowerCase());
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setRole(StaffRole.ADMIN);
        admin.setEnabled(true);
        staffUserRepository.save(admin);
    }
}
