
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

        // Identify the medicine using name, strength and composition.
        String fingerprint =
                helperService.createCompositionFingerprint(request.getComposition());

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
            medicine = helperService.createMedicine(request, fingerprint);
        }

        // Existing inventory logic.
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
            inventory = helperService.createInventory(request, medicine, pharmacyId);
        }

        // Existing batch logic.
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
            batch = helperService.createBatch(request, inventory);
        }
//        return " Stock added Successfully";
//        return new ManualAddStockResponse(
//                "Stock added successfully",
//                medicine.getMedicineName(),
//                batch.getBatchNumber(),
//                request.getQuantity(),
//                inventory.getTotalQuantity()
//        );
    }


    // Search medicine and return pharmacy name, quantity and location.
    @Transactional(readOnly = true)
    public SearchMedicineResponse searchMedicine(
            SearchMedicineRequest request) {

        List<PharmacyStockDTO> pharmacies = new ArrayList<>();

        Optional<Medicine> medicine;

        // If composition is supplied, match the complete composition.
        if (request.getComposition() != null
                && !request.getComposition().isEmpty()) {

            String fingerprint =
                    helperService.createCompositionFingerprint(request.getComposition());

            medicine = medicineRepository
                    .findByMedicineNameAndStrengthAndCompositionFingerprint(
                            request.getMedicineName(),
                            request.getStrength(),
                            fingerprint
                    );

        } else {
            // Backward-compatible search by name and strength.
            medicine = medicineRepository.findByMedicineNameAndStrength(
                    request.getMedicineName(),
                    request.getStrength()
            );
        }

        if (medicine.isEmpty()) {
            return new SearchMedicineResponse(
                    request.getMedicineName(),
                    "Medicine Not Found",
                    pharmacies
            );
        }

        List<Inventory> inventories =
                inventoryRepository
                        .findByMedicine_MedicineIdAndTotalQuantityGreaterThan(
                                medicine.get().getMedicineId(),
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

                pharmacies.add(
                        new PharmacyStockDTO(
                                pharmacy.getPharmacyName(),
                                inventory.getTotalQuantity(),
                                pharmacy.getLocation()
                        )
                );
            }
        }

        return new SearchMedicineResponse(
                request.getMedicineName(),
                "Stock found",
                pharmacies
        );
    }
    @Transactional
    public String addStock(BulkStockRequest request, Long pharmacyId) {
        Pharmacy pharmacy = pharmacyRepository.findByPharmacyId(pharmacyId);

        if (pharmacy == null) {
            throw new RuntimeException("Pharmacy Not found");
        }
        if (request == null ||
                request.getItems() == null ||
                request.getItems().isEmpty()) {

            throw new RuntimeException("No stock items provided");
        }
        for(ManualAddStockRequest item : request.getItems()){
            addStockInternal(item ,pharmacyId);
        }
         return " Stock added Successfully";
    }
}
