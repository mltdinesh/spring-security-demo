# spring-security-demo — SecureNotes

A Spring Boot REST API for notes, with role-based access control built on Spring Security. Users create, read, update and delete their own notes, and Spring Security decides who can see or change each note. Data lives in an in-memory H2 database that is seeded with sample users and notes on every startup.

## Tech stack

- Java 17, Spring Boot 3.5, Maven (wrapper included)
- Spring Web, Spring Data JPA, Spring Security, Bean Validation
- H2 in-memory database
- JUnit 5, MockMvc, spring-security-test

## Users and roles (seed data)

| User  | Password | Role  |
|-------|----------|-------|
| admin | admin123 | ADMIN |
| alice | alice123 | USER  |
| bob   | bob123   | USER  |

Passwords are stored as BCrypt hashes. These are demo credentials only.

## Notes

Each note has a title, content, a security level (`PUBLIC` or `PRIVATE`), an owner, and created and updated timestamps.

- **PUBLIC** notes are visible to everyone, including anonymous visitors.
- **PRIVATE** notes are visible only to their owner and admins.

## API endpoints

| Method | Endpoint                | Who can access                    | Purpose                              |
|--------|-------------------------|-----------------------------------|--------------------------------------|
| GET    | `/api/notes/public/all` | Anyone                            | List all public notes                |
| GET    | `/api/notes/my-notes`   | Logged-in user                    | List the current user's notes        |
| GET    | `/api/notes/{id}`       | Logged-in user (private notes: owner or admin) | Get one note            |
| POST   | `/api/notes`            | Logged-in user                    | Create a note owned by the caller    |
| PUT    | `/api/notes/{id}`       | Owner or admin                    | Update a note                        |
| DELETE | `/api/notes/{id}`       | Owner or admin                    | Delete a note                        |
| GET    | `/api/notes/admin/all`  | ADMIN only                        | List every note                      |
| POST   | `/api/auth/register`    | Anyone                            | Register a new USER (optional step)  |

Expected responses: **401** when not logged in, **403** when logged in without permission (for example, alice editing bob's note), **404** when a note doesn't exist, and **400** when the input is invalid.

## Architecture

```
Controller (REST, DTOs) -> Service (business and ownership rules) -> Repository (Spring Data JPA) -> H2
                    ^
        Spring Security filter chain (HTTP Basic, later JWT)
```

## Security concepts covered

- Authentication backed by the database through a custom `UserDetailsService`
- Password hashing with BCrypt
- URL rules in a `SecurityFilterChain` (`permitAll`, `authenticated`, `hasRole`)
- Method-level security with `@PreAuthorize`
- Ownership checks: users can change only their own notes, and admins can change any note
- Correct 401 and 403 handling with a global exception handler
- Security tests using `@WithMockUser` and MockMvc
- Optionally, stateless JWT authentication

## Running locally

```bash
# Windows
.\mvnw.cmd spring-boot:run

# macOS / Linux
./mvnw spring-boot:run
```

- API: http://localhost:8080
- H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:securenotes`, user `sa`, empty password)

### Register a user

```bash
curl -i -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"carol","password":"carol1234"}'

# then log in with the new account
curl -u carol:carol1234 http://localhost:8080/api/notes/my-notes
```

On Windows PowerShell, call `curl.exe` instead of `curl`, put the command on one line and escape the inner quotes. New accounts always get the `USER` role.

Run the tests:

```bash
.\mvnw.cmd test
```

## Build steps

The project is built step by step with Claude Code. Each step's prompt is saved in [`docs/prompts/`](docs/prompts/).

For step-by-step manual checks with curl, see [`docs/api-testing.md`](docs/api-testing.md).

1. ✅ Project scaffold
2. ✅ Domain model, repositories and seed data
3. ✅ DTOs, service layer and ownership logic
4. ✅ Security configuration (`UserDetailsService`, `SecurityFilterChain`, H2 console access)
5. ✅ REST controller with all CRUD endpoints
6. ✅ Validation and global exception handling
7. ⬜ Integration tests for each role and endpoint
8. ⬜ Optional extras
   - ✅ User registration
   - ⬜ JWT
   - ⬜ Swagger/OpenAPI
