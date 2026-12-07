package com.orderprocessing.inventory_service.dto;

import java.time.LocalDateTime;

public record InventoryResponse(
        Long id,
        String sku,
        Integer availableQuantity,
        Integer reservedQuantity,
        LocalDateTime updatedAt
) {}
