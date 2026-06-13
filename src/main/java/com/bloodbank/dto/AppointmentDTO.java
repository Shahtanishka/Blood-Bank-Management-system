package com.bloodbank.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;

@Data
public class AppointmentDTO {
    @NotBlank
    private String bloodType;
    @NotNull @Future
    private LocalDate appointmentDate;
}
