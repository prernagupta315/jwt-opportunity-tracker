# JWT Opportunity Tracker

> **Spring Boot 3 · Spring Security 6 · JWT (HS256) · JPA · H2 · JUnit 5 · Mockito · Docker**
>
> Backend REST API implementing **JWT-based authentication** and
> **role-based authorization** for an "Opportunity Management" style
> module — modelled loosely on the enterprise Sales CRM domain worked on
> at Sutherland Global Services (Aspire Portal), without any real
> customer data or code.

---

## Why this project exists

This repo is the reference implementation behind the resume bullet:

> *"Implemented JWT-based authentication and role-based authorization
> using Spring Security for the Opportunity Management module, protecting
> REST endpoints and enforcing least-privilege access across sales-team
> roles."*

Every design choice below is intentionally the "canonical" one so it
lines up with what interviewers at product companies (Oracle, Microsoft,
Salesforce, Adobe, Atlassian, ServiceNow, Walmart Global Tech) expect
to hear on a screen.

---

## Architecture

```
┌────────────────────┐   Bearer <access-jwt>   ┌────────────────────────────┐
│  Client (Postman / │ ─────────────────────▶  │  Spring Boot 3 REST API    │
│   curl / React)    │                          │                            │
└────────────────────┘                          │  ┌──────────────────────┐  │
                                                │  │ Security Filter Chain│  │
                                                │  │  1. JwtAuthFilter    │  │
                                                │  │  2. Auth Manager     │  │
                                                │  │  3. @PreAuthorize    │  │
                                                │  └──────────────────────┘  │
                                                │           │                │
                                                │           ▼                │
                                                │  ┌──────────────────────┐  │
                                                │  │ AuthController       │  │
                                                │  │ OpportunityController│  │
                                                │  └──────────────────────┘  │
                                                │           │                │
                                                │           ▼                │
                                                │  ┌──────────────────────┐  │
                                                │  │ Services (@Service)  │  │
                                                │  └──────────────────────┘  │
                                                │           │                │
                                                │           ▼                │
                                                │  ┌──────────────────────┐  │
                                                │  │ Repositories (JPA)   │  │
                                                │  └──────────────────────┘  │
                                                │           │                │
                                                │           ▼                │
                                                │  ┌──────────────────────┐  │
                                                │  │  H2 (dev) / Oracle   │  │
                                                │  │  MySQL (prod-ready)  │  │
                                                │  └──────────────────────┘  │
                                                └────────────────────────────┘
```

**Package layout (feature-based, not layer-based):**

```
com.prerna.opportunitytracker
├── OpportunityTrackerApplication      # main
├── config/     SecurityConfig         # filter chain, providers, encoder
├── security/   JwtService             # generate / validate JWTs
│              JwtAuthenticationFilter # OncePerRequestFilter
│              CustomUserDetailsService
├── user/       User, Role, UserRepository
├── auth/       AuthController, AuthService, dto/*
├── opportunity/ Opportunity, OpportunityController, OpportunityService,
│               OpportunityRepository, OpportunityStage, dto/*
├── common/     ApiError, GlobalExceptionHandler
└── exception/  ResourceNotFoundException, InvalidTokenException
```

---

## Tech stack

| Concern                | Choice                              |
| ---------------------- | ----------------------------------- |
| Language               | Java 17                             |
| Framework              | Spring Boot 3.2.x                   |
| Security               | Spring Security 6                   |
| JWT library            | JJWT 0.12.x (HS256)                 |
| ORM                    | Spring Data JPA + Hibernate         |
| DB (dev)               | H2 in-memory + `/h2-console`        |
| DB (prod-ready)        | swap `spring.datasource.*` → Oracle / MySQL |
| Password hashing       | BCrypt (strength 10)                |
| Validation             | Bean Validation (Jakarta)           |
| Build                  | Maven                               |
| Tests                  | JUnit 5 + Mockito + AssertJ         |
| Container              | Docker (multi-stage, Temurin JRE 17)|
| Java conventions       | Lombok, Records for DTOs            |

---

## Run it locally (3 commands)

```bash
git clone https://github.com/prernagupta315/jwt-opportunity-tracker.git
cd jwt-opportunity-tracker
mvn spring-boot:run
```

