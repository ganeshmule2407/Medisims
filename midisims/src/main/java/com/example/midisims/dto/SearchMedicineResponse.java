package com.example.midisims.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SearchMedicineResponse {

    private String medicineName;

    private String msg;

    private List<PharmacyStockDTO> pharmacies;

    private List<MedicineMatchDTO> matches;


    // Constructor for responses without multiple medicine matches.
    public SearchMedicineResponse(
            String medicineName,
            String msg,
            List<PharmacyStockDTO> pharmacies) {

        this(
                medicineName,
                msg,
                pharmacies,
                List.of()
        );
    }
}