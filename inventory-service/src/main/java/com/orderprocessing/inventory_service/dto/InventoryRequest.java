package com.orderprocessing.inventory_service.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record InventoryRequest(

        @NotBlank(message = "SKU is required")
        String sku,

        @NotNull
        @Min(value = 0, message = "Quantity cannot be negative")
        Integer availableQuantity

) {}
