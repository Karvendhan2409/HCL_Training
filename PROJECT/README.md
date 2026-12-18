# NGO Donation and Volunteer Management System

## Project Overview

The NGO Donation and Volunteer Management System is a complete web application for organizing an NGO's donations, volunteers, campaigns, and community events in one place. It includes a responsive browser interface, JWT-secured REST API, persistent database, role-based workflows, and automated tests.

The current release records donations without processing online payments. Email notifications and external payment providers are intentionally outside this release.

## Run the finished application

Requirements: Java 21, Maven 3.9+, and MySQL 8 or later.

```powershell
$env:DB_USERNAME = "ngo_user"
$env:DB_PASSWORD = "replace-with-the-password-you-created"
cd PROJECT\backend
mvn spring-boot:run
```

Open <http://localhost:8080>. MySQL must be running, and `DB_USERNAME` and `DB_PASSWORD`
must be set. Flyway creates the schema and inserts demo records into the `ngo_management`
database on the first startup. Existing MongoDB data is not migrated.
The backend packages the separate `frontend` files when it runs, so the UI and API remain
available from the same origin.

The application includes:

- Role-aware dashboards and account profiles
- User management and role changes for administrators
- Search and status filters for campaigns, donations, volunteers, events, and users
- Persistent notifications with unread counts and read controls
- CSV exports for donations, volunteers, campaigns, and events
- Donation, volunteer, and event management workflows

| Role | Email | Password |
| --- | --- | --- |
| Administrator | `admin@ngo.local` | `Password1` |
| NGO Coordinator | `coordinator@ngo.local` | `Password1` |
| Donor | `donor@ngo.local` | `Password1` |
| Volunteer | `volunteer@ngo.local` | `Password1` |

The browser UI supports account registration for donors and volunteers. Administrator and
coordinator accounts are provisioned by the database seed.

To reset the development database, stop the application, drop and recreate
`ngo_management` in MySQL, then start the application again. Flyway will apply the schema
and demo-data migrations. This deletes the database contents; never use this procedure in
production.

## Goals

- Keep donation, volunteer, event, and campaign records organized.
- Let volunteers register for activities and let coordinators manage participation.
- Give users access only to the information and actions allowed by their role.
- Provide a foundation that can be expanded as the NGO's needs grow.

## User Roles

| Role | Main responsibilities |
| --- | --- |
| Admin | Manage users and system-wide records; access administrative reports. |
| Donor | Maintain a profile, record donations, and view their donation history and receipts. |
| Volunteer | Maintain skills and availability, apply to volunteer, and view event participation. |
| NGO Coordinator | Create events and campaigns, manage volunteer registrations, and track attendance. |

Role permissions will be enforced by the backend. Volunteer applications and donations that need review will have explicit statuses rather than being treated as approved automatically.

## Functional Requirements

Functional requirements describe what the system must do. These are proposed requirements; features will be implemented in phases.

### FR1. User Accounts and Access

- The system shall allow donors and volunteers to register and sign in using an email address and password.
- The system shall allow users to view and update their profiles.
- The system shall provide role-based permissions for admins, donors, volunteers, and NGO coordinators.
- The system shall allow authorized staff to approve or reject volunteer applications.

### FR2. Donation Management

- The system shall allow an authorized user to record a donation's donor, amount, date, purpose, and optional campaign.
- The system shall validate donation data and retain donation history.
- The system shall allow a donor to view their own donation history and receipt records.
- The system shall allow authorized admins to view donation records and totals.

The initial version records donations and does not need to process online payments. If online payments are added later, the system shall use a payment provider and store only its transaction reference and payment status. It shall never store card numbers or CVVs.

### FR3. Volunteer Management

- The system shall store a volunteer's skills, interests, and availability.
- The system shall allow authorized staff to approve or reject volunteer applications.
- The system shall show a volunteer their event participation history.

### FR4. Campaign and Event Management

- The system shall allow authorized coordinators to create and update campaigns with target amounts, dates, and statuses.
- The system shall allow authorized coordinators to create events with a title, description, location, date, capacity, and status.
- The system shall allow volunteers to register for events when registration rules and capacity permit.
- The system shall allow coordinators to review registrations and record attendance.
- The system shall show upcoming and completed events.

### FR5. Notifications

- The system shall be able to send registration confirmations, donation receipts, event reminders, and volunteer application decisions.
- Email notifications are planned for a later phase unless they are selected as an initial-release requirement.

