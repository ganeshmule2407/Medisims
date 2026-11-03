
package com.example.midisims.controller;

import com.example.midisims.dto.*;
import com.example.midisims.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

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

    // Existing search: preserves compatibility with your current frontend.
    @GetMapping("/searchMedicine")
    public SearchMedicineResponse searchMedicine(
            @RequestParam String medicineName,
            @RequestParam String strength) {

        SearchMedicineRequest request = new SearchMedicineRequest();
        request.setMedicineName(medicineName);
        request.setStrength(strength);

        return service.searchMedicine(request);
    }

    // New search: matches medicine name, strength and composition.
    @PostMapping("/searchMedicine")
    public SearchMedicineResponse searchMedicineByComposition(
            @RequestBody SearchMedicineRequest request) {

        return service.searchMedicine(request);
    }
}
