package com.aifinancial.research.service.impl;

import com.aifinancial.research.domain.user.Role;
import com.aifinancial.research.domain.user.User;
import com.aifinancial.research.dto.auth.AuthResponse;
import com.aifinancial.research.dto.auth.LoginRequest;
import com.aifinancial.research.dto.auth.RegisterRequest;
import com.aifinancial.research.exception.ConflictException;
import com.aifinancial.research.exception.UnauthorizedException;
import com.aifinancial.research.repository.UserRepository;
import com.aifinancial.research.security.jwt.JwtService;
import com.aifinancial.research.service.AuthService;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        User user = userRepository.findByEmail(email)
                .orElseThrow(AuthServiceImpl::invalidCredentials);
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw invalidCredentials();
        }
        log.info("User authenticated userId={}", user.getId());
        return toResponse(user);
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new ConflictException("Email is already registered");
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName().trim());
        user.setRole(Role.USER);

        try {
            user = userRepository.save(user);
        } catch (DataIntegrityViolationException ex) {
            throw new ConflictException("Email is already registered");
        }

        log.info("User registered userId={}", user.getId());
        return toResponse(user);
    }

    private AuthResponse toResponse(User user) {
        String token = jwtService.generateToken(user.getId().toString());
        return new AuthResponse(token, "Bearer", user.getId(), user.getEmail(), user.getFullName());
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static UnauthorizedException invalidCredentials() {
        return new UnauthorizedException("Invalid email or password");
    }
}