### FR6. Dashboard and Reports

- The system shall display donation totals, registered volunteer counts, and upcoming and completed events to authorized users.
- The system shall support monthly donation and volunteer activity reports.
- Advanced dashboard and reporting features are planned for a later phase unless selected for the initial release.

## Non-Functional Requirements

Non-functional requirements describe how securely, reliably, and effectively the system must operate. Targets that depend on deployment size or hosting environment must be agreed before release testing.

### NFR1. Security and Privacy

- The system shall store password hashes, never plain-text passwords.
- The backend shall authenticate users and authorize every private operation according to role.
- Users shall only be able to view personal information and donation histories they are permitted to access.

### NFR2. Data Integrity

- The system shall validate required fields and reject invalid or non-positive donation amounts.
- The system shall enforce event capacity and prevent duplicate registrations where applicable.
- Related records shall use database constraints, such as foreign keys, where appropriate.

### NFR3. Reliability

- The system shall handle failed operations without reporting them as successful.
- A failed request shall not leave partially saved donation or registration data.
- Persisted donation records shall be protected by regular database backups.

### NFR4. Performance

- Under normal expected usage, pages and API requests shall respond within an agreed response-time target.
- The team shall define and test the response-time target against the intended deployment environment before release.

### NFR5. Usability

- The interface shall provide clear, consistent workflows for donors, volunteers, admins, and coordinators.
- Forms shall identify required fields and explain validation errors in understandable language.

### NFR6. Maintainability

- The backend shall separate HTTP handling, business logic, persistence, and API data-transfer types into controller, service, repository, and DTO layers.
- The project shall include automated tests for important business rules and API behavior.

### NFR7. Scalability

- The application shall use a modular design and database-backed persistence so it can support growth in donors, volunteers, campaigns, and events.
- Capacity expectations shall be defined and tested before production deployment.

### NFR8. Availability and Recovery

- The deployment plan shall define availability expectations, backup frequency, and recovery procedures.
- Database backups shall be tested to confirm that records can be restored.

## Proposed Technology Stack

- **Backend:** Java 21 and Spring Boot
- **API:** Spring Web REST endpoints using JSON
- **Database:** MySQL
- **Persistence:** Spring Data JPA with Hibernate
- **Security:** Spring Security and password hashing
- **Validation:** Spring Boot Validation
- **Build:** Maven
- **Frontend:** React, HTML, and CSS
- **Testing:** JUnit 5 and Mockito for Java tests; Postman for API exploration
- **Version control:** Git and GitHub

## How a Donation Request Flows

1. The React frontend sends a donation request to the Spring Boot API.
2. A controller validates the request shape and passes it to the service layer.
3. The service applies business rules, such as validating the amount and donor permissions.
4. A repository saves the donation through JPA/Hibernate to MySQL.
5. The API returns a response to the frontend.

Controllers handle HTTP requests, services own business rules, repositories handle database access, and models/entities represent persisted records. DTOs define the data exchanged through the API.

## Project Structure

```text
PROJECT/
├── backend/
│   ├── src/main/java/com/ngo/
│   ├── src/main/resources/
│   ├── src/test/java/com/ngo/
│   └── pom.xml
├── frontend/
│   ├── css/styles.css
│   ├── js/app.js
│   └── index.html
└── README.md
```

## Initial Data Model

| Table | Example fields |
| --- | --- |
| `users` | `id`, `name`, `email`, `password_hash`, `role` |
| `donations` | `id`, `donor_id`, `campaign_id`, `amount`, `status`, `donated_at` |
| `volunteers` | `id`, `user_id`, `skills`, `availability`, `approval_status` |
| `events` | `id`, `title`, `description`, `location`, `event_date`, `capacity`, `status` |
| `event_registrations` | `id`, `event_id`, `volunteer_id`, `registration_status`, `attendance` |
| `campaigns` | `id`, `title`, `target_amount`, `start_date`, `end_date`, `status` |

Foreign keys will connect related records, such as a donation to its donor and campaign. A separate payments table is only needed if online payment integration is introduced; it should contain transaction references and statuses, not card details.

## Draft REST API

