package com.zeldev.order_service.request;

import com.zeldev.order_service.enumeration.OrderStatus;
import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Requested next order status")
public record OrderStatusRequest(
        @NotNull @Schema(description = "Next status in the order lifecycle", example = "COLLECTED", requiredMode = Schema.RequiredMode.REQUIRED)
        OrderStatus status
) {
}
