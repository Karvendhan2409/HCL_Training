# Day 32 - MySQL Books API with JPA and Flyway

A Spring Boot REST API backed by MySQL. Books and authors are persisted through
Spring Data JPA; Flyway owns the database schema. The API retains the JSON/XML
representations, CRUD operations, search filters, author lookup, and Swagger UI
from Day 31.

## MySQL setup

Create the database before starting the application:

```sql
CREATE DATABASE books_api CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

Configure connection credentials in the environment rather than source files.
The URL defaults to `jdbc:mysql://localhost:3306/books_api?serverTimezone=UTC`;
set `DB_URL` to override it.

PowerShell:

```powershell
$env:DB_USERNAME = "books_app"
$env:DB_PASSWORD = "your-local-password"
mvn spring-boot:run
```

The application validates the JPA mappings against Flyway's schema at startup.
Flyway applies `src/main/resources/db/migration/V1__create_authors_and_books.sql`
automatically. Do not use Hibernate schema generation for database changes.

## Persistence and searches

`Book` and `Author` are JPA entities stored in the `books` and `authors`
tables. Each book has a foreign key to its author; author IDs therefore remain
stable across application restarts. Books retain the author name in their
representation and in a searchable column.

`BookRepository` includes the case-insensitive derived query
`findByAuthorContainingIgnoreCase` and a JPQL `@Query` used for combined
free-text, title, author, and genre filters. For example:

```text
GET /api/v1/books?author=tolkien
GET /api/v1/books?q=shire&genre=Fantasy
```

## API and documentation

| Method | Path | Behavior |
| --- | --- | --- |
| `GET` | `/api/v1/books` | List and filter persisted books |
| `GET` | `/api/v1/books/{id}` | Get a book (`404` if missing) |
| `POST` | `/api/v1/books` | Create a book (`201 Created`) |
| `PUT` | `/api/v1/books/{id}` | Replace a book |
| `PATCH` | `/api/v1/books/{id}` | Update supplied fields |
| `DELETE` | `/api/v1/books/{id}` | Delete a book (`204 No Content`) |
| `GET` | `/api/v1/authors` | List authors that have books |
| `GET` | `/api/v1/authors/{authorId}/books` | List an author's books |

Swagger UI is available at
[`http://localhost:8080/swagger-ui/index.html`](http://localhost:8080/swagger-ui/index.html);
the live OpenAPI document is at
[`http://localhost:8080/v3/api-docs`](http://localhost:8080/v3/api-docs).
The checked-in [`openapi.json`](./openapi.json) can be refreshed while the API
is running:

```powershell
Invoke-WebRequest -Uri http://localhost:8080/v3/api-docs -OutFile openapi.json
```

Validate the exported document with:

```powershell
npx @redocly/cli lint openapi.json
```

## Tests

Tests use H2 in MySQL compatibility mode and run the same Flyway migration; a
local MySQL server is not required:

```powershell
mvn test
```

Import [Books_API.postman_collection.json](./postman/Books_API.postman_collection.json)
in Postman to exercise the API.
