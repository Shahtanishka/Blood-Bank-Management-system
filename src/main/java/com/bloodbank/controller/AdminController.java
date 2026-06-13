package com.bloodbank.controller;

import com.bloodbank.entity.BloodInventory;
import com.bloodbank.entity.BloodRequest;
import com.bloodbank.entity.DonorAppointment;
import com.bloodbank.service.BloodInventoryService;
import com.bloodbank.service.BloodRequestService;
import com.bloodbank.service.DonorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin", description = "Admin-only operations")
@SecurityRequirement(name = "bearerAuth")
public class AdminController {

    private final BloodInventoryService inventoryService;
    private final DonorService donorService;
    private final BloodRequestService requestService;

    public AdminController(BloodInventoryService inventoryService,
                           DonorService donorService,
                           BloodRequestService requestService) {
        this.inventoryService = inventoryService;
        this.donorService = donorService;
        this.requestService = requestService;
    }

    @GetMapping("/inventory")
    @Operation(summary = "View all blood stock")
    public ResponseEntity<List<BloodInventory>> getAllStock() {
        return ResponseEntity.ok(inventoryService.getAllStock());
    }

    @PostMapping("/inventory/{bloodType}/add")
    @Operation(summary = "Add units to blood stock")
    public ResponseEntity<BloodInventory> addStock(@PathVariable String bloodType,
                                                    @RequestParam int units) {
        return ResponseEntity.ok(inventoryService.addUnits(bloodType, units));
    }

    @GetMapping("/appointments/pending")
    @Operation(summary = "View all pending donor appointments")
    public ResponseEntity<List<DonorAppointment>> getPendingAppointments() {
        return ResponseEntity.ok(donorService.getPendingAppointments());
    }

    @PutMapping("/appointments/{id}/approve")
    @Operation(summary = "Approve donor appointment and update stock")
    public ResponseEntity<DonorAppointment> approveAppointment(@PathVariable Long id) {
        return ResponseEntity.ok(donorService.approveAppointment(id));
    }

    @GetMapping("/requests/pending")
    @Operation(summary = "View all pending blood requests")
    public ResponseEntity<List<BloodRequest>> getPendingRequests() {
        return ResponseEntity.ok(requestService.getPendingRequests());
    }

    @PutMapping("/requests/{id}/approve")
    @Operation(summary = "Approve blood request and deduct from stock")
    public ResponseEntity<BloodRequest> approveRequest(@PathVariable Long id) {
        return ResponseEntity.ok(requestService.approveRequest(id));
    }
}
