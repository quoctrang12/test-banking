package com.bank.auth.bootstrap;

import com.bank.auth.data.entity.UserAccountEntity;
import com.bank.auth.data.repository.UserAccountRepository;
import com.bank.common.enumeration.Role;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private final UserAccountRepository repository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) {
        seed("admin", "admin", Role.ADMIN);
    }

    private void seed(String username, String rawPassword, Role role) {
        if (repository.existsByUsernameAndActiveTrue(username)) {
            return;
        }
        UserAccountEntity user = new UserAccountEntity();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setEnabled(Boolean.TRUE);
        repository.save(user);
        log.info("Seeded demo user '{}' with role {}", username, role);
    }
}
