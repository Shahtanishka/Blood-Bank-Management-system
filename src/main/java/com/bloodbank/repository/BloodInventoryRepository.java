package com.bloodbank.repository;

import com.bloodbank.entity.BloodInventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface BloodInventoryRepository extends JpaRepository<BloodInventory, Long> {
    Optional<BloodInventory> findByBloodType(String bloodType);

    @Modifying
    @Query("UPDATE BloodInventory b SET b.units = b.units + :units WHERE b.bloodType = :bloodType")
    int addUnits(String bloodType, int units);

    @Modifying
    @Query("UPDATE BloodInventory b SET b.units = b.units - :units WHERE b.bloodType = :bloodType AND b.units >= :units")
    int reduceUnits(String bloodType, int units);
}
