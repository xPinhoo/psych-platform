# Psych Platform

A platform for psychology clinics: appointment scheduling, a calendar, clinical session
notes, and a patient portal (upcoming appointments, payments, online booking for new patients).

Built as a learning project covering Java/Spring Boot, Angular/TypeScript, REST APIs,
SQL + NoSQL, testing, CI/CD and production readiness.

## Stack

| Layer     | Tech                                                         |
|-----------|--------------------------------------------------------------|
| Backend   | Java 21, Spring Boot 4.1, Spring Data JPA, Flyway, Actuator  |
| Databases | PostgreSQL 17 (core data), MongoDB 8 (notes, audit log)      |
| Frontend  | Angular 22, TypeScript, signals, Vitest                      |
| Build/CI  | Maven Wrapper, npm, GitHub Actions, Docker Compose           |

## Project layout

```
backend/    Spring Boot REST API   (package-by-feature: psychologist/, common/, ...)
frontend/   Angular app            (src/app/features/<feature>/)
docs/adr/   Architecture decision records
docker-compose.yml   Local Postgres + Mongo
```

## Running locally

Prerequisites: JDK 21, Node 24 LTS, Docker Desktop.

```bash
docker compose up -d                 # start Postgres + Mongo
cd backend && ./mvnw spring-boot:run # API on http://localhost:8080
cd frontend && npm start             # UI on http://localhost:4200 (proxies /api to 8080)
```

Dev logins (seeded by Flyway, local only):

| Email | Password | Role |
|---|---|---|
| ana@clinic.test | ana-dev-password | PSYCHOLOGIST |
| admin@clinic.test | admin-dev-password | ADMIN |

Patients sign up themselves at `/register`; psychologists are added by the admin.

Useful URLs:

- http://localhost:8080/api/v1/psychologists
- http://localhost:8080/actuator/health
- `POST /api/v1/auth/login` returns a JWT, then call `GET /api/v1/auth/me` with `Authorization: Bearer <token>`

## Tests

```bash
cd backend && ./mvnw verify          # JUnit 5 + Mockito + MockMvc (H2 for now)
cd frontend && npx ng test --watch=false
```

## Roadmap

1. **Foundation**: repo, CI, first vertical slice (public team page). Done.
2. **Auth**: Spring Security + JWT, roles ADMIN / PSYCHOLOGIST / PATIENT, Angular route guards. Done.
3. **Scheduling**: availability, calendar, booking (with double-booking prevention).
4. **Clinical**: session notes in MongoDB, audit log, patient history.
5. **Patient portal**: upcoming appointments, payment history, cancelling or rescheduling.
6. **Billing**: payments (Stripe test mode) and invoices.
7. **Production readiness**: Testcontainers, observability, load testing, deployment.
8. **Modernisation**: modular monolith refactor, extract the notification service.
