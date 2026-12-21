# Assignment 6 - Student Records REST API

A standalone Spring Boot 3 REST service that creates and manages student records. It uses Java 21, Spring Web, Spring Data JPA, Bean Validation, an in-memory H2 database, and springdoc-openapi.

## Run the application

From this directory:

```powershell
mvn spring-boot:run
```

The API is available at `http://localhost:8080/api/students`. The default H2 database is in memory and starts empty each time the application starts.

## API reference

Interactive OpenAPI documentation: `http://localhost:8080/swagger-ui.html`

OpenAPI JSON: `http://localhost:8080/v3/api-docs`

| Method | Path | Purpose | Success |
|---|---|---|---|
| GET | `/api/students` | List all students, ordered by ID | `200 OK` |
| GET | `/api/students/{id}` | Get one student | `200 OK` |
| POST | `/api/students` | Create a student; returns a `Location` header | `201 Created` |
| PUT | `/api/students/{id}` | Replace all student fields | `200 OK` |
| PATCH | `/api/students/{id}` | Update only supplied fields | `200 OK` |
| DELETE | `/api/students/{id}` | Delete a student | `204 No Content` |

### Request and response

POST and PUT require all fields; PATCH accepts any non-empty subset. A `null` or omitted PATCH field is left unchanged.

```json
{
  "firstName": "Ada",
  "lastName": "Lovelace",
  "email": "ada@example.com",
  "course": "Computer Science",
  "age": 20
}
```

The successful response adds the generated ID:

```json
{
  "id": 1,
  "firstName": "Ada",
  "lastName": "Lovelace",
  "email": "ada@example.com",
  "course": "Computer Science",
  "age": 20
}
```

First name, last name, email, and course are required and length-limited; email must be valid and unique (case-insensitive); age must be between 1 and 120. Validation errors return `400` with a `fieldErrors` map. Missing IDs return `404`; duplicate email returns `409`. Errors share this shape:

```json
{
  "timestamp": "2026-12-21T03:54:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/students",
  "fieldErrors": {
    "email": "must be a well-formed email address"
  }
}
```

## Endpoint test evidence

Run the integration tests from this directory:

```powershell
mvn test
```

`StudentControllerIntegrationTest` exercises create/list/get/replace/partial-update/delete, not-found responses, invalid input details, duplicate email and empty PATCH handling, and the published OpenAPI document using MockMvc against the Spring application and H2.

Verification: `mvn test` completed with 4 tests passing and no failures.

## Architecture

- **Controller** (`controller`): maps HTTP requests to service operations, validates request DTOs with `@Valid`, and sets HTTP response codes and headers.
- **Service** (`service`): owns CRUD operations, input normalization, and case-insensitive email uniqueness rules.
- **Repository** (`repository`): Spring Data JPA persistence interface.
- **Entity** (`entity`): JPA `Student` model and database constraints.
- **DTOs** (`dto`): validated create/replace input, partial-update input, and API response shape; entities are not exposed over HTTP.
- **Exception handling** (`exception`): `@RestControllerAdvice` produces consistent validation, not-found, conflict, and unexpected-error responses.
- **OpenAPI** (`config`): springdoc publishes the endpoint schema and Swagger UI.
