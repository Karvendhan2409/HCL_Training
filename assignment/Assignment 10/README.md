# Assignment 10 - SOLID and Design Patterns

## SRP refactor

The original `RegistrationManager` design combined three reasons to change:
validation rules, database details, and email-provider behavior. A validation
change, persistence change, or email-provider change would all require editing
the same class. `RegistrationService` now only coordinates those operations;
`DefaultRegistrationValidator`, a `RegistrationRepository`, and a
`RegistrationNotificationStrategy` each own one responsibility.

The service receives those abstractions through its constructor. The demo uses
an in-memory repository and an email strategy, while `JdbcRegistrationRepository`
shows how JDBC persistence can replace the in-memory implementation. The JDBC
repository creates its small table on first save and uses a prepared statement.
The email gateway in the demo prints the outgoing message instead of contacting
an external provider.

The service validates, saves, then sends the notification. If a strategy reports
a delivery failure, `RegistrationNotificationException` makes the partial
success explicit: the registration is already saved, and callers should retry
notification rather than repeat registration. Reliable automatic delivery
across process crashes would require a transactional outbox; this small exercise
does not implement one.

## Strategy and dependency inversion

`RegistrationNotificationStrategy` defines an interchangeable notification
algorithm. `EmailNotificationStrategy` sends through the injected `EmailGateway`;
`ConsoleNotificationStrategy` provides a local alternative. `RegistrationService`
depends on the strategy interface, not either concrete strategy. Validation and
storage are likewise constructor-injected interfaces.

## Class sketch

```mermaid
classDiagram
    class RegistrationService {
        -RegistrationValidator validator
        -RegistrationRepository repository
        -RegistrationNotificationStrategy notificationStrategy
        +register(Registration)
    }
    class RegistrationValidator {
        <<interface>>
        +validate(Registration)
    }
    class DefaultRegistrationValidator
    class RegistrationRepository {
        <<interface>>
        +save(Registration)
    }
    class InMemoryRegistrationRepository
    class JdbcRegistrationRepository
    class RegistrationNotificationStrategy {
        <<interface>>
        +notifyRegistration(Registration)
    }
    class EmailNotificationStrategy
    class ConsoleNotificationStrategy
    class EmailGateway {
        <<interface>>
        +send(recipient, subject, body)
    }
    RegistrationService --> RegistrationValidator
    RegistrationService --> RegistrationRepository
    RegistrationService --> RegistrationNotificationStrategy
    DefaultRegistrationValidator ..|> RegistrationValidator
    InMemoryRegistrationRepository ..|> RegistrationRepository
    JdbcRegistrationRepository ..|> RegistrationRepository
    EmailNotificationStrategy ..|> RegistrationNotificationStrategy
    ConsoleNotificationStrategy ..|> RegistrationNotificationStrategy
    EmailNotificationStrategy --> EmailGateway
```

## Other pattern use cases

| Pattern | Appropriate use case here |
| --- | --- |
| Factory | Choose and construct the configured notification strategy (`email` or `console`) at application startup, keeping selection out of business logic. |
| Adapter | Wrap a provider SDK or legacy mail client's incompatible method in `EmailGateway`, so the notification strategy stays provider-independent. |
| Repository | `RegistrationRepository` isolates registration storage; the in-memory and JDBC implementations can be swapped without changing `RegistrationService`. |
| Builder | Build a registration request with optional profile fields (for example, phone, address, and preferences) without adding a long constructor full of optional arguments. The current two-field model does not need a builder. |

## Why not apply patterns everywhere?

A pattern adds types, indirection, and concepts that maintainers must learn. If
there is only one stable implementation and no variation or testing boundary,
an interface/factory/builder can make a simple flow harder to follow without
improving changeability. Introduce a pattern when it resolves a concrete
variation, coupling, construction, or testability problem; keep the simpler
design otherwise.

## Run

From this directory:

```powershell
mvn test
mvn package
java -cp target/classes com.hcl.training.assignment10.Assignment10Demo
```
