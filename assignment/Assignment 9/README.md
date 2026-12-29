# Assignment 9 - Logging and Monitoring

## Implementation

The NGO Management Spring Boot application uses SLF4J with Spring Boot's default Logback implementation. Its console pattern includes a request ID from the MDC. A request filter accepts a safe `X-Request-Id` (1-64 ASCII letters, digits, dots, underscores, or hyphens), otherwise generates a UUID, returns it in the response header, and clears it from MDC after the request.

Log levels are intentionally limited:

- **INFO**: application startup.
- **WARN**: request validation failures. Only the HTTP method and count of invalid fields are logged; submitted values and validation messages are not.
- **ERROR**: unexpected request/service failures. Only the HTTP method and exception type are logged; exception messages, stack traces, request bodies, and URLs are not.

Spring Boot's starter includes SLF4J; no additional logging dependency is required.

## Sample sanitized log extract

```text
2026-12-29T13:26:33.049+05:30 INFO  [main] [requestId=startup] com.ngo.NgoApplication - NGO Management application started
2026-12-29T13:27:02.184+05:30 WARN  [http-nio-8080-exec-2] [requestId=8ad2c4f1-0215-485a-9c0a-86d09f03c6de] c.n.exception.GlobalExceptionHandler - Request validation failed: method=POST fieldCount=1
2026-12-29T13:28:16.701+05:30 ERROR [http-nio-8080-exec-4] [requestId=trace-7f3a] c.n.exception.GlobalExceptionHandler - Unhandled request failure: method=GET errorType=IllegalStateException
```

These are illustrative entries, not captured production data. They contain no credentials, tokens, request payloads, personal details, query parameters, or exception text. The request ID can be used to correlate the client response with diagnostic logs.

## Basic production monitoring checklist

| Area | What to monitor | Example alert / response |
| --- | --- | --- |
| Availability | HTTP health/readiness probe success, uptime, and failed health checks across instances. | Page on repeated probe failures or an agreed availability SLO breach; verify deployment, dependencies, and instance health. |
| Latency | Request duration percentiles (p50, p95, p99), endpoint-level latency, and database query duration. | Alert when p95 exceeds the service SLO for a sustained window; inspect slow endpoints and database saturation. |
| Errors | HTTP 5xx rate, request validation/4xx rate, unhandled exception count, and dependency failures. | Alert on elevated 5xx or dependency errors; correlate by request ID and inspect sanitized error type and service health. |
| Resource use | CPU, heap and garbage collection, memory, thread usage, disk, database connections, and pool saturation. | Warn before capacity limits; scale or investigate leaks, blocked threads, and connection exhaustion. |

Operational practice:

- Define service-specific SLOs and alert thresholds; review alert noise and dashboards regularly.
- Keep health probes lightweight and exclude secrets from health responses.
- Restrict log access and retention; do not log passwords, JWTs, authorization headers, request/response bodies, or unnecessary personal information.
- Include request IDs in support reports, but do not use them as metric labels (to avoid high-cardinality metrics).
- Verify alerts and recovery procedures during release reviews and incident exercises.
