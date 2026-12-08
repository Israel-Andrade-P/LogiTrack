# Tracking Service

Tracking Service consumes order events from Kafka, stores an append-only history in DynamoDB, and exposes an owner-checked endpoint to retrieve that history. For local development, DynamoDB runs in LocalStack through Docker Compose.

## API

| Method | Path | Description | Access |
| --- | --- | --- | --- |
| `GET` | `/tracking/orders/{orderId}` | Return the caller’s order history, oldest event first | Owner, bearer JWT required |

Each history item includes `customerId`, `orderId`, `eventType`, `occurredAt`, and `description`. The query checks both the requested order ID and the customer ID from the JWT subject.

Swagger UI is available at `/swagger-ui/index.html`; the OpenAPI document is at `/v3/api-docs` on port `9004`.

## Kafka events and DynamoDB

Tracking Service consumes:

- `order-created`, recorded as a `CREATED` history item.
- `status-updated`, recorded with the new order status and a description of the transition.

The DynamoDB table is named `tracking-events`. Its keys are:

- `customerOrderKey`: `customerId#orderId`, used to query one customer’s order history.
- `eventKey`: a fixed-width UTC timestamp followed by an event ID, used to sort events chronologically and distinguish events at the same time.

The LocalStack initialization hook at `localstack-init/ready.d/01-create-tracking-table.sh` creates the table with on-demand billing when LocalStack becomes ready. It skips table creation if the table already exists. Compose persists LocalStack state in the `localstack-data` volume.

Tracking Service reads these settings from `application.yaml` and the environment:

| Setting | Compose value | Purpose |
| --- | --- | --- |
| `AWS_REGION` | `us-east-1` | AWS SDK signing region |
| `DYNAMODB_ENDPOINT` | `http://localstack:4566` | LocalStack endpoint inside Compose |
| `DYNAMODB_TRACKING_TABLE` | `tracking-events` | DynamoDB table name |
| `AWS_ACCESS_KEY_ID` / `AWS_SECRET_ACCESS_KEY` | `test` / `test` | LocalStack credentials |

When running Tracking Service directly on the host, the default endpoint is `http://localhost:4566`.

## Run

From the repository root, start the complete environment so Auth Service, Kafka, LocalStack, and the other services are available:

```bash
docker compose up --build -d
docker compose logs -f tracking-service
```

Check that LocalStack created the table:

```bash
docker compose exec localstack awslocal dynamodb list-tables
```

Stop the stack while preserving data with `docker compose down`. To reset LocalStack data and recreate the table on the next start, remove volumes with `docker compose down -v`.

## Tests

Run the service tests from this directory:

```bash
./mvnw test
```
