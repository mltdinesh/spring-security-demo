# Step 4: User registration

## Prompt

```
Step 4: Add user registration. Keep HTTP Basic for now (JWT comes in Step 5).

1. DTOs in package dto:
   - RegisterRequest(username, password):
       username: @NotBlank, @Size(min = 3, max = 50), @Pattern letters, digits, '.', '_' or '-' only
       password: @NotBlank, @Size(min = 8, max = 100)
   - UserResponse(id, username, role)   // never return the password

2. UserService in package service:
   - register(RegisterRequest): trims the username, throws UsernameAlreadyExistsException if
     existsByUsername is true, encodes the password with PasswordEncoder, always assigns Role.USER,
     saves and returns UserResponse.
   - Also catch DataIntegrityViolationException on save and rethrow UsernameAlreadyExistsException
     (covers two requests registering the same name at once).

3. AuthController in package controller, @RequestMapping("/api/auth"):
   - POST /register -> 201 Created with UserResponse body.

4. Exceptions:
   - UsernameAlreadyExistsException in package exception.
   - GlobalExceptionHandler: map it to 409 CONFLICT ProblemDetail
     ("Username already taken: <name>").

5. SecurityConfig: permitAll for POST /api/auth/register. Everything else unchanged.

6. Tests: new AuthControllerTest (@SpringBootTest, @AutoConfigureMockMvc, @Transactional):
   - register a new user -> 201, body has username and role USER, no password field
   - register "alice" -> 409 with JSON body
   - username "ab", password "short", or blank fields -> 400 with errors for each field
   - a body with an extra "role":"ADMIN" field still creates a USER (no privilege escalation)
   - the newly registered user can then call GET /api/notes/my-notes with HTTP Basic -> 200, empty list
   - the stored password is a BCrypt hash, not the raw password

7. README.md: tick the registration part of step 8, and add a short "Register a user" curl example.

Then run `.\mvnw.cmd test` and report the results.
```

## Design notes

- Role is always USER on registration and never read from the request, so nobody can sign up as ADMIN.
- 409 Conflict is the standard status for a duplicate resource.
- The DataIntegrityViolationException catch handles the race the `existsByUsername` check can't.

## Result

