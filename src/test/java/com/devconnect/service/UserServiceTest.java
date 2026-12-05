package com.devconnect.devconnect.service;

import com.devconnect.devconnect.dto.AuthResponse;
import com.devconnect.devconnect.dto.LoginRequest;
import com.devconnect.devconnect.dto.RegisterRequest;
import com.devconnect.devconnect.dto.UserResponse;
import com.devconnect.devconnect.model.User;
import com.devconnect.devconnect.repository.UserRepository;
import com.devconnect.devconnect.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private UserService userService;

    private void assertStatus(Throwable error, int expectedStatus) {
        assertThat(error).isInstanceOf(ResponseStatusException.class);
        assertThat(((ResponseStatusException) error).getStatusCode().value())
                .isEqualTo(expectedStatus);
    }

    @Test
    void register_savesUserWithHashedPassword() {
        RegisterRequest request = new RegisterRequest("khushi", "khushi@example.com", "secret123");
        when(userRepository.existsByUsername("khushi")).thenReturn(false);
        when(userRepository.existsByEmail("khushi@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("hashed-secret");
        when(userRepository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));

        UserResponse response = userService.register(request);

        assertThat(response.username()).isEqualTo("khushi");
        assertThat(response.email()).isEqualTo("khushi@example.com");

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertThat(captor.getValue().getPassword()).isEqualTo("hashed-secret");
    }

    @Test
    void register_duplicateUsername_throwsConflict() {
        RegisterRequest request = new RegisterRequest("khushi", "khushi@example.com", "secret123");
        when(userRepository.existsByUsername("khushi")).thenReturn(true);

        Throwable error = catchThrowable(() -> userService.register(request));

        assertStatus(error, 409);
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_duplicateEmail_throwsConflict() {
        RegisterRequest request = new RegisterRequest("khushi", "khushi@example.com", "secret123");
        when(userRepository.existsByUsername("khushi")).thenReturn(false);
        when(userRepository.existsByEmail("khushi@example.com")).thenReturn(true);

        Throwable error = catchThrowable(() -> userService.register(request));

        assertStatus(error, 409);
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_validCredentials_returnsToken() {
        User user = new User();
        user.setEmail("khushi@example.com");
        user.setPassword("hashed-secret");

        when(userRepository.findByEmail("khushi@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret123", "hashed-secret")).thenReturn(true);
        when(jwtService.generateToken("khushi@example.com")).thenReturn("jwt-token");

        AuthResponse response = userService.login(
                new LoginRequest("khushi@example.com", "secret123"));

        assertThat(response.token()).isEqualTo("jwt-token");
    }

    @Test
    void login_wrongPassword_throwsUnauthorized() {
        User user = new User();
        user.setEmail("khushi@example.com");
        user.setPassword("hashed-secret");

        when(userRepository.findByEmail("khushi@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong123", "hashed-secret")).thenReturn(false);

        Throwable error = catchThrowable(() -> userService.login(
                new LoginRequest("khushi@example.com", "wrong123")));

        assertStatus(error, 401);
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void login_unknownEmail_throwsUnauthorized() {
        when(userRepository.findByEmail("nobody@example.com")).thenReturn(Optional.empty());

        Throwable error = catchThrowable(() -> userService.login(
                new LoginRequest("nobody@example.com", "secret123")));

        assertStatus(error, 401);
        verify(jwtService, never()).generateToken(any());
    }
}