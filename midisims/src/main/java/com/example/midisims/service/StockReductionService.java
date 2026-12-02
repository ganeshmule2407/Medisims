package com.example.midisims.service;

import com.example.midisims.dto.ValidatedSaleItem;
import com.example.midisims.model.Batch;
import com.example.midisims.model.Inventory;
import com.example.midisims.model.SaleBatchAllocation;
import com.example.midisims.repository.BatchRepository;
import com.example.midisims.repository.InventoryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class StockReductionService {

    private final BatchRepository batchRepository;
    private final InventoryRepository inventoryRepository;

    public StockReductionService(
            BatchRepository batchRepository,
            InventoryRepository inventoryRepository) {

        this.batchRepository = batchRepository;
        this.inventoryRepository = inventoryRepository;
    }

    public List<SaleBatchAllocation> reduceStock(
            ValidatedSaleItem validatedItem) {

        Inventory inventory =
                validatedItem.getInventory();

        Long requiredQuantity =
                validatedItem
                        .getRequest()
                        .getQuantity()
                        .longValue();

        List<Batch> batches =
                batchRepository
                        .findByInventory_InventoryIdAndTotalQuantityGreaterThanAndExpiryGreaterThanEqualOrderByExpiryAsc(
                                inventory.getInventoryId(),
                                0L,
                                LocalDate.now()
                        );

        List<SaleBatchAllocation> allocations =
                new ArrayList<>();

        for (Batch batch : batches) {

            if (requiredQuantity <= 0) {
                break;
            }

            Long available =
                    batch.getTotalQuantity();

            Long quantityToTake =
                    Math.min(
                            requiredQuantity,
                            available
                    );

            batch.setTotalQuantity(
                    available - quantityToTake
            );

            batchRepository.save(batch);

            SaleBatchAllocation allocation =
                    new SaleBatchAllocation();

            allocation.setBatch(batch);

            allocation.setQuantityConsumed(
                    quantityToTake
            );

            allocation.setSellingPrice(
                    batch.getSellingPrice()
            );

            allocations.add(allocation);

            requiredQuantity -= quantityToTake;
        }

        if (requiredQuantity > 0) {
            throw new IllegalStateException(
                    "Stock became insufficient while reducing batches"
            );
        }

        inventory.setTotalQuantity(
                inventory.getTotalQuantity()
                        - validatedItem
                        .getRequest()
                        .getQuantity()
        );

        inventoryRepository.save(inventory);

        return allocations;
    }
}