# Day 34 - Full CRUD with REST and Validation Review

## One-prompt generation request

> Create a standalone Java 21 Spring Boot 3 REST module for a Product resource
> with full CRUD. Use Spring Data JPA with H2 and constructor injection. Expose
> versioned collection/item endpoints; validate create and full-replacement
> requests; return correct REST statuses and a Location header on create. Use
> DTOs instead of exposing entities, enforce unique SKUs, return consistent
> ProblemDetail errors for invalid input, missing products, and conflicts, and
> add MockMvc tests for CRUD and error cases. Keep the implementation small and
> include run instructions.

## REST + validation checklist and review fixes

| Checklist item / issue addressed | Final behavior |
| --- | --- |
| Create must not return a generic `200`; the created resource must be discoverable. | `POST /api/v1/products` returns `201 Created`, a `Location` header, and the created DTO. |
| Collection and item reads must be distinct and missing IDs must not look successful. | `GET /api/v1/products` lists records; `GET /api/v1/products/{id}` returns `404` for an unknown ID. |
| Update must have clear replacement semantics and cannot silently accept missing fields. | `PUT` requires the complete validated `ProductRequest` and replaces every editable field. |
| Delete must use the REST no-content response and not leak a deleted entity. | `DELETE` returns `204 No Content`; a subsequent read returns `404`. |
| Required strings, lengths, and formats must be constrained at the API boundary. | Bean Validation checks name, SKU format and length; invalid fields return sorted field-level errors. |
| Numeric values must reject nulls and invalid ranges/precision. | Price must be at least `0.01` with at most two decimal places; quantity must be non-negative. |
| Duplicate identifiers must not create ambiguous records. | SKU is normalized case-insensitively, checked before save/update, and constrained unique in the database; conflict returns `409`. |
| Client errors must not become `500` or expose persistence details. | Missing resources, duplicate data, malformed JSON, invalid bodies, and invalid IDs map to stable ProblemDetail responses. |
| Persistence implementation details should not become the public API contract. | Controllers accept request DTOs and return response DTOs, never the JPA entity. |

These are the review fixes applied to the initial CRUD shape; the integration
tests exercise the observable status codes, validation errors, and CRUD flow.

## API

| Method | Path | Success | Errors |
| --- | --- | --- | --- |
| `GET` | `/api/v1/products` | `200` list | — |
| `GET` | `/api/v1/products/{id}` | `200` product | `400` invalid ID, `404` unknown ID |
| `POST` | `/api/v1/products` | `201` product + `Location` | `400` invalid body, `409` duplicate SKU |
| `PUT` | `/api/v1/products/{id}` | `200` replaced product | `400` invalid ID/body, `404` unknown ID, `409` duplicate SKU |
| `DELETE` | `/api/v1/products/{id}` | `204` no content | `400` invalid ID, `404` unknown ID |

H2 runs in memory so the module starts without a separate database. It is an
exercise configuration, not a production persistence setup.

The interactive Swagger UI is available at
[`http://localhost:8080/swagger-ui/index.html`](http://localhost:8080/swagger-ui/index.html);
the generated OpenAPI document is at
[`http://localhost:8080/v3/api-docs`](http://localhost:8080/v3/api-docs).

## Run and test

From this directory:

```powershell
mvn test
mvn spring-boot:run
```
