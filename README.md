# PRISME

Insurance claims management ("Schadenmanagement") with a validated workflow and an AI assistant.
Customers report claims and upload documents, claim handlers process them through a rule based workflow with a complete audit history, and an assistant summarizes claims and suggests key data. **The handler always takes the decision.**

[![CI](../../actions/workflows/ci.yml/badge.svg)](../../actions/workflows/ci.yml)

## Features

- **Claim reporting** in a multi step form with validation, followed by document upload (PDF, PNG, JPEG, drag and drop).
- **Workflow** `SUBMITTED → IN_REVIEW → ASSESSMENT → APPROVED / REJECTED → PAID`, enforced by a state machine with business rules:
  only handlers move claims, the assigned handler owns a claim, approvals above a configurable amount need a senior handler, rejections need a reason, payment only after approval.
- **Audit history** of every status change (who, when, from, to, comment), append only in the database.
- **Claim list** for handlers with server side pagination, sorting and filtering (status, type, submission date, amount).
- **Dashboard** with key figures (open claims, average processing time) and claims by status and type.
- **AI assistant** (Spring AI + local Ollama model): summary, extracted fields (date, amount, damage), suggested category. Suggestions are accepted or dismissed by the handler.
- **French user interface**, the only language of the application (code, API and documentation are in English).
- **Account management** for administrators: create accounts, change roles, reset passwords, disable and enable access, without opening Keycloak.
- **Roles** `CUSTOMER`, `HANDLER`, `SENIOR_HANDLER`, `ADMIN` with Keycloak (OpenID Connect).

## Architecture

| | |
|---|---|
| Backend | Java 21, Spring Boot 4.2, **modular monolith** (Spring Modulith) with bounded contexts `claims`, `workflow`, `documents`, `assistant`, `reporting`, `identity`; hexagonal layering inside each module |
| Persistence | PostgreSQL 18, one schema per module, Flyway, Spring Data JPA, constraints for every business invariant, UUIDv7 keys |
| Integration | Domain events with a transactional outbox (Spring Modulith event publication registry) |
| Security | OAuth2 resource server, Keycloak 26, method security, audience validation |
| AI | Spring AI 2.1 with Ollama, provider replaceable by configuration, structured output |
| Frontend | Angular 22 (standalone, zoneless, signals, `rxResource`), Angular Material 3, feature based structure with enforced boundaries, runtime configuration |
| Tests | JUnit 5, Mockito, Testcontainers, Spring Modulith and ArchUnit architecture tests, Vitest, Playwright |
| Delivery | Docker Compose with health checks, multi stage non-root images, GitHub Actions |

- [Architecture overview with diagrams](docs/architecture.md)
- [Architecture Decision Records](docs/adr)
- [Frontend design system](docs/frontend-design-system.md)
- [Splitting a module into a microservice](docs/migration-to-microservices.md)
- [Splitting features into micro frontends](docs/migration-to-micro-frontends.md)

```mermaid
flowchart LR
    spa[Angular SPA] -- JWT --> api[Spring Boot modular monolith]
    spa -- OIDC --> kc[Keycloak]
    api --> pg[(PostgreSQL)]
    api --> ai[Ollama]
```

## Quick start

Requirements: Docker Desktop. Every value (ports, URLs, secrets, threshold, currency) comes from `.env`.

```bash
cp .env.example .env          # adjust the passwords
docker compose up -d --build  # first start downloads the language model, which takes a few minutes
```

Already running [Ollama](https://ollama.com) on your machine (faster with a GPU)? Set `OLLAMA_INTERNAL_URL=http://host.docker.internal:11434` in `.env`, pull the model with `ollama pull llama3.2:3b` and start everything except the `ollama` services.

| Service | URL |
|---|---|
| Application | http://localhost:4200 |
| API documentation (Swagger UI) | http://localhost:8080/swagger-ui.html |
| Keycloak admin console | http://localhost:8180 |

Demo users (password: `DEMO_USER_PASSWORD` from `.env`):

| User | Role | Try |
|---|---|---|
| `claire.fontaine`, `karim.haddad`, `sophie.lemoine`, `mamadou.traore` | Customer | Report a claim and upload a PDF invoice |
| `julien.mercier`, `thomas.garnier` | Handler | Process the claim, run the assistant |
| `nadia.belkacem` | Senior handler | Approve claims above the threshold |
| `abdoulaye.barry` | Administrator | Dashboard, create and manage accounts |

Load example claims in every status (optional, all contracts and events are fictional):

```bash
docker compose --profile demo run --rm demo-data
```

## Local development

```bash
docker compose up -d postgres keycloak ollama ollama-model   # infrastructure only

cd backend && ./mvnw spring-boot:run                         # reads ../.env
cd frontend && npm ci && npm start                           # http://localhost:4200, proxies /api to the backend
```

| Command | What it does |
|---|---|
| `./mvnw verify` | Backend build, unit, architecture and Testcontainers tests, format check |
| `./mvnw spotless:apply` | Format the backend code |
| `npm test` | Frontend unit tests (Vitest) |
| `npm run lint` | ESLint incl. feature boundary rules |
| `npm run e2e` | Playwright end-to-end tests against the running stack |

## Repository layout

```
backend/     Spring Boot application (modules under src/main/java/com/prisme)
frontend/    Angular application (core, shared, features) and Playwright tests (e2e/)
infra/       Keycloak realm and theme, database initialization, example claims
docs/        Architecture documentation and ADRs
```
