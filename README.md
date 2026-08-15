# HealthLink Patient Service

The clinical data core of the **HealthLink** platform — a microservices-based health information exchange (HIE) system built to simulate Malaffi-style patient data integration.

This service owns patient records (modeled on FHIR resources) and appointment data, and enforces HIPAA-style audit logging on every access to protected health information (PHI).

> Part of the HealthLink platform:
> [`healthlink-api-gateway`](https://github.com/SriMegaKesavan/healthlink-api-gateway) · [`healthlink-auth-service`](https://github.com/SriMegaKesavan/healthlink-auth-service) · **`healthlink-patient-service`**

---

## Role in the System

```
api-gateway ──► patient-service (this repo)
                    │
                    ├── PostgreSQL   → structured records (patients, appointments)
                    ├── MongoDB      → flexible/FHIR-shaped clinical documents
                    └── AOP audit    → logs every read/write to PHI (HIPAA-style)
```

This is the only service in the platform authorized to hold patient-identifiable data. It never trusts a request directly — every call must arrive through `api-gateway` carrying a JWT already validated against `auth-service`.

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.0.6 (Spring MVC) |
| Security | Spring Security + OAuth2 Resource Server (validates JWTs from `auth-service`) |
| Persistence | Spring Data JPA + PostgreSQL (structured data), Spring Data MongoDB (FHIR-style documents) |
| Audit / Cross-cutting | Spring AOP (`spring-boot-starter-aspectj`) — used to intercept and log PHI access |
| Validation | Spring Boot Validation (Bean Validation) |
| Observability | Spring Boot Actuator |
| Build | Maven |
| Boilerplate | Lombok |
| Testing | Spring Boot Test + Spring Security Test |

## Why Two Databases?

Real HIE platforms deal with both rigid, relational data (appointments, billing, identifiers) and semi-structured clinical documents (FHIR resources, which vary in shape by resource type). This service intentionally uses:
- **PostgreSQL** for transactional, relational data — patients, appointments, scheduling
- **MongoDB** for FHIR-shaped clinical documents where schema flexibility matters more than strict relational integrity

This polyglot-persistence approach mirrors decisions made by production healthcare integration platforms.

## Getting Started

### Prerequisites
- Java 21+
- Maven 3.9+ (or use the bundled `./mvnw`)
- PostgreSQL 15+
- MongoDB 6+
- `auth-service` and `api-gateway` running (requests should be routed through the gateway)

### Run locally

```bash
# clone
git clone https://github.com/SriMegaKesavan/healthlink-patient-service.git
cd healthlink-patient-service

# build
./mvnw clean install

# run
./mvnw spring-boot:run
```

### Run with Docker

```bash
docker build -t healthlink-patient-service .
docker run -p 8081:8081 healthlink-patient-service
```

## What This Service Does

- Stores and serves patient demographic and appointment data (PostgreSQL)
- Stores FHIR-shaped clinical documents (MongoDB)
- Validates incoming JWTs as an OAuth2 resource server
- Logs every access to PHI via an AOP-based audit trail — who accessed what, when
- Exposes health/metrics through Spring Boot Actuator

## Project Status

🚧 Under active development as part of a personal portfolio project demonstrating enterprise healthcare-IT patterns — FHIR-style data modeling, HIPAA-style audit logging, and polyglot persistence — built as a hands-on complement to production Java/Spring Boot experience.

## Related Services

- [`healthlink-auth-service`](https://github.com/SriMegaKesavan/healthlink-auth-service) — issues the JWTs this service trusts
- [`healthlink-api-gateway`](https://github.com/SriMegaKesavan/healthlink-api-gateway) — the only path requests should take to reach this service
