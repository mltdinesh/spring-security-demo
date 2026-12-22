# Step 5: JWT authentication (replacing HTTP Basic)

## Prompt

```
Step 5: Replace HTTP Basic with JWT bearer tokens, using Spring Security's built-in OAuth2 resource
server support (no jjwt library, no hand-written JWT filter).

1. pom.xml: add spring-boot-starter-oauth2-resource-server.

2. application.properties:
   - app.jwt.secret=<a base64-encoded 256-bit dev secret>   (comment: dev only, override with env var APP_JWT_SECRET)
   - app.jwt.expiration-minutes=60
   Bind them with a @ConfigurationProperties record JwtProperties(secret, expirationMinutes).

3. JwtConfig in package security:
   - JwtEncoder: NimbusJwtEncoder with ImmutableSecret from the decoded secret (HS256)
   - JwtDecoder: NimbusJwtDecoder.withSecretKey(...).macAlgorithm(MacAlgorithm.HS256)
   - JwtAuthenticationConverter: authorities from the "roles" claim, authority prefix "" (the claim
     already holds ROLE_USER / ROLE_ADMIN)
   - AuthenticationManager bean built from a DaoAuthenticationProvider
     (DatabaseUserDetailsService + PasswordEncoder)

4. TokenService in package security: createToken(Authentication) builds a JWT with
   iss "securenotes", sub = username, "roles" = authority list, iat, exp (now + expiration).

5. AuthController: add POST /api/auth/login
   - LoginRequest(username, password) with @NotBlank on both
   - authenticate with AuthenticationManager, return 200
     LoginResponse(accessToken, tokenType = "Bearer", expiresIn = seconds)
   - bad credentials -> 401 ProblemDetail (handle BadCredentialsException in GlobalExceptionHandler,
     message "Invalid username or password", same message for unknown user and wrong password)

6. SecurityConfig:
   - remove httpBasic
   - oauth2ResourceServer(jwt with the converter) and use the existing ProblemDetail entry point for it
   - permitAll for POST /api/auth/register and POST /api/auth/login; keep the other rules
   - stay STATELESS; keep CSRF ignored for /api/** and the H2 console
   - ProblemDetailAuthenticationEntryPoint: send "WWW-Authenticate: Bearer" instead of Basic

7. Principal type changes: with JWT the principal is a Jwt, not UserDetails.
   - Replace @AuthenticationPrincipal UserDetails in NoteController and NoteService with
     Authentication (use authentication.getName() for the username).
   - NoteSecurity already uses auth.getName(); check it still works.

8. Tests:
   - Add a test helper that calls POST /api/auth/login and returns "Bearer <token>"; use it in
     NoteControllerTest and AuthControllerTest in place of httpBasic.
   - New tests: login success returns a token, tokenType and expiresIn; wrong password -> 401;
     unknown user -> 401 with the same message; request with a malformed token -> 401;
     request with a token signed with a different secret -> 401;
     an expired token -> 401 (build one with JwtEncoder and exp in the past);
     register then login then create a note -> 201.
   - All existing role and ownership tests must still pass.

9. README.md: replace HTTP Basic with JWT everywhere; add an "Authentication" section with curl
   examples (login, then call /api/notes/my-notes with "Authorization: Bearer <token>");
   tick JWT in step 8.

Then run `.\mvnw.cmd test` and report the results.
```

## Design notes

- Uses Spring's own resource server (`oauth2ResourceServer().jwt()`), which validates the signature and expiry and builds the Authentication for us. This is the approach Spring recommends, and less code than a custom `OncePerRequestFilter` with jjwt.
- HS256 with a shared secret is enough for a single service. With separate auth and resource servers you would switch to RS256 (private key signs, public key verifies).
- Roles go in a `roles` claim, so the server doesn't need a database lookup on every request.
- Tokens can't be revoked before they expire. Keep the lifetime short, and add refresh tokens or a deny list if needed.

## Result