These routes are examples for planning and may change as implementation decisions are made. Private routes must require authentication and the appropriate role.

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `POST` | `/api/auth/register` | Register a donor or volunteer. |
| `POST` | `/api/auth/login` | Authenticate a user. |
| `POST` | `/api/donations` | Create a donation record. |
| `GET` | `/api/donations/my` | View the authenticated donor's donation history. |
| `GET` | `/api/donations` | Let an authorized admin view donation records. |
| `POST` | `/api/volunteers` | Create a volunteer profile. |
| `PATCH` | `/api/volunteers/{id}/approve` | Approve or reject a volunteer application. |
| `POST` | `/api/events` | Create an event. |
| `POST` | `/api/events/{id}/register` | Register the authenticated volunteer for an event. |
| `GET` | `/api/admin/dashboard` | Retrieve authorized dashboard statistics. |

## Suggested Implementation Phases

1. **Setup:** Create the Spring Boot Maven application, configure MySQL, and verify it starts.
2. **Donation records:** Implement donation entities, validation, service and repository layers, and basic create/read APIs.
3. **Core management:** Add user profiles, volunteers, campaigns, events, and event registrations.
4. **Business rules:** Add volunteer approval, event capacity checks, donation validation, and reporting queries.
5. **Security:** Add authentication, password hashing, and role-based authorization before exposing private data.
6. **Additional features:** Add email notifications, receipt delivery, dashboard reports, and optional payment-provider integration.
7. **Testing and deployment:** Add unit and API tests, test endpoints, configure backups, and deploy the application.

## Scope and Safety Notes

- Start with donation record management; do not make online payments a prerequisite for the initial version.
- Store password hashes rather than plain-text passwords.
- Enforce access rules in the backend, not only in the user interface.
- Do not store card numbers or CVVs. Use a payment provider if online payment is added.
- Define actual response-time, backup, recovery, and availability targets before release.

## Phase 1: Maven and Spring Boot Setup

The backend now uses a standard Maven layout under `src/main/java/com/ngo` and Java 21.
The initial dependencies provide Spring Web, Spring Data JPA, Bean Validation, Spring
Security, and the MySQL JDBC driver.

### MySQL configuration

Create the database and a dedicated application user:

```sql
CREATE DATABASE ngo_management CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'ngo_user'@'localhost' IDENTIFIED BY 'replace-with-a-secure-password';
GRANT ALL PRIVILEGES ON ngo_management.* TO 'ngo_user'@'localhost';
FLUSH PRIVILEGES;
```

Set credentials in PowerShell, then run the backend from its directory:

```powershell
$env:DB_USERNAME = "ngo_user"
$env:DB_PASSWORD = "replace-with-the-password-you-created"
cd PROJECT\backend
mvn spring-boot:run
```

The default connection URL is
`jdbc:mysql://localhost:3306/ngo_management?serverTimezone=UTC`; override it with `DB_URL`
if your MySQL server uses a different host, port, or database. Flyway applies the SQL files
under `backend/src/main/resources/db/migration`. The application validates the JPA mappings
against that schema and does not modify it automatically.

Automated tests use an isolated in-memory H2 database in MySQL compatibility mode:

```powershell
cd PROJECT\backend
mvn test
```

The old MongoDB database is left untouched, but the application no longer reads from it.
For production, use environment-managed database credentials and set a strong `JWT_SECRET`.

## Phase 2: Database Design and JPA Model

The database schema is created only by Flyway migration
`V1__create_ngo_schema.sql`. Hibernate uses `ddl-auto: validate`, so it verifies the entity
mapping without modifying the production schema.

### Normalization

- **1NF:** every table has a primary key and scalar columns. Skills are stored separately,
  and `volunteer_skills` represents multiple skills without comma-separated values.
- **2NF:** every non-key attribute depends on the complete primary key. The composite key in
  `volunteer_skills` identifies a volunteer-skill pair, while all other tables use a single
  surrogate key.
- **3NF:** repeated values are moved to reference tables. Roles and statuses are enums at the
  application boundary and constrained values in SQL; names and ownership are referenced by
  foreign keys instead of duplicated text.

The `users` table stores account data, `volunteer_profiles` stores one profile per user,
`skills` stores unique skill names, and `volunteer_skills` resolves the many-to-many
relationship. Campaigns and events own their related donations and registrations.

### Entity relationship diagram

