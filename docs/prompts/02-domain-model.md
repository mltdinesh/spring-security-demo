# Step 2: Domain model and seed data

## Prompt

```
Step 2: Create the domain model and seed data. No controllers or security config yet.

1. Enum `Role` (USER, ADMIN) and enum `SecurityLevel` (PUBLIC, PRIVATE) in package model.

2. Entity `User` (table name "app_users", since "user" is reserved in H2):
   - id (Long, generated), username (unique, not null), password (not null),
     role (Role, stored as STRING).

3. Entity `SecureNote` (table "secure_notes"):
   - id (Long, generated), title (not null, max 100), content (max 2000),
   - securityLevel (SecurityLevel, STRING, not null),
   - owner (ManyToOne LAZY to User, not null),
   - createdAt, updatedAt (set with @PrePersist / @PreUpdate).

4. Repositories in package repository:
   - UserRepository: Optional<User> findByUsername(String username), boolean existsByUsername(String username)
   - SecureNoteRepository: List<SecureNote> findBySecurityLevel(SecurityLevel level),
     List<SecureNote> findByOwnerUsername(String username)

5. A `DataInitializer` (CommandLineRunner in package config) that seeds:
   - users: admin/admin123 (ADMIN), alice/alice123 (USER), bob/bob123 (USER)
   - passwords encoded with BCrypt. Define a PasswordEncoder bean in a separate
     config class `PasswordConfig` (not in a security config yet)
   - 2 PUBLIC + 1 PRIVATE note for alice, 1 PUBLIC + 1 PRIVATE note for bob, 1 PRIVATE note for admin

6. Add `spring.jpa.show-sql=true` and `spring.jpa.open-in-view=false` to application.properties.

7. Add a @DataJpaTest `SecureNoteRepositoryTest` that checks findBySecurityLevel(PUBLIC)
   and findByOwnerUsername("alice") return the expected counts.

Use plain getters/setters/constructors (no Lombok). Then run `.\mvnw.cmd test` and report the results.
```

## Design notes

- No Lombok: keeps code explicit and avoids IDE setup.
- `open-in-view=false`: map entities to DTOs in the service layer to avoid lazy-loading issues.
- PasswordEncoder in its own config class to avoid a circular dependency with SecurityConfig later.

## Result

Claude Code went well beyond this step. Besides the model, repositories, seed data and repository test, it also created:
- DTOs (`NoteRequest`, `NoteResponse` records), `NoteService` with ownership checks
- `NoteController` (`/api/notes/public`, `/mine`, `/{id}`, POST, PUT, DELETE) and `AdminNoteController` (`/api/admin/notes`)
- `SecurityConfig` (HTTP Basic + form login, H2 console open) and `DatabaseUserDetailsService`
- `GlobalExceptionHandler` (ProblemDetail responses) and `NoteNotFoundException`
- `NoteControllerTest`: 19 MockMvc tests across all roles

Differences from the plan, fixed in Step 3: endpoint paths, the public endpoint requiring login, admins unable to update notes, ownership checks done by hand instead of `@PreAuthorize`, and form login on a REST API.
