package com.orderprocessing.inventory_service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ReservationRequest(

        @NotNull
        Long orderId,

        @NotBlank
        String sku,

        @NotNull
        @Positive
        Integer quantity

) {}
