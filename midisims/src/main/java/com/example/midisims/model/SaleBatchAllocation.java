package com.example.midisims.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class SaleBatchAllocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long allocationId;

    @ManyToOne
    @JoinColumn(name = "sale_item_id")
    private SaleItem saleItem;

    @ManyToOne
    @JoinColumn(name = "batch_id")
    private Batch batch;

    private Long quantityConsumed;

    private BigDecimal sellingPrice;
}