# Project: securenotes (Spring Security demo)

## Stack

- Java 17+, Spring Boot 3.x, Maven (use the Maven wrapper)
- Spring Web, Spring Data JPA, H2 (in-memory), Spring Security, Validation
- JUnit 5 + spring-security-test

## Environment

- Windows. Use `.\mvnw.cmd` (not `./mvnw`) for Maven commands.

## Conventions

- Base package: com.example.securenotes
- Layers: controller / service / repository / model / dto / security / exception
- Constructor injection only (no field @Autowired)
- Controllers use DTOs, never expose entities directly
- Passwords encoded with BCrypt
- Return proper HTTP status codes (200, 201, 204, 400, 401, 403, 404)

## Workflow

- Work one step at a time; don't add features I haven't asked for
- After each change, run `.\mvnw.cmd test` (or start the app) and report the result
