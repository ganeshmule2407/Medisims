package com.example.midisims.dto;

import com.example.midisims.model.Inventory;
import com.example.midisims.model.Medicine;
import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ValidatedSaleItem {

    private SaleMedicineRequest request;
    private Medicine medicine;
    private Inventory inventory;
}