package com.example.midisims.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ExpiredStockRemovalResponse {

    private int batchesRemoved;
    private long totalQuantityRemoved;
    private List<ExpiredStockRemovalDTO> removedBatches;
}