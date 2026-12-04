# booklibrary

Modernized **Spring Boot 3** Book Library service.

## Tech stack
- Java 21
- Spring Boot 3.4
- Spring Web + Validation + Actuator
- Spring Data JPA + PostgreSQL, schema migrations with Flyway
- Spring Security (HTTP Basic, roles)
- OpenAPI (springdoc)
- Maven

## Run locally
Start PostgreSQL, then run the app with the `local` profile:
```bash
docker compose up -d
mvn spring-boot:run -Dspring-boot.run.profiles=local
```
The `local` profile has demo accounts `reader`/`reader` and `librarian`/`librarian`
and turns on Swagger UI. Never use it outside a developer machine.

## Configuration (non-local environments)
| Variable | Meaning |
|---|---|
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | PostgreSQL connection |
| `BOOKLIBRARY_SECURITY_USERS_<n>_USERNAME` | API account name |
| `BOOKLIBRARY_SECURITY_USERS_<n>_PASSWORD` | encoded password, e.g. `{bcrypt}$2a$10$...` |
| `BOOKLIBRARY_SECURITY_USERS_<n>_ROLES` | `READER`, `LIBRARIAN` or `MONITORING` |
| `RATE_LIMIT_PER_MINUTE` | requests per client IP per minute on `/api/**` (default 120) |
| `TLS_ENABLED`, `TLS_KEY_STORE`, `TLS_KEY_STORE_PASSWORD` | HTTPS with a PKCS12 key store (TLS 1.2/1.3), when no TLS proxy is in front |

Without accounts every `/api` call is rejected with 401.

## Observability
- Logs are JSON (ECS) with `traceId`/`spanId`; the `local` profile prints plain text.
- Error responses carry `traceId` so support can find the log line. Unexpected errors return a generic 500 without internal details.
- `/actuator/health/liveness` and `/actuator/health/readiness` for Kubernetes probes (public).
- `/actuator/prometheus` for metrics (role `MONITORING`), including `booklibrary_ratelimit_rejected_total`.

## Rate limiting
`/api/**` allows `RATE_LIMIT_PER_MINUTE` requests per client IP per minute and answers 429 with `Retry-After` above that.
It runs before authentication, so password guessing is limited too. Counters are per instance:
with several instances keep the main limit on the API gateway.

## Build and test
Tests use an in-memory H2 database (profile `test`), no PostgreSQL needed.
```bash
mvn clean test
```

## Security
- `READER`: `GET` endpoints.
- `LIBRARIAN`: everything, including create, update and delete.
- `/actuator/health` and `/actuator/info` are public.

## Audit
Every create, update and delete is written to the `audit_event` table in the same transaction
(who, what, when) and logged through the `AUDIT` logger. Each book also stores
`created_by`, `created_at`, `updated_by` and `updated_at`.

## API
Base URL: `http://localhost:8080`

### Endpoints
- `GET /api/books?page=0&size=20` — paged list sorted by title (`size` max 100)
- `GET /api/books/{id}` — get one book
- `POST /api/books` — create
- `PUT /api/books/{id}` — update (409 if the book was changed or deleted concurrently)
- `DELETE /api/books/{id}` — delete

`GET /api/books` returns:
```json
{ "content": [ ... ], "page": 0, "size": 20, "totalElements": 42, "totalPages": 3 }
```

### OpenAPI / Swagger UI (`local` profile only)
- `http://localhost:8080/swagger-ui.html`

### Example payload
```json
{
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "publicationYear": 2008
}
```
Title and author are limited to 255 characters; `publicationYear` is required.
A 400 validation response lists every broken field:
```json
{ "title": "Validation Error", "status": 400,
  "detail": "author: Author is required; title: Title is required",
  "errors": [ { "field": "author", "message": "Author is required" },
              { "field": "title",  "message": "Title is required" } ] }
```
