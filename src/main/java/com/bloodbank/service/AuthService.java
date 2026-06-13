package com.bloodbank.service;

import com.bloodbank.config.JwtUtil;
import com.bloodbank.dto.AuthRequest;
import com.bloodbank.dto.AuthResponse;
import com.bloodbank.dto.RegisterRequest;
import com.bloodbank.entity.Donor;
import com.bloodbank.repository.DonorRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final DonorRepository donorRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(DonorRepository donorRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.donorRepository = donorRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse register(RegisterRequest req) {
        if (donorRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        Donor donor = new Donor();
        donor.setUsername(req.getUsername());
        donor.setEmail(req.getEmail());
        donor.setPassword(passwordEncoder.encode(req.getPassword()));
        donor.setGender(req.getGender());
        donor.setRole(req.getRole() != null ? req.getRole() : Donor.Role.DONOR);
        donorRepository.save(donor);

        String token = jwtUtil.generateToken(donor.getEmail(), donor.getRole().name());
        return new AuthResponse(token, donor.getRole().name(), donor.getUsername());
    }

    public AuthResponse login(AuthRequest req) {
        Donor donor = donorRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(req.getPassword(), donor.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        String token = jwtUtil.generateToken(donor.getEmail(), donor.getRole().name());
        return new AuthResponse(token, donor.getRole().name(), donor.getUsername());
    }
}
