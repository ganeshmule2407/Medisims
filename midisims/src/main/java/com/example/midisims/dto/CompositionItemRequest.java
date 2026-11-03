package com.example.midisims.dto;

import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CompositionItemRequest {
    private String ingredientName;
    private BigDecimal amount;
    private String unit;
}
