package com.example.midisims.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class SalesResponse {

    private Long saleId;

    private LocalDateTime saleDate;

    private BigDecimal totalAmount;

    private String message;
}