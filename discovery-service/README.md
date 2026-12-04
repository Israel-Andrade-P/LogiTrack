# Discovery Service

Discovery Service runs the Eureka registry used by LogiTrack services to register and discover one another. It does not own business data or a database.

## Access

- Eureka dashboard: [http://localhost:5002/](http://localhost:5002/)
- Eureka registry endpoint: `http://discovery-service:5002/eureka/` from other Compose containers
- Local port: 5002

The server is configured not to register itself or fetch a registry. The application services use the Compose service hostname `discovery-service` when running in containers and localhost defaults for host-based runs.

## Run and test

Start it from the repository root:

```bash
docker compose up --build -d discovery-service
docker compose logs -f discovery-service
```

Run its Maven tests with `./mvnw test` from this directory.
