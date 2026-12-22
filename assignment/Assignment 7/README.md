# Assignment 7 - Spring Security and JWT

A standalone Spring Boot 3.4.4 / Java 21 API demonstrating stateless bearer-token authentication, signed JWT access tokens, and role-based authorization. The demo accounts are in-memory and are for local practice only.

## Login-to-protected-request flow

```mermaid
sequenceDiagram
    actor Client
    participant API as Spring Security API
    participant Auth as AuthenticationManager
    participant Users as UserDetailsService
    participant JWT as JWT encoder/decoder
    Client->>API: POST /api/auth/login (username, password)
    API->>Auth: Authenticate credentials
    Auth->>Users: Load user and BCrypt password hash
    Users-->>Auth: User + roles
    Auth-->>API: Authenticated principal
    API->>JWT: Sign HS256 token (sub, roles, iss, iat, exp)
    JWT-->>API: Signed access token (15 minutes)
    API-->>Client: 200 {accessToken, tokenType, expiresInSeconds}
    Client->>API: GET protected endpoint + Authorization: Bearer <token>
    API->>JWT: Verify signature, issuer, and expiry
    JWT-->>API: Validated claims and ROLE_ authorities
    API->>API: Check endpoint role
    API-->>Client: 200 allowed; 401 invalid/missing token; 403 insufficient role
```

The client sends credentials only to the login endpoint over HTTPS. Successful authentication results in a signed access token; passwords are not included in it. The client presents the token on subsequent requests. Spring's resource-server filter validates the signature, standard time claims, and configured issuer before method-level role checks run.

## Run locally

Set your own secret and passwords in PowerShell before starting. The HMAC secret must be Base64-encoded and decode to at least 32 bytes:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:JWT_SECRET_BASE64 = [Convert]::ToBase64String($bytes)
$env:ADMIN_PASSWORD = 'replace-with-a-strong-local-password'
$env:STUDENT_PASSWORD = 'replace-with-a-strong-local-password'
mvn spring-boot:run
```

The server runs on `http://localhost:8080`. Use TLS in any deployment beyond local development. No production or reusable credential is checked into the main application configuration.

## Endpoints and authorization

| Method | Path | Access | Purpose |
|---|---|---|---|
| POST | `/api/auth/login` | Public | Exchange username/password for access token |
| GET | `/api/public/info` | Public | Public status information |
| GET | `/api/student/profile` | `STUDENT` or `ADMIN` | Example authenticated resource |
| GET | `/api/admin/reports` | `ADMIN` | Example administrator-only resource |

Authorization is enforced by the stateless filter chain and `@PreAuthorize`. A missing/invalid/expired token returns `401`; a valid token without the required role returns `403`. Login failures return `401`. The demonstration's users are held in memory; replace them with a managed identity store for real applications.

## Test credentials and endpoint evidence

The following credentials exist only in `src/test/resources/application-test.properties` and are used by integration tests:

| Role | Username | Password |
|---|---|---|
| ADMIN | `admin` | `admin-test-7` |
| STUDENT | `student` | `student-test-7` |

Run all endpoint tests from this directory:

```powershell
mvn test
```

`SecurityFlowIntegrationTest` covers anonymous public access, student and admin access boundaries, missing, blank, and incorrect credentials, and rejection of tampered and expired tokens. Expected result: **5 tests, 0 failures, 0 errors**.

## Token expiry, signature, and refresh-token risks

- **Expiry:** Access tokens expire after 900 seconds. The decoder rejects expired tokens. Short lifetimes limit (but do not eliminate) exposure after token theft. A client must authenticate again after expiry in this demo.
- **Signature:** Tokens use HS256 and a secret supplied as Base64 via `JWT_SECRET_BASE64`; the decoder verifies the signature and issuer, plus standard time claims. Never commit or log the secret. HS256 requires the same secret for signing and verification, so production key rotation and secret access need careful control.
- **Refresh tokens:** This example intentionally does not issue refresh tokens. Long-lived refresh tokens are bearer credentials and can extend the impact of theft. If added, store them securely, rotate on every use, detect reuse, revoke on logout/compromise, bind them to a client where practical, and keep them separate from short-lived access tokens.

## Sample security configuration review checklist

These are weaknesses to look for in a deliberately weak sample configuration (such as broad `permitAll`, default form login, and no explicit JWT validation), and the corresponding control applied here where appropriate:

- [x] **Overly broad public access:** Only `/api/public/**` and `/api/auth/login` are public; other routes require authentication.
- [x] **No role boundary:** Method security restricts the admin endpoint to `ADMIN`; a `STUDENT` receives `403`.
- [x] **No signature verification / weak signing key:** HS256 signature is verified using a configured secret; startup rejects secrets shorter than 256 bits.
- [x] **No expiry or issuer validation:** Access tokens expire in 15 minutes and the decoder validates expiry and issuer.
- [x] **Plaintext or weak password storage:** Demo passwords are BCrypt-encoded in memory; a production identity provider and managed password policy are still required.
- [x] **Stateful defaults for a bearer API:** Sessions are stateless and form login/basic auth are not enabled.
- [x] **Hard-coded application credentials:** Main properties require externally supplied passwords and signing secret; only isolated test-profile credentials are checked in.
- [ ] **No TLS, throttling, or login abuse controls:** Configure HTTPS at the edge and add rate limiting, lockout/monitoring, and alerting before deployment.
- [ ] **Unsafe refresh-token support:** No refresh endpoint is provided; if introduced, implement rotation, reuse detection, and revocation rather than accepting long-lived reusable tokens.

## Implementation notes

This assignment uses HS256 to keep the signing/verification flow self-contained. The in-memory user store and HMAC secret mechanism are instructional only; production systems should use a managed identity provider or secure persistent identity store, secret management/key rotation, HTTPS, and operational abuse controls.
