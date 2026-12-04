package com.zeldev.order_service.response;

import com.zeldev.order_service.enumeration.OrderStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

@Builder
@Schema(description = "Order identifier, current lifecycle status, and audit timestamps")
public record OrderResponse(
        @Schema(description = "Public order ID", example = "c3a5b0d5-14cf-4e71-a69e-8d5981d40d30")
        String orderId,
        @Schema(description = "Current order lifecycle status", example = "CREATED")
        OrderStatus status,
        @Schema(description = "Creation time in UTC")
        Instant createdAt,
        @Schema(description = "Most recent update time in UTC")
        Instant updatedAt
) {}
