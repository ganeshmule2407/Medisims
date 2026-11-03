package com.example.midisims.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class InvoiceExtractionResponse {
    private String message;
    private Integer itemCount;
    private Double ocrTimeSeconds;
    private List<ManualAddStockRequest> items;
}
