package com.example.midisims.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MyStockDTO {

    private Long inventoryId;
    private String medicineName;
    private String strength;
    private String manufacturer;
    private Long quantity;
}