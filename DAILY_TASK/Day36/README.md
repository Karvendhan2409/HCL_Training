# Day 36 - Five-Minute Product Service Demo

The demo uses the Day 34 Product CRUD API and its interactive Swagger UI. Start
the service from `DAILY_TASK/Day34` with `mvn spring-boot:run`, then open
[`http://localhost:8080/swagger-ui/index.html`](http://localhost:8080/swagger-ui/index.html).
The generated contract is available at
[`http://localhost:8080/v3/api-docs`](http://localhost:8080/v3/api-docs).

## Five-minute talk track

| Time | Demo step |
| --- | --- |
| 0:00-0:30 | Introduce the product catalog API, explain that it uses REST endpoints, DTOs, validation, Spring Data JPA, and in-memory H2 for this exercise. |
| 0:30-1:00 | In Swagger, expand `Products`. Point out `GET /api/v1/products`, `GET /{id}`, `POST`, `PUT`, and `DELETE`; mention `201`, `204`, `400`, `404`, and `409` responses. |
| 1:00-1:45 | Run `GET /api/v1/products` to show the current collection. Use `POST` with the example below; show the normalized SKU, returned product, and `Location` header. |
| 1:45-2:30 | Run `GET /api/v1/products/{id}` using the created ID, then `PUT` to replace the name, SKU, price, and quantity. Emphasize that PUT requires the complete request. |
| 2:30-3:15 | Try an invalid `POST` (blank name, malformed SKU, zero price, negative quantity). Show the `400` ProblemDetail with field errors. |
| 3:15-4:00 | Repeat `POST` with the existing SKU using different casing; show the `409` duplicate-SKU response. Try an unknown ID to show `404`. |
| 4:00-4:35 | Delete the demo product and show `204` with no response body; fetch the same ID again to demonstrate `404`. |
| 4:35-5:00 | Summarize the controller/service/repository boundaries, validation at the request boundary, and the in-memory database limitation. |

Create request:

```json
{
  "name": "Demo keyboard",
  "sku": "DEMO-KEY-01",
  "price": 49.99,
  "quantity": 12
}
```

For a deterministic five-minute run, use the H2 database in the module's
default configuration and perform the requests in order. The database resets
when the application restarts.

## Two questions and answers

**Why does POST return `201 Created` and a `Location` header?**

The request creates a new resource. `201` communicates that outcome, and
`Location` identifies the URI that can be used to retrieve it.

**Why use `ProductRequest` and `ProductResponse` instead of returning the JPA entity?**

DTOs keep the HTTP contract separate from persistence details and let request
validation and response fields evolve without exposing entity internals.

## Retrospective

### What went well

- The existing CRUD behavior mapped cleanly into an interactive Swagger UI.
- The generated OpenAPI document and Swagger page are covered by an integration
  test, and the operation descriptions expose the expected response codes.
- A single create/read/update/error/delete sequence demonstrates both the
  happy path and validation behavior within five minutes.

### What to improve

- H2 is in-memory, so the demonstration is not durable; a production follow-up
  should use a persistent database and managed schema migrations.
- Add pagination before the collection grows beyond a small demo dataset.
- Rehearse the error examples and reset the application before the demo so the
  duplicate-SKU and not-found responses are predictable.

## Verify

From `DAILY_TASK/Day34`:

```powershell
mvn test
```
