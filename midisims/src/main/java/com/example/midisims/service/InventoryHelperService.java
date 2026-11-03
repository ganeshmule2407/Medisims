package com.example.midisims.service;

import com.example.midisims.dto.CompositionItemRequest;
import com.example.midisims.dto.ManualAddStockRequest;
import com.example.midisims.model.*;
import com.example.midisims.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
@Service
public class InventoryHelperService {
    @Autowired
    IngredientRepository ingredientRepository;

    @Autowired
    MedicineIngredientRepository medicineIngredientRepository;

    @Autowired
    PharmacyRepository pharmacyRepository;

    @Autowired
    InventoryRepository inventoryRepository;

    @Autowired
    BatchRepository batchRepository;

    @Autowired
    MedicineRepository medicineRepository;
    // Create a medicine and save its composition.
    Medicine createMedicine(
            ManualAddStockRequest request,
            String fingerprint) {

        Medicine medicine = new Medicine();

        medicine.setMedicineName(request.getMedicineName());
        medicine.setGenericName(request.getGeneralName());
        medicine.setStrength(request.getStrength());
        medicine.setManufacturer(request.getManufacturer());
        medicine.setCompositionFingerprint(fingerprint);

        medicine = medicineRepository.save(medicine);

        for (CompositionItemRequest item : request.getComposition()) {

            String normalizedName =
                    normalizeIngredientName(item.getIngredientName());

            BigDecimal amount = item.getAmount();

            if (amount == null
                    || amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Ingredient amount must be greater than zero"
                );
            }

            String unit = normalizeUnit(item.getUnit());

            Ingredient ingredient =
                    ingredientRepository
                            .findByNormalizedName(normalizedName)
                            .orElseGet(() -> {
                                Ingredient newIngredient = new Ingredient();
                                newIngredient.setNormalizedName(normalizedName);
                                return ingredientRepository.save(newIngredient);
                            });

            MedicineIngredient medicineIngredient =
                    new MedicineIngredient();

            medicineIngredient.setMedicine(medicine);
            medicineIngredient.setIngredient(ingredient);
            medicineIngredient.setAmount(amount);
            medicineIngredient.setUnit(unit);

            medicineIngredientRepository.save(medicineIngredient);
        }

        return medicine;
    }


    // Create inventory for this pharmacy and medicine.
    public Inventory createInventory(
            ManualAddStockRequest request,
            Medicine medicine,
            Long pharmacyId) {

        Inventory inventory = new Inventory();

        inventory.setPharmacy(
                pharmacyRepository.findByPharmacyId(pharmacyId)
        );

        inventory.setMedicine(medicine);
        inventory.setTotalQuantity(request.getQuantity());

        return inventoryRepository.save(inventory);
    }


    // Create a batch for the inventory.
    public Batch createBatch(
            ManualAddStockRequest request,
            Inventory inventory) {

        Batch batch = new Batch();

        batch.setInventory(inventory);
        batch.setBatchNumber(request.getBatchNumber());
        batch.setTotalQuantity(request.getQuantity());
        batch.setExpiry(request.getExpiry());
        batch.setSellingPrice(request.getSellingPrice());
        batch.setPurchasePrice(request.getPurchasePrice());

        return batchRepository.save(batch);
    }


    // Normalize ingredient names so capitalization and extra spaces
    // do not create duplicate ingredient identities.
    private String normalizeIngredientName(String name) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Ingredient name is required"
            );
        }

        return name.trim()
                .replaceAll("\\s+", " ")
                .toLowerCase(Locale.ROOT);
    }


    private String normalizeUnit(String unit) {

        if (unit == null || unit.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Ingredient unit is required"
            );
        }

        return unit.trim().toLowerCase(Locale.ROOT);
    }


    // Create a consistent fingerprint regardless of ingredient order.
    String createCompositionFingerprint(
            List<CompositionItemRequest> composition) {

        if (composition == null || composition.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one composition ingredient is required"
            );
        }

        List<String> canonicalItems = composition.stream()
                .map(item -> {

                    String name =
                            normalizeIngredientName(item.getIngredientName());

                    BigDecimal amount = item.getAmount();

                    if (amount == null
                            || amount.compareTo(BigDecimal.ZERO) <= 0) {
                        throw new IllegalArgumentException(
                                "Ingredient amount must be greater than zero"
                        );
                    }

                    String normalizedAmount =
                            amount.stripTrailingZeros().toPlainString();

                    String unit = normalizeUnit(item.getUnit());

                    return name + "|" + normalizedAmount + "|" + unit;
                })
                .sorted()
                .collect(Collectors.toList());

        // Duplicate ingredients in one composition are not allowed.
        if (canonicalItems.size()
                != canonicalItems.stream().distinct().count()) {
            throw new IllegalArgumentException(
                    "Duplicate ingredients found in composition"
            );
        }

        String canonical = String.join(";", canonicalItems);

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    canonical.getBytes(StandardCharsets.UTF_8)
            );

            StringBuilder result = new StringBuilder();

            for (byte b : hash) {
                result.append(String.format("%02x", b));
            }

            return result.toString();

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "Unable to generate composition fingerprint",
                    e
            );
        }
    }
}
