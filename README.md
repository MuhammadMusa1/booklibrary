# booklibrary

Modernized **Spring Boot 3** Book Library service.

## Tech stack
- Java 21
- Spring Boot 3.4
- Spring Web + Validation + Actuator
- OpenAPI (springdoc)
- Maven

## Run locally
```bash
mvn spring-boot:run
```

## Build and test
```bash
mvn clean test
```

## API
Base URL: `http://localhost:8080`

### Endpoints
- `GET /api/books` — list all books
- `GET /api/books/{id}` — get one book
- `POST /api/books` — create
- `PUT /api/books/{id}` — update
- `DELETE /api/books/{id}` — delete

### OpenAPI / Swagger UI
- `http://localhost:8080/swagger-ui.html`

### Example payload
```json
{
  "title": "Clean Code",
  "author": "Robert C. Martin",
  "publicationYear": 2008
}
```
