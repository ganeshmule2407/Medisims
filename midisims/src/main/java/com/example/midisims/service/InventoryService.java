package com.example.midisims.service;

import com.example.midisims.dto.*;
import com.example.midisims.model.Batch;
import com.example.midisims.model.Inventory;
import com.example.midisims.model.Medicine;
import com.example.midisims.model.Pharmacy;
import com.example.midisims.repository.BatchRepository;
import com.example.midisims.repository.InventoryRepository;
import com.example.midisims.repository.MedicineRepository;
import com.example.midisims.repository.PharmacyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class InventoryService {

    @Autowired
    PharmacyRepository pharmacyRepository;

    @Autowired
    InventoryRepository inventoryRepository;

    @Autowired
    BatchRepository batchRepository;

    @Autowired
    MedicineRepository medicineRepository;

    @Autowired
    InventoryHelperService helperService;


    // Add stock while preserving the existing Inventory -> Batch logic.
    private void addStockInternal(
            ManualAddStockRequest request,
            Long pharmacyId) {

        Inventory inventory;
        Batch batch;

        // Generate composition fingerprint.
        String fingerprint =
                helperService.createCompositionFingerprint(
                        request.getComposition()
                );

        // Check whether the exact medicine already exists.
        Optional<Medicine> existingMedicine =
                medicineRepository
                        .findByMedicineNameAndStrengthAndCompositionFingerprint(
                                request.getMedicineName(),
                                request.getStrength(),
                                fingerprint
                        );

        Medicine medicine;

        if (existingMedicine.isPresent()) {

            medicine = existingMedicine.get();

        } else {

            medicine = helperService.createMedicine(
                    request,
                    fingerprint
            );
        }

        // Find inventory belonging to this pharmacy and medicine.
        Optional<Inventory> existingInventory =
                inventoryRepository
                        .findByPharmacy_PharmacyIdAndMedicine_MedicineId(
                                pharmacyId,
                                medicine.getMedicineId()
                        );

        if (existingInventory.isPresent()) {

            inventory = existingInventory.get();

            Long updatedQuantity =
                    inventory.getTotalQuantity() + request.getQuantity();

            inventory.setTotalQuantity(updatedQuantity);

            inventoryRepository.save(inventory);

        } else {

            inventory = helperService.createInventory(
                    request,
                    medicine,
                    pharmacyId
            );
        }

        // Check whether this batch already exists.
        Optional<Batch> existingBatch =
                batchRepository.findByInventory_InventoryIdAndBatchNumber(
                        inventory.getInventoryId(),
                        request.getBatchNumber()
                );

        if (existingBatch.isPresent()) {

            batch = existingBatch.get();

            Long updatedQuantity =
                    batch.getTotalQuantity() + request.getQuantity();

            batch.setTotalQuantity(updatedQuantity);

            batchRepository.save(batch);

        } else {

            batch = helperService.createBatch(
                    request,
                    inventory
            );
        }
    }


    // Search medicine and return pharmacy name, quantity and location.
    @Transactional(readOnly = true)
    public SearchMedicineResponse searchMedicine(
            SearchMedicineRequest request) {

        List<PharmacyStockDTO> pharmacies = new ArrayList<>();

        if (request == null
                || request.getMedicineName() == null
                || request.getMedicineName().isBlank()
                || request.getStrength() == null
                || request.getStrength().isBlank()) {

            throw new IllegalArgumentException(
                    "Medicine name and strength are required"
            );
        }

        Medicine medicine;

        // CASE 1: Composition is provided.
        // Identify the exact medicine using its fingerprint.
        if (request.getComposition() != null
                && !request.getComposition().isEmpty()) {

            String fingerprint =
                    helperService.createCompositionFingerprint(
                            request.getComposition()
                    );

            Optional<Medicine> matchedMedicine =
                    medicineRepository
                            .findByMedicineNameAndStrengthAndCompositionFingerprint(
                                    request.getMedicineName(),
                                    request.getStrength(),
                                    fingerprint
                            );

            if (matchedMedicine.isEmpty()) {

                return new SearchMedicineResponse(
                        request.getMedicineName(),
                        "Medicine Not Found",
                        pharmacies
                );
            }

            medicine = matchedMedicine.get();

        } else {

            // CASE 2: Composition is not provided.
            // Find all medicines having the same name and strength.
            List<Medicine> matches =
                    medicineRepository.findAllByMedicineNameAndStrength(
                            request.getMedicineName(),
                            request.getStrength()
                    );

            if (matches.isEmpty()) {

                return new SearchMedicineResponse(
                        request.getMedicineName(),
                        "Medicine Not Found",
                        pharmacies
                );
            }

            // More than one medicine means the identity is ambiguous.
            if (matches.size() > 1) {

                List<MedicineMatchDTO> medicineMatches =
                        matches.stream()
                                .map(item -> new MedicineMatchDTO(
                                        item.getMedicineId(),
                                        item.getMedicineName(),
                                        item.getStrength(),
                                        item.getManufacturer()
                                ))
                                .toList();

                return new SearchMedicineResponse(
                        request.getMedicineName(),
                        "Multiple medicines found. Provide composition to identify the exact medicine.",
                        pharmacies,
                        medicineMatches
                );
            }

            // Exactly one medicine was found.
            medicine = matches.get(0);
        }

        // Find pharmacies having available stock of this medicine.
        List<Inventory> inventories =
                inventoryRepository
                        .findByMedicine_MedicineIdAndTotalQuantityGreaterThan(
                                medicine.getMedicineId(),
                                0
                        );

        if (inventories.isEmpty()) {

            return new SearchMedicineResponse(
                    request.getMedicineName(),
                    "Medicine Not Available",
                    pharmacies
            );
        }

        for (Inventory inventory : inventories) {

            if (inventory.getTotalQuantity() > 0) {

                Pharmacy pharmacy = inventory.getPharmacy();

                pharmacies.add(new PharmacyStockDTO(
                        pharmacy.getPharmacyName(),
                        inventory.getTotalQuantity(),
                        pharmacy.getLocation()
                ));
            }
        }

        return new SearchMedicineResponse(
                request.getMedicineName(),
                "Stock found",
                pharmacies
        );
    }


    // Bulk stock addition.
    @Transactional
    public String addStock(
            BulkStockRequest request,
            Long pharmacyId) {

        Pharmacy pharmacy =
                pharmacyRepository.findByPharmacyId(pharmacyId);

        if (pharmacy == null) {
            throw new RuntimeException("Pharmacy Not found");
        }

        if (request == null
                || request.getItems() == null
                || request.getItems().isEmpty()) {

            throw new RuntimeException("No stock items provided");
        }

        for (ManualAddStockRequest item : request.getItems()) {

            addStockInternal(item, pharmacyId);
        }

        return "Stock added Successfully";
    }

    @Transactional(readOnly = true)
    public List<MyStockDTO> getMyStock(Long pharmacyId) {

        List<Inventory> inventories =
                inventoryRepository
                        .findByPharmacy_PharmacyId(pharmacyId);

        List<MyStockDTO> stockList =
                new ArrayList<>();

        for (Inventory inventory : inventories) {

            Medicine medicine =
                    inventory.getMedicine();

            stockList.add(
                    new MyStockDTO(
                            inventory.getInventoryId(),
                            medicine.getMedicineName(),
                            medicine.getStrength(),
                            medicine.getManufacturer(),
                            inventory.getTotalQuantity()
                    )
            );
        }

        return stockList;
    }

    @Transactional(readOnly = true)
    public ExpiryStatusResponse getExpiryStatus(
            Long pharmacyId) {

        List<Batch> batches =
                batchRepository
                        .findByInventory_Pharmacy_PharmacyId(
                                pharmacyId
                        );

        LocalDate today =
                LocalDate.now();

        LocalDate nearExpiryDate =
                today.plusDays(30);

        List<ExpiryStockDTO> expired =
                new ArrayList<>();

        List<ExpiryStockDTO> nearExpiry =
                new ArrayList<>();

        for (Batch batch : batches) {

            if (batch.getTotalQuantity() == null
                    || batch.getTotalQuantity() <= 0) {

                continue;
            }

            LocalDate expiry =
                    batch.getExpiry();

            ExpiryStockDTO dto =
                    new ExpiryStockDTO(
                            batch.getBatchId(),
                            batch.getInventory()
                                    .getMedicine()
                                    .getMedicineName(),
                            batch.getInventory()
                                    .getMedicine()
                                    .getStrength(),
                            batch.getBatchNumber(),
                            expiry,
                            batch.getTotalQuantity()
                    );

            if (expiry.isBefore(today)) {

                expired.add(dto);

            } else if (
                    !expiry.isAfter(nearExpiryDate)
            ) {

                nearExpiry.add(dto);
            }
        }

        return new ExpiryStatusResponse(
                expired,
                nearExpiry
        );
    }

    @Transactional
    public ExpiredStockRemovalResponse removeExpiredStock(
            Long pharmacyId) {

        List<Batch> expiredBatches =
                batchRepository
                        .findByInventory_Pharmacy_PharmacyIdAndExpiryBefore(
                                pharmacyId,
                                LocalDate.now()
                        );

        List<ExpiredStockRemovalDTO> removedBatches =
                new ArrayList<>();

        long totalQuantityRemoved = 0;

        for (Batch batch : expiredBatches) {

            Long quantity =
                    batch.getTotalQuantity();

            if (quantity == null || quantity <= 0) {
                continue;
            }

            Inventory inventory =
                    batch.getInventory();

            inventory.setTotalQuantity(
                    inventory.getTotalQuantity()
                            - quantity
            );

            inventoryRepository.save(inventory);

            removedBatches.add(
                    new ExpiredStockRemovalDTO(
                            batch.getBatchId(),
                            inventory.getMedicine()
                                    .getMedicineName(),
                            batch.getBatchNumber(),
                            batch.getExpiry(),
                            quantity
                    )
            );

            totalQuantityRemoved += quantity;

            batchRepository.delete(batch);
        }

        return new ExpiredStockRemovalResponse(
                removedBatches.size(),
                totalQuantityRemoved,
                removedBatches
        );
    }
}