package com.example.midisims.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ExpiredStockRemovalDTO {

    private Long batchId;
    private String medicineName;
    private String batchNumber;
    private LocalDate expiry;
    private Long quantityRemoved;
}