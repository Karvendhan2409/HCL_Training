# Day 25 - Notification Lab (Spring DI, Qualifiers, Lifecycle, and Scopes)

This Spring Boot 3.4 / Java 21 project demonstrates dependency injection, bean
disambiguation, bean lifecycle callbacks, and singleton vs. prototype scopes.

## Concepts Covered

- **Interface & Implementations:**
  - [NotificationSender.java](./src/main/java/com/example/notificationlab/NotificationSender.java)
  - [EmailNotificationSender.java](./src/main/java/com/example/notificationlab/EmailNotificationSender.java) (`@Component("emailSender")` + `@Primary`)
  - [SmsNotificationSender.java](./src/main/java/com/example/notificationlab/SmsNotificationSender.java) (`@Component("smsSender")`)
- **Constructor Injection with `@Primary` and `@Qualifier`:**
  - [NotificationDispatcher.java](./src/main/java/com/example/notificationlab/NotificationDispatcher.java) injects the primary `NotificationSender` (Email) alongside explicit `@Qualifier("emailSender")` and `@Qualifier("smsSender")` dependencies via its constructor.
- **Bean Lifecycle Logging (`CONSTRUCTOR` → `@PostConstruct` → `@PreDestroy`):**
  - [LifecycleTracker.java](./src/main/java/com/example/notificationlab/LifecycleTracker.java) logs and records every instantiation, initialization, and destruction callback with the bean's `System.identityHashCode`.
- **Singleton vs. Prototype Scope (`System.identityHashCode`):**
  - [SingletonAuditTracker.java](./src/main/java/com/example/notificationlab/SingletonAuditTracker.java): Two lookups return the same instance and identical identity hash code.
  - [PrototypeNotificationContext.java](./src/main/java/com/example/notificationlab/PrototypeNotificationContext.java): Two lookups return distinct instances with different identity hash codes and correlation IDs; Spring runs `@PostConstruct` on creation while container-managed `@PreDestroy` applies only to singletons.

## Run and Verify

From `DAILY_TASK/Day25`:

```powershell
mvn -o test
mvn -o spring-boot:run
```
