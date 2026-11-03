
package com.example.midisims.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ManualAddStockRequest {

    private String medicineName;
    private String generalName;
    private String strength;

    private String batchNumber;
    private LocalDate expiry;
    private String manufacturer;

    private Long quantity;
    private BigDecimal purchasePrice;
    private BigDecimal sellingPrice;

    private List<CompositionItemRequest> composition;
}
