# Eligo Backend

The backend is the Kotlin and Spring Boot API for the Eligo Android and H5 clients. It provides versioned `/api/v1` endpoints and uses MySQL, Redis, and Flyway database migrations.

## Technology

- Kotlin 2.1.21 and Java 17
- Spring Boot 4.1.0
- Gradle Wrapper
- MySQL 8.4 and Redis 7.2
- MyBatis-Plus and Spring Security with JWT
- JUnit 5 and Mockito-Kotlin

The project documentation reports 22 controllers and a 713-test suite. See `docs/api/openapi.yaml` for the API contract.

## Requirements

- JDK 17
- Docker Desktop with Docker Compose for the full stack

## Quick startup without MySQL or Redis

The `local-dev` Spring profile uses an in-memory H2 database and is useful for checking that the service starts. Database-backed endpoints are not fully usable in this mode.

Windows PowerShell:

```powershell
.\gradlew.bat bootRun --args="--spring.profiles.active=local-dev"
```

Linux, macOS, or WSL:

```bash
./gradlew bootRun --args="--spring.profiles.active=local-dev"
```

The service listens on port 8081. Check readiness at `http://localhost:8081/actuator/health/readiness`.

## Run the full local stack

From this directory, create a local environment file and replace the example MySQL passwords and security-key placeholders before starting the stack:

```powershell
Copy-Item .env.example .env
```

Keep `.env` local; it is ignored by Git. Generate and set unique 32-byte Base64 values for the signing, encryption, and lookup keys. The Compose file requires these values and the MySQL passwords instead of using hard-coded defaults. Review the authentication setting in `.env` before exposing the service beyond a trusted local development environment.

Start the API, database, cache, and H5 web service:

```powershell
docker compose up --build -d
```

- API: `http://localhost:8080`
- API readiness: `http://localhost:8080/actuator/health/readiness`
- H5 site: `http://localhost:8088`

The Compose web service builds the sibling `../h5` directory and serves it through Nginx. The database and cache use persistent Docker volumes.

To stop the services without deleting their data:

```powershell
docker compose down
```

For Linux, macOS, or WSL, use the same Docker Compose commands in a shell.

## Build and test

Windows PowerShell:

```powershell
.\gradlew.bat test
.\gradlew.bat build
```

Linux, macOS, or WSL:

```bash
./gradlew test
./gradlew build
```

## Seed data and API documentation

`seed.sql` and `seed_data.sql` provide development/demo data for local evaluation. Review the scripts before applying them to any database.

- OpenAPI contract: `docs/api/openapi.yaml`
- API documentation: `docs/api/README.md`
- Project context and testing notes: `docs/context/`

## File and secret management

- Keep application code under `src/`, migrations and resources under `src/main/resources/`, and backend-specific documentation under `docs/`.
- Keep `.env`, generated `build/` output, Gradle caches, IDE files, and `bin/` out of version control.
- Never use the development Compose defaults as production credentials. Replace keys and passwords and enable the appropriate authentication controls before any deployment.
