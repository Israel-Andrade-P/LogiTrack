package com.zeldev.tracking_service.entity;

import com.zeldev.tracking_service.enumeration.TrackingEventType;
import lombok.*;

import java.time.Instant;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class TrackingEntity {
    private String id;
    private String customerId;
    private String orderId;
    private TrackingEventType eventType;
    private Instant occurredAt;
    private String description;
}
