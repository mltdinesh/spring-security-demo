# Step 1: Project scaffold

## Prompt

```
Create a Spring Boot 3 Maven project in the CURRENT folder (don't create a subfolder).
artifactId: securenotes, package: com.example.securenotes, Java 17.
Dependencies: Web, Data JPA, H2, Security, Validation, spring-security-test.
Configure H2 in-memory (jdbc:h2:mem:securenotes) with the H2 console enabled at /h2-console.
Don't add any business code yet.
Then run `.\mvnw.cmd spring-boot:run` to verify it starts, and tell me the generated default security password from the log.
```

## Result

- pom.xml: Spring Boot 3.5.16, Java 17, artifactId securenotes. Web, Data JPA, Security, Validation; H2 (runtime); spring-boot-starter-test and spring-security-test (test).
- Maven wrapper (mvnw, mvnw.cmd, .mvn/wrapper/) set to Maven 3.9.16.
- SecurenotesApplication.java
- application.properties: in-memory H2 at jdbc:h2:mem:securenotes (user sa, empty password), console at /h2-console.
- SecurenotesApplicationTests.java: context-loads test.
- .gitignore

## Notes