```mermaid
erDiagram
    USERS ||--o| VOLUNTEER_PROFILES : has
    USERS ||--o{ DONATIONS : makes
    USERS ||--o{ CAMPAIGNS : creates
    USERS ||--o{ EVENTS : coordinates
    USERS ||--o{ VOLUNTEER_PROFILES : approves
    USERS ||--o{ EVENT_REGISTRATIONS : reviews
    CAMPAIGNS ||--o{ DONATIONS : associates
    VOLUNTEER_PROFILES ||--o{ EVENT_REGISTRATIONS : submits
    EVENTS ||--o{ EVENT_REGISTRATIONS : receives
    VOLUNTEER_PROFILES }o--o{ SKILLS : has
    VOLUNTEER_PROFILES ||--o{ VOLUNTEER_SKILLS : links
    SKILLS ||--o{ VOLUNTEER_SKILLS : links

    USERS {
        bigint id PK
        varchar email UK
        varchar password_hash
        varchar role
    }
    VOLUNTEER_PROFILES {
        bigint id PK
        bigint user_id FK
        varchar approval_status
        bigint approved_by FK
    }
    SKILLS {
        bigint id PK
        varchar name UK
    }
    VOLUNTEER_SKILLS {
        bigint volunteer_profile_id PK_FK
        bigint skill_id PK_FK
    }
    CAMPAIGNS {
        bigint id PK
        decimal target_amount
        date start_date
        date end_date
        bigint created_by FK
    }
    DONATIONS {
        bigint id PK
        bigint donor_id FK
        bigint campaign_id FK
        decimal amount
        timestamp donated_at
    }
    EVENTS {
        bigint id PK
        timestamp event_date
        int capacity
        bigint coordinator_id FK
    }
    EVENT_REGISTRATIONS {
        bigint id PK
        bigint event_id FK
        bigint volunteer_profile_id FK
        varchar registration_status
        varchar attendance
    }
```

### Constraints and indexes

- `users.email` is unique because login identifiers must not be ambiguous.
- Donation amounts, campaign targets, and event capacity use `CHECK` constraints to reject
  non-positive values even when a caller bypasses application validation.
- Campaign end dates cannot precede start dates.
- The `(event_id, volunteer_profile_id)` unique key prevents duplicate event registrations.
- Foreign keys preserve referential integrity. Volunteer-skill links cascade on deletion,
  while core records use restrictive deletion.
- Indexes support donor history, date ordering, event-date queries, registration lookups,
  and campaign status/date filtering. A composite donor/date index supports the common
  personal-history query pattern without indexing every column.

### JPA concepts used

- `BaseEntity` is a `@MappedSuperclass` that provides identity and audit fields through
  inheritance without creating a database table.
- Private fields and public getters/setters provide encapsulation.
- Constructors provide valid object creation; the protected no-argument constructors are
  required by JPA.
- Enums provide fixed role and status values and are persisted as strings.
- `@OneToOne`, `@OneToMany`, `@ManyToOne`, and `@ManyToMany` define the relationships.
- LAZY loading prevents unnecessary data retrieval, and no entity is exposed by a controller.
- Repositories extend `JpaRepository`, providing interface-based persistence abstraction.

## Phase 3: Authentication and Authorization

The authentication API uses stateless JWTs and BCrypt password hashing. Self-registration is
limited to `DONOR` and `VOLUNTEER`; `ADMIN` and `NGO_COORDINATOR` accounts must be provisioned
by an authorized administrative workflow in a later phase.

Set a secret containing at least 32 bytes before starting the application:

```text
JWT_SECRET=replace-with-a-long-random-secret
JWT_EXPIRATION_MINUTES=60
```

The default JWT secret is for local development only. Set `JWT_SECRET` to a random value of
at least 32 bytes before exposing the application outside a local environment.

### Authentication endpoints

| Method | Endpoint | Access | Purpose |
| --- | --- | --- | --- |
| `POST` | `/api/auth/register` | Public | Register a donor or volunteer and receive a JWT. |
| `POST` | `/api/auth/login` | Public | Authenticate and receive a JWT. |

Authenticated requests use:

```text
Authorization: Bearer <access-token>
```

The JWT contains the email subject and role claim, is signed with HMAC-SHA, and expires after
the configured duration. `JwtAuthenticationFilter` loads the current user through
`CustomUserDetailsService` and sets a stateless Spring Security context. Private endpoints
return structured `401` or `403` responses without exposing internal details.

### Security concepts used

