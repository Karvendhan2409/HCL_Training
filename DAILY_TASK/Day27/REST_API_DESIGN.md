# School Library REST API Design (On-Paper Specification)

Base path: `/api/v1`  
Content type: `application/json` (errors formatted as structured JSON with `timestamp`, `status`, `error`, `message`, `path`).

## 1. Design Principles

- **Nouns, not verbs:** URIs identify resources (`/books`, `/members`, `/loans`), never RPC actions (`/deleteBook`, `/getAllBooks`).
- **Plural, lowercase, kebab-case paths:** Consistent collection naming (`/api/v1/books`, `/api/v1/members`, `/api/v1/loans`).
- **HTTP semantics respected:**
  - `GET`: safe and idempotent read (never mutates state).
  - `POST`: non-idempotent creation of a new resource in a collection (`201 Created` + `Location` header).
  - `PUT`: idempotent full replacement of an existing resource (`200 OK` or `404 Not Found`).
  - `PATCH`: partial update / state transition (`200 OK` or `409 Conflict`).
  - `DELETE`: idempotent removal (`204 No Content`, `404 Not Found` if missing, `409 Conflict` if referenced by active loans).
- **Filtering, pagination, and sorting via query parameters:** `?category=Science&available=true&page=0&size=20&sort=title,asc`.

---

## 2. Core Resources & Endpoints

### 2.1 Books (`/api/v1/books`)

| Method | URI | Purpose | Request Body / Params | Success Status | Error Statuses |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/api/v1/books` | List / search books | Query: `category`, `available`, `q`, `page`, `size`, `sort` | `200 OK` (paged list) | `400 Bad Request` |
| `GET` | `/api/v1/books/{bookId}` | Fetch a single book | Path: `bookId` | `200 OK` | `404 Not Found` |
| `POST` | `/api/v1/books` | Add a new book title | JSON: `isbn`, `title`, `author`, `category`, `totalCopies` | `201 Created` + `Location` | `400 Bad Request`, `409 Conflict` (duplicate ISBN) |
| `PUT` | `/api/v1/books/{bookId}` | Replace book record | JSON: full book fields (`isbn`, `title`, `author`, `category`, `totalCopies`) | `200 OK` | `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/books/{bookId}` | Partially update book fields | JSON: optional `title`, `author`, `category`, `totalCopies` | `200 OK` | `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `DELETE` | `/api/v1/books/{bookId}` | Remove a book | Path: `bookId` | `204 No Content` | `404 Not Found`, `409 Conflict` (active loans exist) |

### 2.2 Members (`/api/v1/members`)

| Method | URI | Purpose | Request Body / Params | Success Status | Error Statuses |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/api/v1/members` | List school library members | Query: `grade`, `role`, `page`, `size` | `200 OK` | `400 Bad Request` |
| `GET` | `/api/v1/members/{memberId}` | Fetch a single member | Path: `memberId` | `200 OK` | `404 Not Found` |
| `POST` | `/api/v1/members` | Register a student/staff member | JSON: `memberCode`, `fullName`, `email`, `role` | `201 Created` + `Location` | `400 Bad Request`, `409 Conflict` (duplicate email/code) |
| `GET` | `/api/v1/members/{memberId}/loans` | List loans for a member | Query: `status` (`ACTIVE`, `RETURNED`, `OVERDUE`) | `200 OK` | `404 Not Found` (unknown member) |

### 2.3 Loans (`/api/v1/loans`)

| Method | URI | Purpose | Request Body / Params | Success Status | Error Statuses |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/api/v1/loans` | List all loans | Query: `status`, `memberId`, `bookId`, `page`, `size` | `200 OK` | `400 Bad Request` |
| `GET` | `/api/v1/loans/{loanId}` | Fetch loan details | Path: `loanId` | `200 OK` | `404 Not Found` |
| `POST` | `/api/v1/loans` | Borrow a book (create loan) | JSON: `memberId`, `bookId`, optional `dueDays` | `201 Created` + `Location` | `400 Bad Request`, `404 Not Found`, `409 Conflict` (no available copies) |
| `PATCH` | `/api/v1/loans/{loanId}` | Return or renew a loan | JSON: `{"status": "RETURNED"}` or `{"dueDate": "..."}` | `200 OK` | `400 Bad Request`, `404 Not Found`, `409 Conflict` (already returned) |

### 2.4 Reservations (`/api/v1/reservations`)

| Method | URI | Purpose | Request Body / Params | Success Status | Error Statuses |
| --- | --- | --- | --- | --- | --- |
| `POST` | `/api/v1/reservations` | Place hold on unavailable book | JSON: `memberId`, `bookId` | `201 Created` + `Location` | `400 Bad Request`, `404 Not Found`, `409 Conflict` (already held / copies available) |
| `DELETE` | `/api/v1/reservations/{reservationId}` | Cancel a hold | Path: `reservationId` | `204 No Content` | `404 Not Found` |

---

## 3. Status Code Conventions

| Code | Meaning in School Library API |
| --- | --- |
| `200 OK` | Successful `GET`, `PUT`, or `PATCH` with a response body |
| `201 Created` | Resource created via `POST`; includes `Location` header pointing to the new resource URI |
| `204 No Content` | Successful `DELETE` with empty body |
| `400 Bad Request` | Syntactic/validation failure (blank title, negative copies, invalid query param) |
| `404 Not Found` | Target `bookId`, `memberId`, or `loanId` does not exist |
| `405 Method Not Allowed` | Unsupported HTTP verb on an existing route (e.g., `DELETE /api/v1/books`) |
| `409 Conflict` | Domain state conflict (duplicate ISBN, zero copies available to borrow, deleting a book with active loans, returning an already-returned loan) |
