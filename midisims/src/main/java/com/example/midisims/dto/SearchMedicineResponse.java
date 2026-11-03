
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
}
