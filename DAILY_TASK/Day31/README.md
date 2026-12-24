# Day 31 - Books API: Swagger UI and OpenAPI

A standalone Spring Boot REST API for creating, searching, replacing, retrieving,
patching, and deleting books. It negotiates JSON or XML responses from the
request's `Accept` header. Data is held in memory and is lost when the application
stops.

## Interactive API documentation

Run the service and open Swagger UI at
[`http://localhost:8080/swagger-ui/index.html`](http://localhost:8080/swagger-ui/index.html).
The generated OpenAPI document is available at
[`http://localhost:8080/v3/api-docs`](http://localhost:8080/v3/api-docs).
Operations include summaries, parameter and field descriptions, request and
response examples, and documented validation/not-found problem responses.

The checked-in [`openapi.json`](./openapi.json) is the exported OpenAPI 3
document. To refresh it after changing the API documentation, start the app and
run this from this directory in another PowerShell window:

```powershell
Invoke-WebRequest -Uri http://localhost:8080/v3/api-docs -OutFile openapi.json
```

Validate the export with the Redocly CLI:

```powershell
npx @redocly/cli lint openapi.json
```

## Book representation

```json
{
  "id": 1,
  "title": "The Hobbit",
  "author": "J. R. R. Tolkien",
  "isbn": "978-0547928227",
  "genre": "Fantasy"
}
```

Create and replace requests require non-blank `title`, `author`, `isbn`, and
`genre` fields. `PATCH` accepts any subset of these fields and rejects empty or
blank updates. ISBNs must pass the ISBN-10 or ISBN-13 checksum; hyphens and
spaces are allowed. Invalid request bodies return an `application/problem+json`
response with an `errors` array of `{ "field", "message" }` entries.

## Endpoints

| Method | Path | Behavior |
| --- | --- | --- |
| `GET` | `/api/v1/books` | List books; optionally filter with `q`, `title`, `author`, or `genre` |
| `GET` | `/api/v1/books/{id}` | Get one book (`404` if missing) |
| `POST` | `/api/v1/books` | Create a book (`201 Created`, representation, and `Location` header) |
| `PUT` | `/api/v1/books/{id}` | Replace all book fields (`404` if missing) |
| `PATCH` | `/api/v1/books/{id}` | Update only supplied non-blank fields |
| `DELETE` | `/api/v1/books/{id}` | Delete a book (`204 No Content`; `404` if missing) |
| `GET` | `/api/v1/authors` | List authors with at least one book; returns generated IDs |
| `GET` | `/api/v1/authors/{authorId}/books` | List books for an author (`404` if the author has no books) |

`q` searches title, author, ISBN, and genre. Search and exact-field filters are
case-insensitive and can be combined, for example:

```text
GET /api/v1/books?q=tolkien&genre=fantasy
```

For example, retrieve a book as XML by sending `Accept: application/xml`; use
`Accept: application/json` for JSON. Author IDs are assigned in memory to
distinct author names (case-insensitive), remain stable for the application's
lifetime, and can be discovered from `GET /api/v1/authors`.

## Run and test

From this directory:

```powershell
mvn test
mvn spring-boot:run
```

Import [Books_API.postman_collection.json](./postman/Books_API.postman_collection.json)
in Postman and run its requests in order. The collection exercises create,
search, JSON and XML reads, PATCH, author lookup, replacement, delete, and
not-found behavior.