App starts on `http://localhost:8080`.
H2 console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:opportunitytracker`)

### Seed users

| Username  | Password        | Role            |
| --------- | --------------- | --------------- |
| `manager` | `Password@123`  | `SALES_MANAGER` |
| `rep`     | `Password@123`  | `SALES_REP`     |

---

## Run in Docker

```bash
docker build -t opportunity-tracker .
docker run --rm -p 8080:8080 opportunity-tracker
```

---

## API tour (curl)

### 1. Login → get tokens

```bash
curl -s -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"manager","password":"Password@123"}'
```

Response:

```json
{
  "accessToken": "eyJhbGciOi...",
  "refreshToken": "eyJhbGciOi...",
  "tokenType": "Bearer",
  "expiresInSeconds": 900
}
```

### 2. Register a new user (defaults to SALES_REP)

```bash
curl -s -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"new-rep","email":"new@aspire.local","password":"Password@123"}'
```

### 3. Refresh an access token

```bash
curl -s -X POST http://localhost:8080/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{"refreshToken":"<PASTE-REFRESH-TOKEN>"}'
```

### 4. List opportunities (any authenticated user)

```bash
curl -s http://localhost:8080/opportunities \
  -H "Authorization: Bearer <ACCESS-TOKEN>"
```

### 5. Create opportunity (SALES_MANAGER only → 403 for SALES_REP)

```bash
curl -s -X POST http://localhost:8080/opportunities \
  -H "Authorization: Bearer <MANAGER-ACCESS-TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"name":"New Deal","accountName":"Initrode","stage":"PROSPECT","amount":15000}'
```

### 6. Delete opportunity (SALES_MANAGER only)

```bash
curl -s -X DELETE http://localhost:8080/opportunities/1 \
  -H "Authorization: Bearer <MANAGER-ACCESS-TOKEN>"
```

### 7. Try to create as a SALES_REP → 403 Forbidden ✅

```bash
curl -i -X POST http://localhost:8080/opportunities \
  -H "Authorization: Bearer <REP-ACCESS-TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"name":"X","accountName":"Y","stage":"PROSPECT","amount":1}'
# → HTTP/1.1 403 Forbidden
```

---

## Security design — the "why" behind each choice

| Decision                                                | Rationale (what to say in interviews)                                                                       |
| ------------------------------------------------------- | ----------------------------------------------------------------------------------------------------------- |
| **Stateless session** (`SessionCreationPolicy.STATELESS`) | JWT itself carries identity → no server session → horizontally scalable behind a load balancer.             |
| **CSRF disabled**                                       | Only needed for cookie-based auth. Bearer-token APIs don't ride the browser's ambient credentials.          |
| **`OncePerRequestFilter`**                              | Guarantees exactly one execution per HTTP request, even with `RequestDispatcher.forward/include`.           |
| **Custom filter placed BEFORE `UsernamePasswordAuthenticationFilter`** | Ensures JWT is inspected before Spring's built-in form-login flow would kick in.                            |
| **HS256 with a shared secret**                          | Simple + fast for a single-service demo. In prod → RS256 with a KMS-managed key pair when multiple services need to verify. |
| **BCrypt for passwords**                                | Adaptive (work factor tunable), salted per-hash, industry standard. Never MD5/SHA-1/SHA-256 for passwords.  |
| **Access 15 min / Refresh 7 days**                      | Small blast radius on a leaked access token; refresh flow lets long-lived sessions exist without long-lived JWTs. |
| **Separate `type` claim on access vs refresh**          | Prevents refresh tokens being used to authenticate arbitrary endpoints — a real vulnerability if omitted.   |
| **`@PreAuthorize("hasRole('SALES_MANAGER')")`**         | Method-level authorization is more precise and greppable than URL-based rules for domain endpoints.         |
| **`@ControllerAdvice` + `ApiError`**                    | Consistent error contract across all endpoints. Panels always ask about this.                               |
| **Secret via env var** (`${JWT_SECRET}`) with a dev default | Zero-friction local run, zero secret leakage in prod. Never commit real secrets.                            |

---

## Roadmap (things you would add for production)

- Persist refresh tokens (hashed) → enable server-side revocation.
- Rotate refresh token on every successful `/auth/refresh`.
- Migrate to RS256 (JWKS) once >1 service verifies tokens.
- Add `spring-boot-starter-actuator` metrics + `/health` liveness probe.
- Rate-limit `/auth/login` (Bucket4j / Redis).
- Switch H2 → Oracle 19c or PostgreSQL via `spring.datasource.*`.
- Swagger / OpenAPI 3 via `springdoc-openapi`.
- CORS config for a React frontend on a different origin.
- Integration tests (`@SpringBootTest` + `MockMvc` + `@WithMockUser`).

---

## Tests

```bash
mvn test
```

Covers:

- `JwtServiceTest` — access/refresh round-trip, tampered token, expiry.
- `OpportunityServiceTest` — Mockito unit tests for CRUD flow.

---

## License

MIT (see `LICENSE`).
