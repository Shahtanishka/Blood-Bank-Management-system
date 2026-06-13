package com.bloodbank.service;

import com.bloodbank.config.JwtUtil;
import com.bloodbank.dto.AuthRequest;
import com.bloodbank.dto.AuthResponse;
import com.bloodbank.dto.RegisterRequest;
import com.bloodbank.entity.Donor;
import com.bloodbank.repository.DonorRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Unit Tests")
class AuthServiceTest {

    @Mock private DonorRepository donorRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("Should register new user and return JWT token")
    void register_shouldReturnToken() {
        RegisterRequest req = new RegisterRequest();
        req.setUsername("Tanishka");
        req.setEmail("tanishka@test.com");
        req.setPassword("password123");
        req.setRole(Donor.Role.DONOR);

        when(donorRepository.existsByEmail(req.getEmail())).thenReturn(false);
        when(passwordEncoder.encode(req.getPassword())).thenReturn("hashedpw");
        when(donorRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(jwtUtil.generateToken(anyString(), anyString())).thenReturn("mock.jwt.token");

        AuthResponse response = authService.register(req);

        assertThat(response.getToken()).isEqualTo("mock.jwt.token");
        assertThat(response.getUsername()).isEqualTo("Tanishka");
        assertThat(response.getRole()).isEqualTo("DONOR");
    }

    @Test
    @DisplayName("Should throw when registering with duplicate email")
    void register_shouldThrowOnDuplicateEmail() {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("existing@test.com");
        req.setPassword("pass");

        when(donorRepository.existsByEmail(req.getEmail())).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email already registered");
    }

    @Test
    @DisplayName("Should login successfully with correct credentials")
    void login_shouldReturnToken() {
        Donor donor = new Donor(1L, "Tanishka", "tanishka@test.com", "hashedpw", "F", Donor.Role.DONOR);
        AuthRequest req = new AuthRequest();
        req.setEmail("tanishka@test.com");
        req.setPassword("password123");

        when(donorRepository.findByEmail(req.getEmail())).thenReturn(Optional.of(donor));
        when(passwordEncoder.matches(req.getPassword(), donor.getPassword())).thenReturn(true);
        when(jwtUtil.generateToken(anyString(), anyString())).thenReturn("mock.jwt.token");

        AuthResponse response = authService.login(req);

        assertThat(response.getToken()).isEqualTo("mock.jwt.token");
    }

    @Test
    @DisplayName("Should throw on wrong password")
    void login_shouldThrowOnWrongPassword() {
        Donor donor = new Donor(1L, "Tanishka", "tanishka@test.com", "hashedpw", "F", Donor.Role.DONOR);
        AuthRequest req = new AuthRequest();
        req.setEmail("tanishka@test.com");
        req.setPassword("wrongpass");

        when(donorRepository.findByEmail(req.getEmail())).thenReturn(Optional.of(donor));
        when(passwordEncoder.matches(req.getPassword(), donor.getPassword())).thenReturn(false);

        assertThatThrownBy(() -> authService.login(req))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid email or password");
    }
}
