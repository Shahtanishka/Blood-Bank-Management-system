package com.bloodbank.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class BloodRequestDTO {
    @NotBlank
    private String bloodType;
    @Min(1)
    private Integer unitsRequired;
}
