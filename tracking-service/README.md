# Tracking Service

Tracking Service consumes order events and stores an append-only history for each order in MongoDB. It exposes an owner-checked endpoint to retrieve that history.

## API

| Method | Path | Description | Access |
| --- | --- | --- | --- |
| `GET` | `/tracking/orders/{orderId}` | Return the caller’s order history, oldest event first | Owner, bearer JWT required |

Each history item includes `customerId`, `orderId`, `eventType`, `occurredAt`, and `description`. The query checks both order ID and customer ID from the JWT subject.

## Events and storage

Tracking Service consumes:

- `order-created`, recorded as a `CREATED` history item.
- `status-updated`, recorded with the new order status and a description of the transition.

The MongoDB database defaults to `tracking-db`; the collection is `tracking` and is created when MongoDB first saves a document. Compose connects through `mongodb:27017` and persists data in the `mongodb-data` volume.

## Run and test

From the repository root:

```bash
docker compose up --build -d mongodb kafka discovery-service tracking-service
docker compose logs -f tracking-service
```

The local port is 9004. Swagger UI is included at `/swagger-ui/index.html`; the OpenAPI document is at `/v3/api-docs`.

Run unit and application tests with `./mvnw test` from this directory.
