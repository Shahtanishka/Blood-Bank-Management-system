package com.bloodbank.service;

import com.bloodbank.dto.BloodRequestDTO;
import com.bloodbank.entity.BloodRequest;
import com.bloodbank.entity.Donor;
import com.bloodbank.repository.BloodRequestRepository;
import com.bloodbank.repository.DonorRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BloodRequestService {

    private final BloodRequestRepository requestRepository;
    private final DonorRepository donorRepository;
    private final BloodInventoryService inventoryService;

    public BloodRequestService(BloodRequestRepository requestRepository,
                                DonorRepository donorRepository,
                                BloodInventoryService inventoryService) {
        this.requestRepository = requestRepository;
        this.donorRepository = donorRepository;
        this.inventoryService = inventoryService;
    }

    public BloodRequest createRequest(String email, BloodRequestDTO dto) {
        Donor receiver = donorRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        BloodRequest req = new BloodRequest();
        req.setReceiver(receiver);
        req.setBloodType(dto.getBloodType());
        req.setUnitsRequired(dto.getUnitsRequired());
        req.setStatus(BloodRequest.Status.PENDING);
        return requestRepository.save(req);
    }

    public List<BloodRequest> getMyRequests(String email) {
        Donor receiver = donorRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return requestRepository.findByReceiverId(receiver.getId());
    }

    public BloodRequest approveRequest(Long requestId) {
        BloodRequest req = requestRepository.findById(requestId)
                .orElseThrow(() -> new IllegalArgumentException("Request not found"));
        // Deduct from inventory
        inventoryService.reduceUnits(req.getBloodType(), req.getUnitsRequired());
        req.setStatus(BloodRequest.Status.APPROVED);
        return requestRepository.save(req);
    }

    public List<BloodRequest> getPendingRequests() {
        return requestRepository.findByStatus(BloodRequest.Status.PENDING);
    }
}
