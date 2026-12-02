package com.example.midisims.controller;

import com.example.midisims.dto.*;
import com.example.midisims.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/inventory")
@CrossOrigin(origins = "http://localhost:5173")
public class InventoryController {

    @Autowired
    InventoryService service;

    @PostMapping("/add-stock")
    public String addStockManual(
            @RequestBody BulkStockRequest request,
            @RequestAttribute("pharmacyId") Long pharmacyId) {

        return service.addStock(request, pharmacyId);
    }

    @GetMapping("/searchMedicine")
    public SearchMedicineResponse searchMedicine(
            @RequestParam String medicineName,
            @RequestParam String strength) {

        SearchMedicineRequest request =
                new SearchMedicineRequest();

        request.setMedicineName(medicineName);
        request.setStrength(strength);

        return service.searchMedicine(request);
    }

    @PostMapping("/searchMedicine")
    public SearchMedicineResponse searchMedicineByComposition(
            @RequestBody SearchMedicineRequest request) {

        return service.searchMedicine(request);
    }

    @GetMapping("/my-stock")
    public List<MyStockDTO> getMyStock(
            @RequestAttribute("pharmacyId") Long pharmacyId) {

        return service.getMyStock(pharmacyId);
    }

    @GetMapping("/expiry-status")
    public ExpiryStatusResponse getExpiryStatus(
            @RequestAttribute("pharmacyId") Long pharmacyId) {

        return service.getExpiryStatus(pharmacyId);
    }

    @DeleteMapping("/remove-expired")
    public ExpiredStockRemovalResponse removeExpiredStock(
            @RequestAttribute("pharmacyId") Long pharmacyId) {

        return service.removeExpiredStock(pharmacyId);
    }
}