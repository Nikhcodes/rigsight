package com.rigsight.service;

import com.rigsight.domain.dto.AuthDto;
import com.rigsight.domain.entity.AppUser;
import com.rigsight.domain.enums.UserRole;
import com.rigsight.exception.BadRequestException;
import com.rigsight.exception.ConflictException;
import com.rigsight.repository.AppUserRepository;
import com.rigsight.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository    userRepository;
    private final PasswordEncoder      passwordEncoder;
    private final JwtService           jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthDto.TokenResponse login(AuthDto.LoginRequest request) {
        // Delegates to Spring Security (BCrypt compare, account checks, etc.)
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        AppUser user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new BadRequestException("Invalid credentials"));

        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
        log.info("User '{}' logged in", user.getUsername());
        // Password/token NOT logged – OWASP: no sensitive data in logs

        return new AuthDto.TokenResponse(
                token,
                user.getUsername(),
                user.getRole().name(),
                jwtService.getExpirySeconds()
        );
    }

    @Transactional
    public AuthDto.TokenResponse register(AuthDto.RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ConflictException("Username '" + request.username() + "' is already taken");
        }

        UserRole role = parseRole(request.role());

        AppUser user = AppUser.builder()
                .username(request.username().strip().toLowerCase())
                .password(passwordEncoder.encode(request.password()))
                .role(role)
                .enabled(true)
                .build();

        userRepository.save(user);
        log.info("User '{}' registered with role {}", user.getUsername(), role);

        String token = jwtService.generateToken(user.getUsername(), role.name());
        return new AuthDto.TokenResponse(
                token,
                user.getUsername(),
                role.name(),
                jwtService.getExpirySeconds()
        );
    }

    private UserRole parseRole(String roleStr) {
        if (roleStr == null || roleStr.isBlank()) {
            return UserRole.OPERATOR;
        }
        try {
            return UserRole.valueOf(roleStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid role: " + roleStr
                    + ". Valid values are: OPERATOR, ENGINEER, ADMIN");
        }
    }
}
