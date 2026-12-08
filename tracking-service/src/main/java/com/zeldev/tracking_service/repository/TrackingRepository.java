package com.zeldev.tracking_service.repository;

import com.zeldev.tracking_service.entity.TrackingEntity;
import com.zeldev.tracking_service.enumeration.TrackingEventType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;
import software.amazon.awssdk.services.dynamodb.model.AttributeValue;
import software.amazon.awssdk.services.dynamodb.model.PutItemRequest;
import software.amazon.awssdk.services.dynamodb.model.QueryRequest;

import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Repository
public class TrackingRepository {
    private static final DateTimeFormatter EVENT_TIME_FORMAT =
            new DateTimeFormatterBuilder().appendInstant(9).toFormatter();

    private final DynamoDbClient dynamoDbClient;
    private final String tableName;

    public TrackingRepository(
            DynamoDbClient dynamoDbClient,
            @Value("${aws.dynamodb.tracking-table}") String tableName
    ) {
        this.dynamoDbClient = dynamoDbClient;
        this.tableName = tableName;
    }

    public void save(TrackingEntity event) {
        String eventId = event.getId() == null ? UUID.randomUUID().toString() : event.getId();
        event.setId(eventId);

        String customerOrderKey = event.getCustomerId() + "#" + event.getOrderId();
        String eventKey = EVENT_TIME_FORMAT.format(event.getOccurredAt()) + "#" + eventId;

        Map<String, AttributeValue> item = new HashMap<>();
        putString(item, "customerOrderKey", customerOrderKey);
        putString(item, "eventKey", eventKey);
        putString(item, "id", eventId);
        putString(item, "customerId", event.getCustomerId());
        putString(item, "orderId", event.getOrderId());
        putString(item, "eventType", event.getEventType().name());
        putString(item, "occurredAt", event.getOccurredAt().toString());
        putString(item, "description", event.getDescription());

        dynamoDbClient.putItem(PutItemRequest.builder()
                .tableName(tableName)
                .item(item)
                .build());
    }

    public List<TrackingEntity> findAllByOrderIdAndCustomerIdOrderByOccurredAtAsc(
            String orderId,
            String customerId
    ) {
        String customerOrderKey = customerId + "#" + orderId;
        Map<String, AttributeValue> values = Map.of(
                ":customerOrderKey",
                AttributeValue.builder().s(customerOrderKey).build()
        );

        List<TrackingEntity> events = new ArrayList<>();
        Map<String, AttributeValue> lastKey = null;

        do {
            QueryRequest.Builder request = QueryRequest.builder()
                    .tableName(tableName)
                    .keyConditionExpression("customerOrderKey = :customerOrderKey")
                    .expressionAttributeValues(values)
                    .scanIndexForward(true);

            if (lastKey != null && !lastKey.isEmpty()) {
                request.exclusiveStartKey(lastKey);
            }

            var response = dynamoDbClient.query(request.build());
            response.items().forEach(item -> events.add(toEntity(item)));
            lastKey = response.lastEvaluatedKey();
        } while (lastKey != null && !lastKey.isEmpty());

        return events;
    }

    private static TrackingEntity toEntity(Map<String, AttributeValue> item) {
        return TrackingEntity.builder()
                .id(stringValue(item, "id"))
                .customerId(stringValue(item, "customerId"))
                .orderId(stringValue(item, "orderId"))
                .eventType(TrackingEventType.valueOf(stringValue(item, "eventType")))
                .occurredAt(Instant.parse(stringValue(item, "occurredAt")))
                .description(stringValue(item, "description"))
                .build();
    }

    private static void putString(
            Map<String, AttributeValue> item,
            String key,
            String value
    ) {
        if (value != null) {
            item.put(key, AttributeValue.builder().s(value).build());
        }
    }

    private static String stringValue(Map<String, AttributeValue> item, String key) {
        AttributeValue value = item.get(key);
        return value == null ? null : value.s();
    }
}
