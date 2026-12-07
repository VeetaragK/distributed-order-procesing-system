package com.orderprocessing.inventory_service.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StockUpdateRequest(

        @NotNull
        @Positive(message = "Quantity must be positive")
        Integer quantity

) {}
