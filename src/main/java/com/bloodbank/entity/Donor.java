package com.bloodbank.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "donor_register")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Donor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "donor_id")
    private Long id;

    @NotBlank
    @Column(name = "donor_username", nullable = false)
    private String username;

    @Email
    @NotBlank
    @Column(name = "donor_email", nullable = false, unique = true)
    private String email;

    @NotBlank
    @Column(name = "donor_password", nullable = false)
    private String password;

    @Column(name = "donor_gender")
    private String gender;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role = Role.DONOR;

    public enum Role {
        DONOR, RECEIVER, ADMIN
    }
}
