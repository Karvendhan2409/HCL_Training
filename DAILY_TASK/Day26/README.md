# Day 26 - Spring Boot Web, Actuator, `@ConfigurationProperties`, Profiles, and `--debug` Report

This Spring Boot 3.4 / Java 21 application combines `spring-boot-starter-web` and
`spring-boot-starter-actuator`, externalizes 3 validated settings via
`@ConfigurationProperties`, switches values across `dev` and `prod` profiles,
and captures the `--debug` auto-configuration evaluation report.

## Files

- [pom.xml](./pom.xml): Maven project with `spring-boot-starter-web`, `spring-boot-starter-actuator`, `spring-boot-starter-validation`, and `spring-boot-starter-test`.
- [LabSettingsProperties.java](./src/main/java/com/example/actuatorlab/LabSettingsProperties.java): `@Validated` `@ConfigurationProperties(prefix = "app.lab")` binding `environmentName`, `maxRetries`, and `bannerMessage`.
- [SettingsController.java](./src/main/java/com/example/actuatorlab/SettingsController.java): `GET /api/settings` returning active profiles and the 3 bound settings.
- [ActuatorProfileLabApplication.java](./src/main/java/com/example/actuatorlab/ActuatorProfileLabApplication.java): Main application enabling `LabSettingsProperties`.
- [application.yml](./src/main/resources/application.yml), [application-dev.yml](./src/main/resources/application-dev.yml), [application-prod.yml](./src/main/resources/application-prod.yml): Base configuration (exposing `health`, `info`, `env`, `conditions`) and profile overrides for `dev` and `prod`.
- [DevProfileSettingsTest.java](./src/test/java/com/example/actuatorlab/DevProfileSettingsTest.java) & [ProdProfileSettingsTest.java](./src/test/java/com/example/actuatorlab/ProdProfileSettingsTest.java): Automated tests verifying `dev` and `prod` property binding, `/api/settings`, `/actuator/health`, `/actuator/info`, and `/actuator/conditions`.
- [autoconfig-debug-report.txt](./autoconfig-debug-report.txt): Captured `--debug` startup output showing the `CONDITIONS EVALUATION REPORT` (`Positive matches`, `Negative matches`, and `Unconditional classes`).

## Profile Values Comparison

| Setting (`app.lab.*`) | Default (`application.yml`) | `dev` (`application-dev.yml`) | `prod` (`application-prod.yml`) |
| --- | --- | --- | --- |
| `environment-name` | `default` | `development` | `production` |
| `max-retries` | `3` | `2` | `5` |
| `banner-message` | `Running with default profile` | `Development profile active` | `Production profile active` |

## Run and Verify

Run all tests (`dev` and `prod` profiles):

```powershell
mvn test
```

Run with a specific profile and `--debug` auto-configuration report:

```powershell
mvn spring-boot:run "-Dspring-boot.run.arguments=--debug --spring.profiles.active=dev"
mvn spring-boot:run "-Dspring-boot.run.arguments=--debug --spring.profiles.active=prod"
```

Inspect endpoints while running:
- `GET /api/settings`
- `GET /actuator/health`
- `GET /actuator/info`
- `GET /actuator/conditions`
