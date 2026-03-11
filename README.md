# Fraud Rule Engine Service (Spring Boot, Java 25, Maven)

Production-grade backend that ingests categorized transaction events, evaluates fraud rules, stores results in PostgreSQL, and exposes retrieval APIs.

## Features
- **REST ingestion**: `POST /api/v1/events` accepts a transaction event (idempotent via `externalId`).
- **Rules engine**: Pluggable rules (Amount threshold, Velocity, Geo anomaly, Night-owl). Easy to add more.
- **Persistence**: PostgreSQL with Flyway migrations.
- **APIs**: Query fraud alerts and rule configuration.
- **Observability**: Actuator + Prometheus metrics; structured logs.
- **Security**: Simple API key via `X-API-Key` header (or disable by not setting `API_KEY`).
- **Tests**: Unit tests for rules; Integration tests with Testcontainers.
- **Docker**: Multi-stage Dockerfile; `docker-compose` for local dev.

## Build & Run
### Prerequisites
- Docker (recommended) or Java 25 + Maven 3.9 locally.

### Quick start with Docker Compose
```bash
# Build and run app + Postgres
docker compose up --build
# OpenAPI UI
open http://localhost:8080/swagger-ui/index.html
```

### Local build
```bash
mvn -DskipTests package
java -jar target/fraud-rule-engine-*.jar
```

### Environment
- `SPRING_DATASOURCE_URL`/`USERNAME`/`PASSWORD` (defaults in `application.yml` for local dev)
- `API_KEY` (optional). If set, clients must send header `X-API-Key: <value>`.

## API
- `POST /api/v1/events` → ingest and evaluate a transaction.
- `GET  /api/v1/fraud-alerts?accountId=...&from=...&to=...` → list alerts.
- `GET  /api/v1/rules` → show enabled rules and parameters.
- Actuator: `GET /actuator/health`, `GET /actuator/prometheus`.

### Example request
```bash
curl -X POST http://localhost:8080/api/v1/events   -H 'Content-Type: application/json'   -H 'X-API-Key: local-dev-key'   -d '{
    "externalId":"tx-1001",
    "accountId":"acc-1",
    "merchantId":"m-42",
    "merchantCategory":"GROCERY",
    "amount": 19999.99,
    "currency":"ZAR",
    "timestamp":"2026-03-08T18:00:00Z",
    "country":"ZA",
    "channel":"ECOM",
    "deviceId":"dev-123"
  }'
```

## Design Notes
- **Idempotency**: `externalId` is unique; posting the same event twice is safe.
- **Scoring**: Sum of hit scores; any rule with ≥45 or total ≥50 flags an alert.
- **Extensibility**: Add new rules by implementing `FraudRule` and registering in `RuleEngine`.
- **Storage of details**: Full rule results serialized to `fraud_alerts.flags_json` for auditability.

## Running Tests
```bash
mvn test
```

## Project structure
```
src/main/java/com/example/fraud
├── config
├── controller
├── domain
├── dto
├── repository
├── service
│   └── rules
└── FraudApplication.java
```

## Notes
- Docker base images use Temurin JDK/JRE **25**. If unavailable on your host registry, switch to `eclipse-temurin:23-jre` and set `<java.version>` accordingly.
- This repo is intentionally self-contained and minimal; in a real bank environment, add centralized config, tracing, CI/CD, SAST/DAST, etc.

---
© 2026
