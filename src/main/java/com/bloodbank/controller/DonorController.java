package com.bloodbank.controller;

import com.bloodbank.dto.AppointmentDTO;
import com.bloodbank.entity.DonorAppointment;
import com.bloodbank.service.DonorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/donor")
@Tag(name = "Donor", description = "Donor operations")
@SecurityRequirement(name = "bearerAuth")
public class DonorController {

    private final DonorService donorService;

    public DonorController(DonorService donorService) {
        this.donorService = donorService;
    }

    @PostMapping("/appointments")
    @Operation(summary = "Book a donation appointment")
    public ResponseEntity<DonorAppointment> bookAppointment(@Valid @RequestBody AppointmentDTO dto,
                                                             Authentication auth) {
        return ResponseEntity.ok(donorService.bookAppointment(auth.getName(), dto));
    }

    @GetMapping("/appointments")
    @Operation(summary = "View my appointments")
    public ResponseEntity<List<DonorAppointment>> myAppointments(Authentication auth) {
        return ResponseEntity.ok(donorService.getMyAppointments(auth.getName()));
    }
}
