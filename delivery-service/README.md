# Delivery Service

Delivery Service consumes order events, assigns available couriers, tracks delivery status, and exposes courier and administrator queries. It stores deliveries and its local courier availability roster in PostgreSQL.

## API

All API endpoints require a bearer JWT.

| Method | Path | Description | Access |
| --- | --- | --- | --- |
| `GET` | `/deliveries/mine` | List the caller’s deliveries | `DOOR_DASHER` |
| `GET` | `/deliveries/{orderId}` | Fetch the caller’s delivery for an order | Assigned `DOOR_DASHER` |
| `GET` | `/deliveries/admin` | List all deliveries | `ADMIN` |

List endpoints default to 20 rows sorted by `createdAt` descending and accept Spring `page`, `size`, and `sort` parameters.

## Event flow and data

- `order-created`: creates a delivery and assigns the first available courier. If none is available, the delivery is stored as `PENDING_ASSIGNMENT`.
- `status-updated`: when the new order status is `CANCELLED`, the delivery is marked cancelled and its assigned courier is made available again.
- Delivery statuses include `PENDING_ASSIGNMENT`, `ASSIGNED`, `PICKED_UP`, `IN_TRANSIT`, `DELIVERED`, and `CANCELLED`.
- PostgreSQL database: the name configured by `DELIVERY_DATABASE`; schema is managed with Flyway migrations.
- On startup, if the `couriers` table is empty, the service inserts 15 available couriers with generated UUIDs. These are test roster records and are not automatically registered as login accounts in User Service.

For courier endpoints to return a courier’s records, the JWT subject must match the assigned courier ID and the token must contain the `DOOR_DASHER` role. Administrator listing requires `ADMIN`.

## Run and test

From the repository root:

```bash
docker compose up --build -d postgres kafka discovery-service delivery-service
docker compose logs -f delivery-service
```

The local port is 9003. Swagger UI is included at `/swagger-ui/index.html`; the OpenAPI document is at `/v3/api-docs`.

Run unit and application tests with `./mvnw test` from this directory.
