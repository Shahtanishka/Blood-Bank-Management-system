package com.bloodbank.controller;

import com.bloodbank.dto.BloodRequestDTO;
import com.bloodbank.entity.BloodInventory;
import com.bloodbank.entity.BloodRequest;
import com.bloodbank.service.BloodInventoryService;
import com.bloodbank.service.BloodRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/receiver")
@Tag(name = "Receiver", description = "Receiver operations")
@SecurityRequirement(name = "bearerAuth")
public class ReceiverController {

    private final BloodRequestService requestService;
    private final BloodInventoryService inventoryService;

    public ReceiverController(BloodRequestService requestService,
                               BloodInventoryService inventoryService) {
        this.requestService = requestService;
        this.inventoryService = inventoryService;
    }

    @GetMapping("/inventory")
    @Operation(summary = "Check available blood stock")
    public ResponseEntity<List<BloodInventory>> checkStock() {
        return ResponseEntity.ok(inventoryService.getAllStock());
    }

    @PostMapping("/requests")
    @Operation(summary = "Submit a blood request")
    public ResponseEntity<BloodRequest> submitRequest(@Valid @RequestBody BloodRequestDTO dto,
                                                       Authentication auth) {
        return ResponseEntity.ok(requestService.createRequest(auth.getName(), dto));
    }

    @GetMapping("/requests")
    @Operation(summary = "View my blood requests")
    public ResponseEntity<List<BloodRequest>> myRequests(Authentication auth) {
        return ResponseEntity.ok(requestService.getMyRequests(auth.getName()));
    }
}
