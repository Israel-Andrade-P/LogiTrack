# Auth Service

Auth Service authenticates users and issues JWT access tokens. It does not store user records: for login, it looks up the account’s user ID, password hash, and role from User Service using an internal HTTP request protected with Basic authentication.

## API

| Method | Path | Description | Access |
| --- | --- | --- | --- |
| `POST` | `/auth/login` | Authenticate by email and password; return a bearer token | Public |
| `GET` | `/jwk/keys` | Return the public JWK used by resource services to verify tokens | Public |

Login request:

```json
{
  "email": "kate@example.com",
  "password": "123456"
}
```

The response contains `accessToken` and `tokenType` (`Bearer`). The JWT subject is the user ID. Tokens are signed with RSA/RS256, include roles and service audiences, and expire after 15 minutes.

## Dependencies and configuration

- User Service at `USER_SERVICE_URL`
- Eureka at `EUREKA_DEFAULT_ZONE`
- RSA key filenames via `PRIVATE_KEY` and `PUBLIC_KEY`
- `AUTH_TO_USER_SERVICE_USERNAME` and `AUTH_TO_USER_SERVICE_PASSWORD` for the internal credential lookup
- `AUTH_SERVER_PORT` (9000 in the Compose setup)

When running in Compose, key files are kept under `/app/keys` in the `auth-keys` named volume. In the development profile, Auth Service generates the RSA key pair if the files are absent. Keeping the volume ensures tokens remain verifiable after a container restart.

## Run and test

The recommended way to run this service with its dependencies is from the repository root:

```bash
docker compose up --build -d auth-service
docker compose logs -f auth-service
```

The local port is 9000. Swagger UI is available at `/swagger-ui/index.html`; the OpenAPI document is at `/v3/api-docs`.

Run its Maven tests from this directory with `./mvnw test`. The application uses stateless security; `/auth/**`, `/jwk/keys`, and the API documentation routes are public, while other routes require authentication.
