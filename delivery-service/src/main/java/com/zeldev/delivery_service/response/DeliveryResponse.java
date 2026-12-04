package com.zeldev.delivery_service.response;

import com.zeldev.delivery_service.enumeration.DeliveryStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Delivery assignment and its current status")
public record DeliveryResponse(
        @Schema(description = "Order ID associated with this delivery")
        String orderId,
        @Schema(description = "Assigned courier's user ID; null when awaiting assignment")
        String courierId,
        String pickupAddress,
        String deliveryAddress,
        String packageDescription,
        BigDecimal packageWeight,
        @Schema(description = "Current delivery status", example = "ASSIGNED")
        DeliveryStatus status,
        Instant createdAt,
        Instant updatedAt
) {
}
