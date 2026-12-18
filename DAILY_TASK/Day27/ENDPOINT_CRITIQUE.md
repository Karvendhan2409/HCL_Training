# Day 27 - Critique and Fixes for 10 Badly Designed Endpoints

Each endpoint below violates one or more RESTful design principles (HTTP
method semantics, resource naming, status codes, payload placement, or state
conflict handling). Every corrected endpoint is implemented and verified in the
Day 27 Spring Boot test suite.

| # | Badly Designed Endpoint | Why It Is Wrong | Fixed Endpoint & Contract |
| --- | --- | --- | --- |
| 1 | `GET /deleteBook?id=5` | Uses `GET` (a safe, cacheable, pre-fetchable read method) to perform a destructive delete, embeds a verb (`deleteBook`) in the URI, and puts the resource ID in a query parameter. | `DELETE /api/v1/books/5` → `204 No Content` (`404 Not Found` if missing, `409 Conflict` if active loans exist). |
| 2 | `POST /getAllBooks` | Uses `POST` (non-idempotent write verb) for a read operation, prevents HTTP caching and bookmarking, puts a verb in the URL, and returns an unbounded list without pagination. | `GET /api/v1/books?page=0&size=20&sort=title,asc` → `200 OK` with a paginated response envelope. |
| 3 | `POST /createNewStudentMember` (returns `200 OK`) | Redundant RPC verb (`createNew...`) when `POST` already means create; returns `200 OK` instead of `201 Created` and omits the `Location` header. | `POST /api/v1/members` → `201 Created` with `Location: /api/v1/members/{memberId}`. |
| 4 | `GET /updateBookTitle?bookId=12&title=Clean+Code` | Mutates data over `GET` (violating HTTP safety and browser/proxy caching), mixes verb + query params for a partial field update, and exposes data in URL logs. | `PATCH /api/v1/books/12` with JSON body `{"title": "Clean Code"}` → `200 OK`. |
| 5 | `POST /Book_Details/update/12` | Uses `POST` instead of `PUT` for full replacement, uses inconsistent `Pascal_Snake` casing + action verb `update`, and blurs create vs. replace semantics. | `PUT /api/v1/books/12` with full book JSON body → `200 OK` (`404 Not Found` if ID `12` does not exist). |
| 6 | `POST /borrowBook?studentId=3&bookId=5` (returns `200 OK` with `{"error": "Out of stock"}`) | RPC-style verb URL, passes resource references in query strings instead of a JSON body, and hides a conflict inside `200 OK` instead of using a proper `4xx` status. | `POST /api/v1/loans` with `{"memberId": 3, "bookId": 5}` → `201 Created` + `Location: /api/v1/loans/{loanId}`, or `409 Conflict` when zero copies are available. |
| 7 | `GET /returnBook/42` | Mutates loan state via `GET` (a browser prefetch or crawler could accidentally return a student's book) and uses a verb in the path. | `PATCH /api/v1/loans/42` with `{"status": "RETURNED"}` → `200 OK` (or `409 Conflict` if already returned). |
| 8 | `GET /student_loans_by_id/3` | Snake-case RPC naming (`_by_id`) fails to express the parent-child relationship between a member and their loans, and offers no status filter. | `GET /api/v1/members/3/loans?status=ACTIVE` → `200 OK` (`404 Not Found` if member `3` does not exist). |
| 9 | `DELETE /books` (with `{"ids": [1, 2]}` or missing ID) | `DELETE` on a collection root risks wiping all books if misrouted and relies on a `DELETE` request body (poorly supported by caches/proxies). | `DELETE /api/v1/books/{bookId}` → `204 No Content` (`405 Method Not Allowed` on `DELETE /api/v1/books`). |
| 10 | `GET /api/v1/books/searchByCategoryAndAvailability?cat=Science&avail=true` (returns `200 OK` + `""` on bad input) | Embeds search predicates as a camelCase RPC method name in the path, uses cryptic abbreviations (`cat`, `avail`), and masks bad query params with `200 OK`. | `GET /api/v1/books?category=Science&available=true` → `200 OK` (`400 Bad Request` for invalid query types/values). |
