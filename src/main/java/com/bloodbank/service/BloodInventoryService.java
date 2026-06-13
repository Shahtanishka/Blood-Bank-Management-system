package com.bloodbank.service;

import com.bloodbank.entity.BloodInventory;
import com.bloodbank.repository.BloodInventoryRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class BloodInventoryService {

    private final BloodInventoryRepository inventoryRepository;

    public BloodInventoryService(BloodInventoryRepository inventoryRepository) {
        this.inventoryRepository = inventoryRepository;
    }

    public List<BloodInventory> getAllStock() {
        return inventoryRepository.findAll();
    }

    public BloodInventory getByBloodType(String bloodType) {
        return inventoryRepository.findByBloodType(bloodType)
                .orElseThrow(() -> new IllegalArgumentException("Blood type not found: " + bloodType));
    }

    @Transactional
    public BloodInventory addUnits(String bloodType, int units) {
        BloodInventory inv = inventoryRepository.findByBloodType(bloodType)
                .orElseGet(() -> {
                    BloodInventory newInv = new BloodInventory();
                    newInv.setBloodType(bloodType);
                    newInv.setUnits(0);
                    return inventoryRepository.save(newInv);
                });
        inv.setUnits(inv.getUnits() + units);
        return inventoryRepository.save(inv);
    }

    @Transactional
    public BloodInventory reduceUnits(String bloodType, int units) {
        BloodInventory inv = getByBloodType(bloodType);
        if (inv.getUnits() < units) {
            throw new IllegalStateException("Insufficient blood units for type: " + bloodType);
        }
        inv.setUnits(inv.getUnits() - units);
        return inventoryRepository.save(inv);
    }
}