- `BCryptPasswordEncoder` hashes passwords; plain-text passwords are never persisted.
- `DaoAuthenticationProvider` validates credentials through `UserDetailsService`.
- `SecurityFilterChain` disables CSRF for the stateless API and requires authentication by
  default.
- `@EnableMethodSecurity` enables role checks on future controller/service methods.
- `RestAuthenticationEntryPoint` and `RestAccessDeniedHandler` keep authentication errors
  consistent with the centralized API error format.
- Constructor injection and `final` fields keep authentication components testable.

## Phase 4: Donation Management

Donation records are created by authenticated donors and never accept a client-provided
donor identifier. The authenticated email determines ownership. Administrators can list and
manage donations, while donors can access only their own records.

| Method | Endpoint | Access | Purpose |
| --- | --- | --- | --- |
| `POST` | `/api/donations` | DONOR | Create a pending donation. |
| `GET` | `/api/donations` | ADMIN | List all donations with optional status filter and pagination. |
| `GET` | `/api/donations/my` | DONOR | List the authenticated donor's history. |
| `GET` | `/api/donations/{id}` | ADMIN or owner DONOR | Retrieve a donation. |
| `PUT` | `/api/donations/{id}` | ADMIN or owner DONOR | Update amount/campaign while pending. |
| `PATCH` | `/api/donations/{id}/status` | ADMIN | Apply an allowed status transition. |
| `DELETE` | `/api/donations/{id}` | ADMIN or owner DONOR | Cancel a donation without deleting history. |

Pagination example:

```text
GET /api/donations?page=0&size=10&sort=donatedAt,desc
GET /api/donations?status=PENDING&page=0&size=10
```

### Donation rules

- Amounts must be positive and use a maximum of two decimal places.
- Campaign associations are optional but must reference an active campaign.
- Only pending donations can be updated by their owner.
- Donors may cancel only pending donations; administrators may cancel non-terminal records.
- Status transitions are restricted:
  `PENDING -> CONFIRMED | CANCELLED`,
  `CONFIRMED -> REFUND_REQUESTED`,
  `REFUND_REQUESTED -> REFUNDED | CANCELLED`.
- `REFUNDED` and `CANCELLED` are terminal states.
- Controllers are thin and never return JPA entities. `DonationMapper` creates DTO responses.
- `@EntityGraph` loads donor and campaign associations in the same query for paginated reads.
- `@Transactional` keeps create/update/cancel operations atomic.

## Phase 5: Volunteer Management

Volunteer profiles are created by authenticated volunteers and begin in `PENDING` status.
The one-to-one user/profile relationship is enforced by a unique database key. Skills are
normalized in a separate `skills` table and linked through `volunteer_skills`.

| Method | Endpoint | Access | Purpose |
| --- | --- | --- | --- |
| `POST` | `/api/volunteers/me` | VOLUNTEER | Create a pending volunteer application. |
| `PUT` | `/api/volunteers/me` | VOLUNTEER | Update profile details and skills. |
| `GET` | `/api/volunteers/me` | VOLUNTEER | View the current profile/application state. |
| `GET` | `/api/volunteers` | ADMIN or NGO_COORDINATOR | List applications with optional status filter. |
| `GET` | `/api/volunteers/{id}` | ADMIN or NGO_COORDINATOR | View a volunteer profile. |
| `PATCH` | `/api/volunteers/{id}/approval` | ADMIN or NGO_COORDINATOR | Approve or reject a pending application. |

Pagination example:

```text
GET /api/volunteers?status=PENDING&page=0&size=10&sort=createdAt,desc
```

### Volunteer rules

- A user can have only one volunteer profile.
- Skills are trimmed, deduplicated case-insensitively, and reused when a matching skill exists.
- A profile can be updated by its owner after submission.
- Only `PENDING` applications can be reviewed.
- Approval decisions record the reviewer and decision timestamp.
- Only administrators and NGO coordinators can approve or reject applications.
- Event participation history will be added in Phase 7 with event registrations.
- Entity graphs load the profile, user, skills, and reviewer without exposing JPA entities.

## Phase 6: Campaign Management

Campaigns are created by administrators and NGO coordinators. A campaign starts in `DRAFT`
status and is activated through a separate status endpoint.

