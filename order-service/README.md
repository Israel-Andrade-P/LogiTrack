# Order Service

Order Service creates and queries customer orders, enforces allowed status changes, and publishes order events to Kafka. It stores order records in its own PostgreSQL database.

## API

All endpoints require a bearer JWT. The customer ID is taken from the token subject.

| Method | Path | Description | Access |
| --- | --- | --- | --- |
| `POST` | `/orders/place` | Create an order | Authenticated user |
| `GET` | `/orders/{id}` | Fetch one of the caller’s orders | Owner |
| `GET` | `/orders` | List the caller’s orders | Authenticated user |
| `GET` | `/orders/admin` | List all orders | `ADMIN` |
| `POST` | `/orders/{id}/cancel` | Cancel an order that is still `CREATED` | Owner |
| `PATCH` | `/orders/{id}/status` | Advance an order status | `ADMIN` or `DOOR_DASHER` |

Order request example:

```json
{
  "pickupAddress": "12 Main Street",
  "deliveryAddress": "40 Oak Avenue",
  "packageDescription": "Small parcel",
  "packageWeight": 2.5
}
```

The response includes `orderId`, `status`, `createdAt`, and `updatedAt`. The initial status is `CREATED`. The allowed progression is `CREATED → COLLECTED → IN_TRANSIT → DELIVERED`; cancellation is allowed from `CREATED` only. A status update request uses `{"status":"COLLECTED"}`.

List endpoints are pageable. They default to 20 rows sorted by `createdAt` descending. Spring’s `page`, `size`, and `sort` query parameters can override those defaults.

## Events and storage

- PostgreSQL database: the name configured by `ORDER_DATABASE`
- Flyway migration: `src/main/resources/db/migration`
- `order-created`: published when an order is created. Delivery Service and Tracking Service consume it.
- `status-updated`: published on cancellation or status transition. Delivery Service handles cancellation; Tracking Service records status history.

Events use the order ID as the Kafka message key. The created event includes order/customer IDs, addresses, package details, and creation time. The status event includes previous and new status and its occurrence time.

## Run and test

From the repository root:

```bash
docker compose up --build -d postgres kafka discovery-service order-service
docker compose logs -f order-service
```

The local port is 9002. Swagger UI is included at `/swagger-ui/index.html`; the OpenAPI document is at `/v3/api-docs`.

Run unit and application tests with `./mvnw test` from this directory.
