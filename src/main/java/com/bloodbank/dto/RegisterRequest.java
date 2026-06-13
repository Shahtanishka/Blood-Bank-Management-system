package com.bloodbank.dto;

import com.bloodbank.entity.Donor;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RegisterRequest {
    @NotBlank
    private String username;
    @Email @NotBlank
    private String email;
    @NotBlank
    private String password;
    private String gender;
    private Donor.Role role = Donor.Role.DONOR;
}
