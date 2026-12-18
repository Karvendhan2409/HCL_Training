package com.ngo.service;

import com.ngo.dto.request.LoginRequest;
import com.ngo.dto.request.RegisterRequest;
import com.ngo.dto.response.AuthResponse;
import com.ngo.exception.BadRequestException;
import com.ngo.exception.DuplicateResourceException;
import com.ngo.model.User;
import com.ngo.model.UserRole;
import com.ngo.repository.UserRepository;
import com.ngo.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void registersDonorWithHashedPassword() {
        RegisterRequest request = new RegisterRequest(
            "  Test Donor ",
            " Test.Donor@example.com ",
            "Password1",
            UserRole.DONOR
        );
        when(userRepository.existsByEmail("test.donor@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password1")).thenReturn("$2a$hash");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateToken("test.donor@example.com", UserRole.DONOR))
            .thenReturn("access-token");
        when(jwtService.getExpirationInstant()).thenReturn(Instant.parse("2030-01-01T00:00:00Z"));

        AuthResponse response = authService.register(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertThat(userCaptor.getValue().getName()).isEqualTo("Test Donor");
        assertThat(userCaptor.getValue().getEmail()).isEqualTo("test.donor@example.com");
        assertThat(userCaptor.getValue().getPasswordHash()).isEqualTo("$2a$hash");
        assertThat(response.accessToken()).isEqualTo("access-token");
        assertThat(response.user().role()).isEqualTo(UserRole.DONOR);
    }

    @Test
    void rejectsDuplicateEmail() {
        RegisterRequest request = new RegisterRequest(
            "Test Donor",
            "existing@example.com",
            "Password1",
            UserRole.DONOR
        );
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
            .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void rejectsPrivilegedSelfRegistration() {
        RegisterRequest request = new RegisterRequest(
            "Test Admin",
            "admin@example.com",
            "Password1",
            UserRole.ADMIN
        );

        assertThatThrownBy(() -> authService.register(request))
            .isInstanceOf(BadRequestException.class);
    }

    @Test
    void authenticatesLoginAndReturnsToken() {
        LoginRequest request = new LoginRequest(" Donor@example.com ", "Password1");
        User user = new User(
            "Test Donor",
            "donor@example.com",
            "$2a$hash",
            UserRole.DONOR
        );
        when(userRepository.findByEmail("donor@example.com")).thenReturn(Optional.of(user));
        when(jwtService.generateToken("donor@example.com", UserRole.DONOR))
            .thenReturn("access-token");
        when(jwtService.getExpirationInstant()).thenReturn(Instant.parse("2030-01-01T00:00:00Z"));

        AuthResponse response = authService.login(request);

        verify(authenticationManager).authenticate(
            new UsernamePasswordAuthenticationToken("donor@example.com", "Password1")
        );
        assertThat(response.accessToken()).isEqualTo("access-token");
        assertThat(response.user().email()).isEqualTo("donor@example.com");
    }
}
