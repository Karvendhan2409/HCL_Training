# Day 28 - In-Memory Books API

A standalone Spring Boot REST API for creating, searching, replacing, retrieving,
and deleting books. Data is held in memory and is lost when the application stops.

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
`genre` fields.

## Endpoints

| Method | Path | Behavior |
| --- | --- | --- |
| `GET` | `/api/v1/books` | List books; optionally filter with `q`, `title`, `author`, or `genre` |
| `GET` | `/api/v1/books/{id}` | Get one book (`404` if missing) |
| `POST` | `/api/v1/books` | Create a book (`201 Created`, representation, and `Location` header) |
| `PUT` | `/api/v1/books/{id}` | Replace all book fields (`404` if missing) |
| `DELETE` | `/api/v1/books/{id}` | Delete a book (`204 No Content`; `404` if missing) |

`q` searches title, author, ISBN, and genre. Search and exact-field filters are
case-insensitive and can be combined, for example:

```text
GET /api/v1/books?q=tolkien&genre=fantasy
```

## Run and test

From this directory:

```powershell
mvn test
mvn spring-boot:run
```

Import [Books_API.postman_collection.json](./postman/Books_API.postman_collection.json)
in Postman and run its requests in order. The collection creates a book, checks
search and read, replaces it, verifies `204` on deletion, then verifies it is
no longer found.