| Method | Endpoint | Access | Purpose |
| --- | --- | --- | --- |
| `POST` | `/api/campaigns` | ADMIN or NGO_COORDINATOR | Create a draft campaign. |
| `GET` | `/api/campaigns` | Authenticated user | List campaigns with status filter and pagination. |
| `GET` | `/api/campaigns/{id}` | Authenticated user | View campaign details. |
| `PUT` | `/api/campaigns/{id}` | Owner coordinator or ADMIN | Update an editable campaign. |
| `PATCH` | `/api/campaigns/{id}/status` | Owner coordinator or ADMIN | Apply an allowed status transition. |
| `DELETE` | `/api/campaigns/{id}` | Owner coordinator or ADMIN | Cancel a non-terminal campaign. |

Pagination example:

```text
GET /api/campaigns?status=ACTIVE&page=0&size=10&sort=startDate,asc
```

### Campaign rules

- Target amounts must be positive.
- Start dates cannot be in the past and end dates must be in the future.
- End dates cannot precede start dates.
- Coordinators may manage only campaigns they created; administrators may manage all.
- Allowed transitions are:
  `DRAFT -> ACTIVE | CANCELLED`,
  `ACTIVE -> PAUSED | COMPLETED | CANCELLED`,
  `PAUSED -> ACTIVE | CANCELLED`.
- `COMPLETED` and `CANCELLED` are terminal states.
- Completed or cancelled campaigns cannot be edited.
- Campaign responses use DTOs and entity graphs fetch the creator in the same query.

## Phase 7: Event Management

Events are created by administrators and NGO coordinators. Volunteers can register only for
open events when their application has been approved.

| Method | Endpoint | Access | Purpose |
| --- | --- | --- | --- |
| `POST` | `/api/events` | ADMIN or NGO_COORDINATOR | Create a draft event. |
| `GET` | `/api/events` | Authenticated user | List events with status filter and pagination. |
| `GET` | `/api/events/{id}` | Authenticated user | View event details. |
| `PUT` | `/api/events/{id}` | Owner coordinator or ADMIN | Update an editable event. |
| `PATCH` | `/api/events/{id}/status` | Owner coordinator or ADMIN | Apply an event status transition. |
| `DELETE` | `/api/events/{id}` | Owner coordinator or ADMIN | Cancel a non-terminal event. |
| `POST` | `/api/events/{id}/register` | VOLUNTEER | Register for an open event. |
| `GET` | `/api/events/{id}/registrations` | Owner coordinator or ADMIN | List event registrations. |
| `GET` | `/api/events/registrations/my` | VOLUNTEER | View personal registration history. |
| `PATCH` | `/api/events/{eventId}/registrations/{registrationId}/status` | Owner coordinator or ADMIN | Approve or reject registration. |
| `PATCH` | `/api/events/{eventId}/registrations/{registrationId}/attendance` | Owner coordinator or ADMIN | Record present or absent. |
| `DELETE` | `/api/events/{eventId}/registrations/{registrationId}` | Owner, coordinator, or ADMIN | Cancel a registration. |

### Event rules

- Event dates must be in the future and capacity must be positive.
- The `(event_id, volunteer_profile_id)` unique constraint prevents duplicate registration.
- Registration uses a pessimistic event lock so concurrent requests cannot exceed capacity.
- Pending and approved registrations reserve capacity; rejected or cancelled registrations
  release it.
- An event becomes `FULL` when reserved registrations reach capacity.
- Only approved volunteers can register.
- Registration review records the reviewer and decision time.
- Attendance can be recorded only for approved registrations.
- Event and registration responses are DTOs; entity graphs load required associations.

## Phase 8: Dashboard and Reports

Dashboard queries are read-only and restricted to administrators and NGO coordinators.

| Method | Endpoint | Access | Purpose |
| --- | --- | --- | --- |
| `GET` | `/api/dashboard` | ADMIN or NGO_COORDINATOR | Return totals and current counts. |
| `GET` | `/api/dashboard/donations/monthly?year=2026` | ADMIN or NGO_COORDINATOR | Return confirmed donation totals grouped by month. |

The dashboard reports:

- Confirmed donation total, count, and average.
- Approved volunteer count.
- Upcoming event count for `OPEN` and `FULL` events with a future/current date.
- Completed event count.
- Monthly confirmed donation totals and counts for the current year by default.

Aggregate queries are defined in repositories, avoid loading full entity collections, and run
inside read-only transactions. The monthly report accepts years from 2000 through 2100.
