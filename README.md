# LogiTrack

LogiTrack is a small delivery tracking system built as a set of Spring Boot services. Auth Service issues JWTs, User Service owns accounts, Order Service manages the order lifecycle, Delivery Service assigns couriers from its local roster, and Tracking Service stores an event history. The services communicate through REST for login credential lookup and Kafka for order events.

## Services

| Service | Responsibility | Local port | Storage |
| --- | --- | ---: | --- |
| [auth-service](auth-service/README.md) | Login, JWT signing, and public signing keys | 9000 | None |
| [user-service](user-service/README.md) | Registration, account roles, and internal credential lookup | 9001 | PostgreSQL (`USER_DATABASE`) |
| [order-service](order-service/README.md) | Create, query, cancel, and transition orders | 9002 | PostgreSQL (`ORDER_DATABASE`) |
| [delivery-service](delivery-service/README.md) | Assign couriers and expose delivery queries | 9003 | PostgreSQL (`DELIVERY_DATABASE`) |
| [tracking-service](tracking-service/README.md) | Persist and return order event history | 9004 | DynamoDB (`tracking-events` in LocalStack) |
| [discovery-service](discovery-service/README.md) | Eureka service registry | 5002 | None |

Compose also runs PostgreSQL, Kafka, and LocalStack with DynamoDB. Kafka is available to host tools at `localhost:${KAFKA_PORT}`; services inside Compose use `kafka:9092`. LocalStack is available to host tools at `http://localhost:4566`; Tracking Service uses `http://localstack:4566` inside Compose.

## Architecture and event flow

```text
Client ── login ──> Auth Service ── credential lookup (Basic Auth) ──> User Service
  │                       │                                             │
  │                       └── signs JWT with RSA key                   └── PostgreSQL
  └── bearer JWT ──> Order Service ── order-created/status-updated ──> Kafka
                                                        ├──> Delivery Service ──> PostgreSQL
                                                        └──> Tracking Service ──> DynamoDB (LocalStack)
```

Order statuses are `CREATED → COLLECTED → IN_TRANSIT → DELIVERED`; a `CREATED` order may instead be cancelled. Order Service publishes `order-created` when an order is placed and `status-updated` after cancellation or a status transition. Delivery Service assigns an available courier on `order-created` and handles cancellation events. Tracking Service records creation and status events in chronological history.

JWTs use the user ID as the subject, are signed with RS256, and have a 15-minute lifetime. Resource services validate the signature using Auth Service’s public JWK endpoint. Registration creates a `USER` account; `ADMIN` and `DOOR_DASHER` roles are not assigned through the public registration endpoint.

## Requirements

- Docker Engine and the Docker Compose plugin
- Java 25 if running or testing services outside Docker
- HTTPie for the request examples below (or use another HTTP client)

## Configuration

Compose reads `.env` from the repository root. It must include the LocalStack `LOCALSTACK_AUTH_TOKEN`, the service port variables, PostgreSQL credentials and database names, `KAFKA_PORT`, Eureka credentials (`USER_NAME` and `PASSWORD`), Auth-to-User-Service credentials, and the Auth Service key settings (`PRIVATE_KEY` and `PUBLIC_KEY`) used by this project. Keep the token and other credentials private. A `.gitignore` rule does not untrack a file that Git already tracks, so check that `.env` is untracked before publishing. The host-run defaults in Spring YAML use localhost; Compose overrides service addresses with container DNS names.

The current setup uses these local ports:

| Component | Port |
| --- | ---: |
| Auth Service | 9000 |
| User Service | 9001 |
| Order Service | 9002 |
| Delivery Service | 9003 |
| Tracking Service | 9004 |
| Eureka | 5002 |
| PostgreSQL | 5432 |
| LocalStack (DynamoDB API) | 4566 |
| Kafka (host listener) | `${KAFKA_PORT}` |

## Start the system

From the repository root, build and start the complete stack:

```bash
docker compose up --build -d
```

If your Docker installation requires elevated access, prefix Docker commands with `sudo`. Check service state and logs with:

```bash
docker compose ps
docker compose logs -f auth-service
```

Stop the containers while keeping database volumes:

```bash
docker compose down
```

The named volumes `logi-postgres-data`, `localstack-data`, and `auth-keys` preserve database data and Auth Service’s generated RSA keys. Removing volumes deletes persisted data; use `docker compose down -v` only when you intend to reset it. PostgreSQL’s initialization SQL runs only when its data directory is first initialized. LocalStack runs `localstack-init/ready.d/01-create-tracking-table.sh` when it becomes ready; the script creates the `tracking-events` table if it does not already exist.

## Try the APIs

Register an account. New public registrations receive the `USER` role:

```bash
http POST :9001/users/register email=kate@example.com password=123456
```

Log in and copy `accessToken` from the response:

```bash
http POST :9000/auth/login email=kate@example.com password=123456
```

Create an order using that token. The customer ID comes from the JWT subject, so it is not sent in the request body:

```bash
http POST :9002/orders/place \
  Authorization:"Bearer YOUR_ACCESS_TOKEN" \
  pickupAddress="12 Main Street" \
  deliveryAddress="40 Oak Avenue" \
  packageDescription="Small parcel" \
  packageWeight:=2.5
```

Use the returned `orderId` to fetch the order or its tracking history:

```bash
http :9002/orders/YOUR_ORDER_ID Authorization:"Bearer YOUR_ACCESS_TOKEN"
http :9004/tracking/orders/YOUR_ORDER_ID Authorization:"Bearer YOUR_ACCESS_TOKEN"
```

SpringDoc exposes Swagger UI at `/swagger-ui/index.html` and the OpenAPI document at `/v3/api-docs` for Auth, User, Order, Delivery, and Tracking Service, using each service’s local port. Discovery Service does not include the SpringDoc dependency.

## Tests

Each service has an independent Maven wrapper. Run its unit and application tests from that service directory, for example:

```bash
cd order-service
./mvnw test
```

Repeat for `auth-service`, `user-service`, `delivery-service`, `tracking-service`, and `discovery-service`. Some application-context tests may need their external dependencies or test configuration available.

## Service guides

Each directory README describes its endpoints, dependencies, and local responsibilities:

- [Auth Service](auth-service/README.md)
- [User Service](user-service/README.md)
- [Order Service](order-service/README.md)
- [Delivery Service](delivery-service/README.md)
- [Tracking Service](tracking-service/README.md)
- [Discovery Service](discovery-service/README.md)
