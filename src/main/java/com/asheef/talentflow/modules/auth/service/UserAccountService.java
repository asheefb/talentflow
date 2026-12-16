package com.asheef.talentflow.modules.auth.service;

import com.asheef.talentflow.common.enums.Role;
import com.asheef.talentflow.modules.auth.entity.LoginUser;
import com.asheef.talentflow.modules.auth.repository.LoginUserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

@Service
public class UserAccountService {

    private final LoginUserRepository loginUserRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAccountService(LoginUserRepository loginUserRepository, PasswordEncoder passwordEncoder) {
        this.loginUserRepository = loginUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public LoginUser createAccount(
            String fullName, String email, String rawPassword, Role role, boolean active, boolean emailVerified) {

        fullName = fullName.trim();
        email = email.trim().toLowerCase();

        if (loginUserRepository.existsByEmail(email)) {
            throw new RuntimeException("Email already registered");
        }

        Objects.requireNonNull(role, "Role cannot be null");

        LoginUser loginUser = LoginUser.builder()
                .fullName(fullName)
                .email(email)
                .password(passwordEncoder.encode(rawPassword))
                .roles(Set.of(role))
                .isActive(active)
                .isEmailVerified(emailVerified)
                .emailVerifiedAt(emailVerified ? LocalDateTime.now() : null)
                .build();

        return loginUserRepository.save(loginUser);
    }

    public Optional<LoginUser> findByEmail(String email) {
        return loginUserRepository.findByEmail(email.trim().toLowerCase());
    }

    public LoginUser findById(Long userId) {
        return loginUserRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("User Not Found"));
    }
}
