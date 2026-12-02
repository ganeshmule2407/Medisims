package com.example.midisims.service;

import com.example.midisims.dto.SaleMedicineRequest;
import com.example.midisims.dto.ValidatedSaleItem;
import com.example.midisims.model.Inventory;
import com.example.midisims.model.Medicine;
import com.example.midisims.repository.InventoryRepository;
import com.example.midisims.repository.MedicineRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SalesValidationService {

    private final MedicineRepository medicineRepository;
    private final InventoryRepository inventoryRepository;
    private final InventoryHelperService helperService;

    public SalesValidationService(
            MedicineRepository medicineRepository,
            InventoryRepository inventoryRepository,
            InventoryHelperService helperService) {

        this.medicineRepository = medicineRepository;
        this.inventoryRepository = inventoryRepository;
        this.helperService = helperService;
    }

    public List<ValidatedSaleItem> validate(
            List<SaleMedicineRequest> requests,
            Long pharmacyId) {

        List<ValidatedSaleItem> validatedItems = new ArrayList<>();

        for (SaleMedicineRequest request : requests) {

            if (request.getQuantity() == null ||
                    request.getQuantity() <= 0) {

                throw new IllegalArgumentException(
                        "Quantity must be greater than zero"
                );
            }

            // 1. Generate fingerprint
            String fingerprint =
                    helperService.createCompositionFingerprint(
                            request.getComposition()
                    );

            // 2. Find exact medicine
            Optional<Medicine> medicine =
                    medicineRepository
                            .findByMedicineNameAndStrengthAndCompositionFingerprint(
                                    request.getMedicineName(),
                                    request.getStrength(),
                                    fingerprint
                            );

            if (medicine.isEmpty()) {

                throw new IllegalArgumentException(
                        "Medicine not found: "
                                + request.getMedicineName()
                );
            }

            // 3. Find this pharmacy's inventory
            Optional<Inventory> inventory =
                    inventoryRepository
                            .findByPharmacy_PharmacyIdAndMedicine_MedicineId(
                                    pharmacyId,
                                    medicine.get().getMedicineId()
                            );

            if (inventory.isEmpty()) {

                throw new IllegalArgumentException(
                        "Medicine is not available in this pharmacy: "
                                + request.getMedicineName()
                );
            }

            // 4. Validate quantity
            if (inventory.get().getTotalQuantity()
                    < request.getQuantity()) {

                throw new IllegalArgumentException(
                        "Insufficient stock for "
                                + request.getMedicineName()
                );
            }

            validatedItems.add(
                    new ValidatedSaleItem(
                            request,
                            medicine.get(),
                            inventory.get()
                    )
            );
        }

        return validatedItems;
    }
}