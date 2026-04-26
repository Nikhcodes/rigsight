package com.rigsight.config;

import com.rigsight.domain.entity.AppUser;
import com.rigsight.domain.enums.UserRole;
import com.rigsight.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final AppUserRepository userRepository;
    private final PasswordEncoder   passwordEncoder;

    @Value("${rigsight.admin.bootstrap-username}")
    private String adminUsername;

    @Value("${rigsight.admin.bootstrap-password}")
    private String adminPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.existsByUsername(adminUsername)) {
            return;
        }

        AppUser admin = AppUser.builder()
                .username(adminUsername)
                .password(passwordEncoder.encode(adminPassword))
                .role(UserRole.ADMIN)
                .enabled(true)
                .build();

        userRepository.save(admin);
        log.info("Created default admin user '{}'", adminUsername);
    }
}
