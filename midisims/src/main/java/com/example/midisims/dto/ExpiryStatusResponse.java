package com.example.midisims.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ExpiryStatusResponse {

    private List<ExpiryStockDTO> expired;
    private List<ExpiryStockDTO> nearExpiry;
}