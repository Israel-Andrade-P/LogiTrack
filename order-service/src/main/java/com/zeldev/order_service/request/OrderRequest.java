package com.zeldev.order_service.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Order details. The customer ID is taken from the bearer token.")
public record OrderRequest(
        @NotBlank @Schema(description = "Pickup address", example = "12 Main Street", requiredMode = Schema.RequiredMode.REQUIRED)
        String pickupAddress,
        @NotBlank @Schema(description = "Delivery destination address", example = "40 Oak Avenue", requiredMode = Schema.RequiredMode.REQUIRED)
        String deliveryAddress,
        @Schema(description = "Optional description of the package", example = "Small parcel")
        String packageDescription,
        @Positive @Schema(description = "Optional package weight; if supplied it must be positive", example = "2.5")
        BigDecimal packageWeight
) {}
