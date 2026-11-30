package com.zeldev.tracking_service.response;

import com.zeldev.tracking_service.enumeration.TrackingEventType;
import lombok.Builder;

import java.time.Instant;

@Builder
public record TrackingResponse(
         String customerId,
         String orderId,
         TrackingEventType eventType,
         Instant occurredAt,
         String description
) {
}
