# Day 33 - JPA Relationships, Pagination, Transactions, and Locking

This Spring Boot REST API extends the MySQL-backed Day 32 Books API. Authors
and books now have a bidirectional JPA relationship, book searches are paged
and sorted, and borrowing is an atomic transaction. Flyway applies the V2
migration; the default database name is `books_api_day33` so this exercise does
not change Day 32's local database.

## Run

Create the database first:

```sql
CREATE DATABASE books_api_day33 CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

Provide credentials through the environment:

```powershell
$env:DB_USERNAME = "books_app"
$env:DB_PASSWORD = "your-local-password"
mvn spring-boot:run
```

`DB_URL` can override the default JDBC URL. Hibernate validates the schema;
Flyway owns all schema changes. V2 drops the denormalized book-author name,
adds availability and version columns, and creates the loans table.

## API

| Method | Path | Behavior |
| --- | --- | --- |
| `GET` | `/api/v1/books` | Search, paginate, and sort books |
| `GET` | `/api/v1/books/{id}` | Get a book |
| `POST` | `/api/v1/books` | Create a book and its author relationship |
| `PUT` / `PATCH` | `/api/v1/books/{id}` | Replace or update a book |
| `DELETE` | `/api/v1/books/{id}` | Delete a book |
| `POST` | `/api/v1/books/{id}/borrow` | Borrow an available book atomically |
| `GET` | `/api/v1/authors` | List authors |
| `GET` | `/api/v1/authors/{authorId}/books` | List an author's books |

Book listing accepts combined search filters (`q`, `title`, `author`, `genre`)
and these paging/sort parameters:

```text
GET /api/v1/books?q=shire&page=0&size=10&sort=title,asc
```

`page` is zero-based; `size` must be 1-100. Supported sort fields are `id`,
`title`, `author`, `isbn`, `genre`, `available`, and `version`; direction is
`asc` or `desc`. The response contains `content`, `totalElements`,
`totalPages`, `size`, and `number`. The book search uses a JPQL fetch join for
the author, avoiding an extra author query per result.

Borrow with `POST /api/v1/books/{id}/borrow` and
`{"borrower":"Reader One"}`. The service updates book availability and saves
the loan in a single transaction; a failure while saving the loan rolls back
the availability update. A second borrow returns `409 Conflict`.

`Book.version` is managed by JPA `@Version`. The integration test
`demonstratesOptimisticLockConflictForStaleBookVersion` loads two versions,
commits one update, then verifies the stale update fails. Concurrent update
conflicts return `409 Conflict`.

Swagger UI and the live OpenAPI document are available at
[`http://localhost:8080/swagger-ui/index.html`](http://localhost:8080/swagger-ui/index.html)
and [`http://localhost:8080/v3/api-docs`](http://localhost:8080/v3/api-docs).

## Tests

Tests use H2 in MySQL compatibility mode and apply the same Flyway migrations;
no local MySQL server is required:

```powershell
mvn test
```
