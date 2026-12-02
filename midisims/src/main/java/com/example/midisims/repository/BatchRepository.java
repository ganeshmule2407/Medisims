package com.example.midisims.repository;

import com.example.midisims.model.Batch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BatchRepository extends JpaRepository<Batch, Long> {

    Optional<Batch> findByInventory_InventoryIdAndBatchNumber(
            Long inventoryId,
            String batchNumber
    );

    List<Batch> findByInventory_InventoryIdAndTotalQuantityGreaterThanAndExpiryGreaterThanEqualOrderByExpiryAsc(
            Long inventoryId,
            Long quantity,
            LocalDate date
    );

    List<Batch> findByInventory_Pharmacy_PharmacyId(
            Long pharmacyId
    );

    List<Batch> findByInventory_Pharmacy_PharmacyIdAndExpiryBefore(
            Long pharmacyId,
            LocalDate date
    );
}