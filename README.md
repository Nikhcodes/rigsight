# RigSight

Backend monitoring platform for oil & gas field operations. Simulates the kind of system used to track pumps, pipelines, and storage tanks in real time — generating sensor telemetry, evaluating safety thresholds, and raising alerts automatically.

Built to demonstrate production-style backend engineering with Java and Spring Boot.

---

## What it does

- Registers and manages industrial equipment (pumps, pipelines, tanks)
- Runs a background scheduler that generates realistic sensor data every few seconds
- Evaluates every reading against configurable thresholds per equipment type
- Creates alerts automatically when values exceed limits, with severity banding (LOW / MEDIUM / HIGH)
- Updates equipment status in real time (ACTIVE → WARNING → CRITICAL)
- Exposes a REST API secured with JWT and role-based access control

---

## Tech stack

- Java 21 / Spring Boot 3.3
- Spring Security 6 (JWT, RBAC)
- Spring Data JPA + Hibernate
- PostgreSQL
- Flyway (schema migrations)
- Docker / Docker Compose
- Springdoc OpenAPI (Swagger UI)

---

## Running locally

**Prerequisites:** Docker, JDK 21

```bash
git clone https://github.com/Nikhcodes/rigsight.git
cd rigsight

# Copy and fill in env vars
cp .env.example .env

# Start PostgreSQL
docker compose up postgres -d

# Run the app (from IntelliJ or terminal)
./mvnw spring-boot:run -Dspring-boot.run.profiles=local
```

The API starts on `http://localhost:8080`.  
Swagger UI: `http://localhost:8080/swagger-ui.html`

A default admin user is created on first startup using the credentials in your `.env`.

---

## API overview

| Method | Endpoint | Role required |
|--------|----------|--------------|
| POST | `/api/auth/login` | public |
| POST | `/api/auth/register` | ADMIN |
| GET | `/api/equipment` | OPERATOR+ |
| POST | `/api/equipment` | ADMIN |
| GET | `/api/readings/{equipmentId}/latest` | OPERATOR+ |
| GET | `/api/alerts` | OPERATOR+ |
| PATCH | `/api/alerts/{id}/resolve` | ENGINEER+ |
| GET | `/api/system/summary` | ADMIN |

Full interactive docs at `/swagger-ui.html` once the app is running.

---

## Alert engine

Each sensor reading is evaluated immediately after it's persisted. If a value exceeds the configured threshold for that equipment type:

- A deduplicated alert is created (no flooding — one open alert per metric per equipment)
- Equipment status is escalated accordingly
- When all alerts for an equipment are resolved, status resets to ACTIVE

Severity is calculated as a percentage over threshold:

| Severity | Condition |
|----------|-----------|
| LOW | 0–10% over threshold |
| MEDIUM | 10–25% over threshold |
| HIGH | >25% over threshold |

---

## Project structure

```
src/main/java/com/rigsight/
├── config/          # Security, OpenAPI, bootstrap
├── controller/      # REST endpoints
├── domain/
│   ├── dto/         # Request/response records
│   ├── entity/      # JPA entities
│   └── enums/
├── exception/       # Global error handling
├── repository/      # Spring Data interfaces
├── security/        # JWT filter, service
└── service/         # Business logic, scheduler, alert engine
```

---

## Possible next steps

- WebSocket feed for live telemetry updates
- Kafka integration for event-driven alert processing
- Metrics endpoint (Prometheus / Grafana)
- Role management via API
- Historical threshold breach reporting
