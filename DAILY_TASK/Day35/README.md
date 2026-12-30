# Day 35 - Pair Code Review: Concept Mandate Rows 5-6

## Review scope and assumptions

The requested Concept Mandate document/rows and a partner repository were not
available in this workspace. The review target was therefore the supplied
Assignment 10 `RegistrationService`, and these provisional interpretations were
used:

| Row | Provisional review criterion |
| --- | --- |
| 5 | The service depends on abstractions through constructor injection rather than concrete infrastructure. |
| 6 | Validation and side effects have a clear order, and persistence/notification failures are distinguishable and tested. |

Replace these interpretations and repeat the review if the course's actual
rows 5-6 specify different criteria. This is a local peer-perspective review,
not a claim that a partner repository was exchanged.

## Findings

| Row | Result | Evidence and review notes |
| --- | --- | --- |
| 5 | Pass | `RegistrationService` receives `RegistrationValidator`, `RegistrationRepository`, and `RegistrationNotificationStrategy` in its constructor. Tests substitute lambdas and alternate strategies without changing the service. |
| 6 | Improvement applied | Validation already happened before persistence, and persistence before notification. However, a delivery error after persistence could look like a wholly failed registration and invite a duplicate retry. The service now wraps the explicit `NotificationDeliveryException` in `RegistrationNotificationException`, whose message states that registration was saved. The underlying cause is preserved. |
| 6 | Additional guard | A repository failure must stop notification. A focused test now verifies that notification is not attempted if persistence fails. |

The service does not silently retry or swallow provider failures. Callers can
handle the distinct partial-success exception and retry notification only.
Guaranteed delivery across process crashes would need a durable transactional
outbox and is intentionally outside this exercise's scope.

## Validation

From `assignment/Assignment 10`:

```powershell
mvn test
```

The unit tests cover normal ordering, invalid input, strategy replacement,
persistence failure, and notification failure after persistence.
