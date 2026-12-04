package com.zeldev.tracking_service.response;

import com.zeldev.tracking_service.enumeration.TrackingEventType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import java.time.Instant;

@Builder
@Schema(description = "One event in an order's tracking history")
public record TrackingResponse(
         @Schema(description = "Customer ID from the order's JWT subject")
         String customerId,
         @Schema(description = "Order ID")
         String orderId,
         @Schema(description = "Recorded order event", example = "CREATED")
         TrackingEventType eventType,
         @Schema(description = "Event occurrence time in UTC")
         Instant occurredAt,
         @Schema(description = "Human-readable event description")
         String description
) {
}
