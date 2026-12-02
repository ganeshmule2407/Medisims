package com.example.midisims.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MedicineMatchDTO {

    private Long medicineId;

    private String medicineName;

    private String strength;

    private String manufacturer;
}