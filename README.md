# Subscription Manager for Organisations

A multi-tenant REST backend where organisations manage their users and (planned) their software subscriptions. Each user belongs to exactly one organisation, and every request is scoped to the caller's organisation.

**Status: in progress.** Registration, login, user management, tenant isolation and a consistent error format are built and tested. Subscription tracking is the next feature.

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4.1.1, Spring Web, Spring Data JPA (Hibernate 7) |
| Security | Spring Security 7, stateless JWT authentication (jjwt), BCrypt password hashing |
| Database | MySQL |
| Testing | JUnit 6, Mockito, Spring MockMvc |

## What is built

| Feature | Details |
|---|---|
| Organisation registration | Creates the organisation and its first admin in one transaction |
| Login | Returns a JWT; the same 401 answer for a wrong password, an unknown email and a removed user |
| Current user | `GET /me` returns the user id, organisation id and role taken from the token |
| User management (admin only) | Create a user with a temporary password, change a role, remove a user |
| Last-admin rule | The last admin of an organisation cannot be removed or demoted |
| Tenant isolation | The organisation id comes from the JWT, and another organisation's users return 404 |
| Error handling | One JSON error format for 400, 401, 403, 404, 409 and 500; the 500 response never includes internal details |

## Endpoints

| Method and path | Who | Purpose |
|---|---|---|
| `POST /register` | Anyone | Register an organisation and its first admin |
| `POST /login` | Anyone | Log in and receive a JWT |
| `GET /me` | Logged in | Current user (user id, organisation id, role) |
| `POST /users` | Admin | Create a user in the admin's organisation |
| `PATCH /users/{id}` | Admin | Change a user's role |
| `DELETE /users/{id}` | Admin | Remove a user |

Send the token as `Authorization: Bearer <token>`.

## Error format

Every error uses the same body:

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "User with email jane@example.com already exists.",
  "details": {}
}
```

| Status | When |
|---|---|
| 400 | Invalid request body or failed validation |
| 401 | No token, an invalid token, or a failed login |
| 403 | Logged in, but the role is not allowed |
| 404 | Unknown URL, or a resource in another organisation |
| 409 | Conflict, for example a duplicate email or the last-admin rule |
| 500 | Unexpected error (generic message, details only in the server log) |

## Running the project

Requirements: Java 17, Maven, a running MySQL server with an empty schema.

Set these environment variables (do not commit real values):

| Variable | Purpose |
|---|---|
| `DB_USER` | MySQL user |
| `DB_PASSWORD` | MySQL password |
| `JWT_SECRET` | Secret used to sign tokens |

Point the datasource URL in `application.properties` at your schema, then:

```
./mvnw spring-boot:run
```

## Running the tests

```
./mvnw test
```

The suite has 82 automated tests:

| Kind | Examples |
|---|---|
| Unit tests (Mockito) | Registration and login services: duplicate email, rollback, wrong password |
| Controller tests (MockMvc) | Security rules, 401 and 403 bodies, validation errors, unknown URL |
| Repository tests | Queries scoped by organisation |
| Integration tests (real MySQL, rolled back) | Tenant isolation; register, login and `/me`; admin creates a user who can log in; duplicate registration; removed user and unknown email are rejected |

The integration tests need the same environment variables and a reachable MySQL schema.

## Planned (not built yet)

- Subscriptions per organisation and renewal tracking
- API documentation (Swagger / OpenAPI)
- Docker and a CI pipeline

## Project layout

```
src/main/java/com/example/subscriptionmanager
├── auth        registration, login, current user
├── user        user management and tenant scoping
├── security    JWT filter, security rules, 401 and 403 handlers
└── exception   global exception handler and error body
```
