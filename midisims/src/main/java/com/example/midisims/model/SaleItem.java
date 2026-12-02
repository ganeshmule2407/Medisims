package com.example.midisims.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class SaleItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long saleItemId;

    @ManyToOne
    @JoinColumn(name = "sale_id")
    private Sale sale;

    @ManyToOne
    @JoinColumn(name = "medicine_id")
    private Medicine medicine;

    private Integer quantity;

    private BigDecimal sellingPrice;

    private BigDecimal amount;

    @OneToMany(
            mappedBy = "saleItem",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<SaleBatchAllocation> batchAllocations =
            new ArrayList<>();
}