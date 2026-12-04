# User Service

User Service owns user registration, roles, and credential records. It stores users in PostgreSQL and exposes a restricted credential lookup used by Auth Service during login.

## API

| Method | Path | Description | Access |
| --- | --- | --- | --- |
| `POST` | `/users/register` | Register a user | Public |
| `GET` | `/internal/users/credentials?email=...` | Return the user ID, password hash, and role for Auth Service | Internal Basic Auth |

Registration request:

```json
{
  "email": "kate@example.com",
  "password": "123456"
}
```

Passwords are BCrypt-encoded before persistence. Public registration assigns the `USER` role. The role enum also includes `DOOR_DASHER` and `ADMIN`; there is no public role-assignment endpoint.

## Storage and security

- PostgreSQL database: the name configured by `USER_DATABASE`
- Flyway migration: `src/main/resources/db/migration`
- User IDs are generated UUID strings and are the subject used in Auth Service JWTs.
- `/internal/**` uses a separate Basic-authenticated filter chain for Auth Service. Public clients should use Auth Service for login rather than calling this endpoint.
- Other API requests use bearer JWTs validated against Auth Service’s JWK endpoint and the `user-service` audience.

## Run and test

Run the service with its dependencies from the repository root:

```bash
docker compose up --build -d postgres discovery-service user-service
docker compose logs -f user-service
```

The local Compose port is 9001. Swagger UI is included at `/swagger-ui/index.html`; the OpenAPI document is at `/v3/api-docs`.

Run unit and application tests with `./mvnw test` from this directory.
