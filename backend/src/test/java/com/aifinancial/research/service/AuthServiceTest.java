package com.aifinancial.research.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.aifinancial.research.domain.user.Role;
import com.aifinancial.research.domain.user.User;
import com.aifinancial.research.dto.auth.AuthResponse;
import com.aifinancial.research.dto.auth.LoginRequest;
import com.aifinancial.research.dto.auth.RegisterRequest;
import com.aifinancial.research.exception.ConflictException;
import com.aifinancial.research.exception.UnauthorizedException;
import com.aifinancial.research.repository.UserRepository;
import com.aifinancial.research.security.jwt.JwtService;
import com.aifinancial.research.service.impl.AuthServiceImpl;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthServiceImpl(userRepository, passwordEncoder, jwtService);
    }

    @Test
    void register_createsUserAndReturnsToken() {
        RegisterRequest request = new RegisterRequest("Neeharika@Example.com", "password1", "Neeharika");
        UUID userId = UUID.randomUUID();
        when(userRepository.existsByEmail("neeharika@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password1")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(userId);
            return user;
        });
        when(jwtService.generateToken(userId.toString())).thenReturn("jwt-token");

        AuthResponse response = authService.register(request);

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getEmail()).isEqualTo("neeharika@example.com");
        assertThat(captor.getValue().getPasswordHash()).isEqualTo("hashed");
        assertThat(captor.getValue().getRole()).isEqualTo(Role.USER);
        assertThat(response.accessToken()).isEqualTo("jwt-token");
        assertThat(response.tokenType()).isEqualTo("Bearer");
        assertThat(response.email()).isEqualTo("neeharika@example.com");
        assertThat(response.fullName()).isEqualTo("Neeharika");
    }

    @Test
    void register_duplicateEmail() {
        when(userRepository.existsByEmail("taken@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(
                new RegisterRequest("taken@example.com", "password1", "Taken")
        )).isInstanceOf(ConflictException.class)
                .hasMessage("Email is already registered");
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_validCredentials() {
        User user = existingUser();
        when(userRepository.findByEmail("neeharika@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password1", "hashed")).thenReturn(true);
        when(jwtService.generateToken(user.getId().toString())).thenReturn("jwt-token");

        AuthResponse response = authService.login(new LoginRequest("Neeharika@Example.com", "password1"));

        assertThat(response.accessToken()).isEqualTo("jwt-token");
        assertThat(response.userId()).isEqualTo(user.getId());
    }

    @Test
    void login_unknownEmail() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("missing@example.com", "password1")))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Invalid email or password");
    }

    @Test
    void login_wrongPassword() {
        when(userRepository.findByEmail("neeharika@example.com")).thenReturn(Optional.of(existingUser()));
        when(passwordEncoder.matches("wrongpass", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(new LoginRequest("neeharika@example.com", "wrongpass")))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Invalid email or password");
    }

    private static User existingUser() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail("neeharika@example.com");
        user.setPasswordHash("hashed");
        user.setFullName("Neeharika");
        user.setRole(Role.USER);
        return user;
    }
}
