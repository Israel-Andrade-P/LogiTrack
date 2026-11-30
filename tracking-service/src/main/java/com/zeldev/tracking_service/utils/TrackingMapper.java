package com.zeldev.tracking_service.utils;

import com.zeldev.tracking_service.entity.TrackingEntity;
import com.zeldev.tracking_service.response.TrackingResponse;

public final class TrackingMapper {

    private TrackingMapper(){}

    public static TrackingResponse toResponse(TrackingEntity entity) {
        return TrackingResponse.builder()
                .customerId(entity.getCustomerId())
                .orderId(entity.getOrderId())
                .description(entity.getDescription())
                .eventType(entity.getEventType())
                .occurredAt(entity.getOccurredAt())
                .build();
    }
}
