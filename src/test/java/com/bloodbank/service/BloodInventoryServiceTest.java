package com.bloodbank.service;

import com.bloodbank.entity.BloodInventory;
import com.bloodbank.repository.BloodInventoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("BloodInventoryService Unit Tests")
class BloodInventoryServiceTest {

    @Mock
    private BloodInventoryRepository inventoryRepository;

    @InjectMocks
    private BloodInventoryService inventoryService;

    private BloodInventory sampleInventory;

    @BeforeEach
    void setUp() {
        sampleInventory = new BloodInventory(1L, "A+", 10);
    }

    @Test
    @DisplayName("Should return inventory for a valid blood type")
    void getByBloodType_shouldReturnInventory() {
        when(inventoryRepository.findByBloodType("A+")).thenReturn(Optional.of(sampleInventory));

        BloodInventory result = inventoryService.getByBloodType("A+");

        assertThat(result.getBloodType()).isEqualTo("A+");
        assertThat(result.getUnits()).isEqualTo(10);
    }

    @Test
    @DisplayName("Should throw exception for unknown blood type")
    void getByBloodType_shouldThrowWhenNotFound() {
        when(inventoryRepository.findByBloodType("Z+")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inventoryService.getByBloodType("Z+"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Blood type not found");
    }

    @Test
    @DisplayName("Should add units to existing stock")
    void addUnits_shouldIncreaseStock() {
        when(inventoryRepository.findByBloodType("A+")).thenReturn(Optional.of(sampleInventory));
        when(inventoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        BloodInventory result = inventoryService.addUnits("A+", 5);

        assertThat(result.getUnits()).isEqualTo(15);
    }

    @Test
    @DisplayName("Should reduce units when stock is sufficient")
    void reduceUnits_shouldDecreaseStock() {
        when(inventoryRepository.findByBloodType("A+")).thenReturn(Optional.of(sampleInventory));
        when(inventoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        BloodInventory result = inventoryService.reduceUnits("A+", 4);

        assertThat(result.getUnits()).isEqualTo(6);
    }

    @Test
    @DisplayName("Should throw when reducing more units than available")
    void reduceUnits_shouldThrowWhenInsufficientStock() {
        when(inventoryRepository.findByBloodType("A+")).thenReturn(Optional.of(sampleInventory));

        assertThatThrownBy(() -> inventoryService.reduceUnits("A+", 20))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Insufficient blood units");
    }

    @Test
    @DisplayName("Should create new inventory entry if blood type does not exist")
    void addUnits_shouldCreateNewEntryIfNotExists() {
        BloodInventory newInv = new BloodInventory(null, "B-", 0);
        when(inventoryRepository.findByBloodType("B-")).thenReturn(Optional.empty());
        when(inventoryRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        BloodInventory result = inventoryService.addUnits("B-", 3);

        assertThat(result.getUnits()).isEqualTo(3);
    }
}
