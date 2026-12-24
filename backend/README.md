# RMS Java backend

This folder contains the in-progress Spring Boot port. The current NestJS API and worker remain the runtime baseline during migration.

## Modules

- `core` holds framework-free domain types and ports.
- `adapters` contains JDBC repositories and the Flyway copy of the six existing Prisma SQL migrations.
- `api` hosts the Spring MVC API at `/api`.
- `worker` is a non-web Spring Boot process with an in-progress outbox, email and CV consumer port. Provider integration and parity checks remain open.

## Requirements and verification

Use Java 21 and the Maven Wrapper pinned to 3.9.11. Docker must be available for PostgreSQL Testcontainers.

```powershell
.\backend\mvnw.cmd -B -f backend/pom.xml verify
```

The verification builds all four modules and runs JUnit tests, including integration tests against isolated PostgreSQL 17.6 containers. The latest complete run before the audit and event operations additions passed 41 tests across adapters, API and worker. See `progress/README.md` for later test results and remaining work. JaCoCo reports are generated per module and coverage thresholds have not yet been set for the partial Java port.

## Run locally

Set `SPRING_DATASOURCE_URL` to a JDBC PostgreSQL URL, plus `DATABASE_USER`, `DATABASE_PASSWORD`, and `PORT` as needed. The API uses port 3000 by default. To run it beside NestJS, set `PORT=3100`.

```powershell
mvn -B -f backend/pom.xml -pl api -am -DskipTests install
Push-Location backend
$env:PORT = '3100'
$env:SPRING_DATASOURCE_URL = 'jdbc:postgresql://127.0.0.1:5432/recruitment'
.\mvnw.cmd -f api/pom.xml spring-boot:run
Pop-Location
```

For a planned empty or isolated database only, set `RMS_FLYWAY_ENABLED=true`. Flyway is off by default to keep Spring from running copied migrations against a database still owned by Prisma.

CV storage selects S3 when `S3_ENDPOINT` and `S3_BUCKET` are set, unless `CV_STORAGE_DRIVER=local`. Set `S3_REGION`, `S3_ACCESS_KEY_ID` and `S3_SECRET_ACCESS_KEY` for the S3 adapter. Otherwise it uses `CV_LOCAL_STORAGE_DIR` and `SESSION_SECRET`. The MinIO integration test is opt-in with `RMS_MINIO_TESTS=true` and accepts an image override through `-Drms.minio.testImage=...`. A test passed with a digest-pinned community-built MinIO image after the configured upstream image could not be pulled. The exact deployment image and cross-runtime compatibility still need verification.

The current route inventory and verification status are in `Docs/spring-boot-routes.md`. The Java backend is incomplete and must not replace the existing runtime until the parity and operational gates in `Docs/spring-boot-migration.md` have passed.
