package com.zeldev.tracking_service;

import com.zeldev.tracking_service.entity.TrackingEntity;
import com.zeldev.tracking_service.enumeration.TrackingEventType;
import com.zeldev.tracking_service.event.OrderCreatedEvent;
import com.zeldev.tracking_service.event.OrderStatusUpdateEvent;
import com.zeldev.tracking_service.repository.TrackingRepository;
import com.zeldev.tracking_service.response.TrackingResponse;
import com.zeldev.tracking_service.service.TrackingService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrackingServiceTests {
    @Mock
    TrackingRepository trackingRepository;

    @InjectMocks
    TrackingService trackingService;

    @Test
    @DisplayName("Should save a CREATED history event from an order-created event")
    void recordOrderCreatedTest() {
        var createdAt = Instant.parse("2026-01-01T12:00:00Z");
        var event = new OrderCreatedEvent(
                "order-123",
                "customer-456",
                "Warehouse",
                "Customer address",
                "Parcel",
                null,
                createdAt
        );

        trackingService.recordOrderCreated(event);

        var entityCaptor = ArgumentCaptor.forClass(TrackingEntity.class);
        verify(trackingRepository).save(entityCaptor.capture());

        var savedEvent = entityCaptor.getValue();
        assertThat(savedEvent.getCustomerId()).isEqualTo("customer-456");
        assertThat(savedEvent.getOrderId()).isEqualTo("order-123");
        assertThat(savedEvent.getEventType()).isEqualTo(TrackingEventType.CREATED);
        assertThat(savedEvent.getOccurredAt()).isEqualTo(createdAt);
        assertThat(savedEvent.getDescription()).isEqualTo("Order created");
    }

    @Test
    @DisplayName("Should save the new status and transition description from a status-updated event")
    void recordOrderStatusUpdateTest() {
        var occurredAt = Instant.parse("2026-01-01T12:15:00Z");
        var event = new OrderStatusUpdateEvent(
                "order-123",
                "customer-456",
                TrackingEventType.COLLECTED,
                TrackingEventType.IN_TRANSIT,
                occurredAt
        );

        trackingService.recordOrderStatusUpdate(event);

        var entityCaptor = ArgumentCaptor.forClass(TrackingEntity.class);
        verify(trackingRepository).save(entityCaptor.capture());

        var savedEvent = entityCaptor.getValue();
        assertThat(savedEvent.getCustomerId()).isEqualTo("customer-456");
        assertThat(savedEvent.getOrderId()).isEqualTo("order-123");
        assertThat(savedEvent.getEventType()).isEqualTo(TrackingEventType.IN_TRANSIT);
        assertThat(savedEvent.getOccurredAt()).isEqualTo(occurredAt);
        assertThat(savedEvent.getDescription())
                .isEqualTo("Order status changed from COLLECTED to IN_TRANSIT");
    }

    @Test
    @DisplayName("Should return chronological tracking history for the requested order and customer")
    void getOrderHistoryTest() {
        var createdAt = Instant.parse("2026-01-01T12:00:00Z");
        var collectedAt = Instant.parse("2026-01-01T12:10:00Z");
        var createdEvent = trackingEvent(TrackingEventType.CREATED, createdAt, "Order created");
        var collectedEvent = trackingEvent(TrackingEventType.COLLECTED, collectedAt, "Order status changed from CREATED to COLLECTED");

        when(trackingRepository.findAllByOrderIdAndCustomerIdOrderByOccurredAtAsc("order-123", "customer-456"))
                .thenReturn(List.of(createdEvent, collectedEvent));

        var history = trackingService.getOrderHistory("order-123", "customer-456");

        assertThat(history)
                .extracting(TrackingResponse::eventType)
                .containsExactly(TrackingEventType.CREATED, TrackingEventType.COLLECTED);
        assertThat(history)
                .extracting(TrackingResponse::occurredAt)
                .containsExactly(createdAt, collectedAt);
        assertThat(history)
                .extracting(TrackingResponse::description)
                .containsExactly("Order created", "Order status changed from CREATED to COLLECTED");
        assertThat(history).allSatisfy(response -> {
            assertThat(response.orderId()).isEqualTo("order-123");
            assertThat(response.customerId()).isEqualTo("customer-456");
        });

        verify(trackingRepository)
                .findAllByOrderIdAndCustomerIdOrderByOccurredAtAsc("order-123", "customer-456");
    }

    @Test
    @DisplayName("Should return an empty list when no history exists for the requested order and customer")
    void getEmptyOrderHistoryTest() {
        when(trackingRepository.findAllByOrderIdAndCustomerIdOrderByOccurredAtAsc("order-123", "customer-456"))
                .thenReturn(List.of());

        var history = trackingService.getOrderHistory("order-123", "customer-456");

        assertThat(history).isEmpty();
        verify(trackingRepository)
                .findAllByOrderIdAndCustomerIdOrderByOccurredAtAsc("order-123", "customer-456");
    }

    private TrackingEntity trackingEvent(TrackingEventType type, Instant occurredAt, String description) {
        return TrackingEntity.builder()
                .customerId("customer-456")
                .orderId("order-123")
                .eventType(type)
                .occurredAt(occurredAt)
                .description(description)
                .build();
    }
}
