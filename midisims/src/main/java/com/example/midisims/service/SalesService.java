package com.example.midisims.service;

import com.example.midisims.dto.*;
import com.example.midisims.model.*;
import com.example.midisims.repository.SaleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class SalesService {

    private final SalesValidationService validationService;
    private final StockReductionService reductionService;
    private final SaleRepository saleRepository;

    public SalesService(
            SalesValidationService validationService,
            StockReductionService reductionService,
            SaleRepository saleRepository) {

        this.validationService = validationService;
        this.reductionService = reductionService;
        this.saleRepository = saleRepository;
    }

    @Transactional
    public SalesResponse bulkSaleMedicine(
            BulkSaleRequest request,
            Long pharmacyId) {

        if (request == null
                || request.getItems() == null
                || request.getItems().isEmpty()) {

            throw new IllegalArgumentException(
                    "No sale items provided"
            );
        }

        /*
         * Step 1:
         * Validate the complete sale first.
         *
         * If any medicine is invalid or stock is insufficient,
         * nothing will be reduced.
         */
        List<ValidatedSaleItem> validatedItems =
                validationService.validate(
                        request.getItems(),
                        pharmacyId
                );

        /*
         * Step 2:
         * Create the Sale record.
         */
        Sale sale = new Sale();

        sale.setPharmacyId(pharmacyId);
        sale.setSaleDate(LocalDateTime.now());

        BigDecimal totalAmount =
                BigDecimal.ZERO;

        List<SaleItem> saleItems =
                new ArrayList<>();

        /*
         * Step 3:
         * Reduce stock using FEFO and create sale items.
         */
        for (ValidatedSaleItem validatedItem
                : validatedItems) {

            List<SaleBatchAllocation> allocations =
                    reductionService.reduceStock(
                            validatedItem
                    );

            Integer quantity =
                    validatedItem
                            .getRequest()
                            .getQuantity();

            BigDecimal itemAmount =
                    BigDecimal.ZERO;

            /*
             * Calculate the amount using every consumed batch.
             *
             * Example:
             * Batch A -> 5 × ₹10
             * Batch B -> 3 × ₹12
             *
             * Total = ₹50 + ₹36 = ₹86
             */
            for (SaleBatchAllocation allocation
                    : allocations) {

                BigDecimal allocationAmount =
                        allocation
                                .getSellingPrice()
                                .multiply(
                                        BigDecimal.valueOf(
                                                allocation
                                                        .getQuantityConsumed()
                                        )
                                );

                itemAmount =
                        itemAmount.add(
                                allocationAmount
                        );
            }

            /*
             * SaleItem stores the medicine-level information.
             *
             * Since one medicine can now have multiple batch prices,
             * sellingPrice is set to null when prices differ.
             */
            BigDecimal firstBatchPrice =
                    allocations
                            .get(0)
                            .getSellingPrice();

            boolean sameSellingPrice = true;

            for (SaleBatchAllocation allocation
                    : allocations) {

                if (allocation
                        .getSellingPrice()
                        .compareTo(firstBatchPrice) != 0) {

                    sameSellingPrice = false;
                    break;
                }
            }

            SaleItem saleItem =
                    new SaleItem();

            saleItem.setSale(sale);

            saleItem.setMedicine(
                    validatedItem.getMedicine()
            );

            saleItem.setQuantity(
                    quantity
            );

            saleItem.setSellingPrice(
                    sameSellingPrice
                            ? firstBatchPrice
                            : null
            );

            saleItem.setAmount(
                    itemAmount
            );

            /*
             * Connect each batch allocation
             * with this SaleItem.
             */
            for (SaleBatchAllocation allocation
                    : allocations) {

                allocation.setSaleItem(
                        saleItem
                );
            }

            saleItem.setBatchAllocations(
                    allocations
            );

            saleItems.add(
                    saleItem
            );

            totalAmount =
                    totalAmount.add(
                            itemAmount
                    );
        }

        /*
         * Step 4:
         * Save complete sale.
         */
        sale.setItems(
                saleItems
        );

        sale.setTotalAmount(
                totalAmount
        );

        Sale savedSale =
                saleRepository.save(
                        sale
                );

        /*
         * The response still contains the sale information.
         * Bill generation will use the saved saleId.
         */
        return new SalesResponse(
                savedSale.getSaleId(),
                savedSale.getSaleDate(),
                savedSale.getTotalAmount(),
                "Sale completed successfully"
        );
    }
}