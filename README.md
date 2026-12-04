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
| `BOOKLIBRARY_SECURITY_USERS_<n>_ROLES` | `READER` or `LIBRARIAN` |

Without accounts every `/api` call is rejected with 401.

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
Title and author are limited to 255 characters.
