# Step 3: Align the API with the spec and use method security

Claude Code already built most of the app in Step 2. This step corrects where it differs from the planned design (see README.md).

## Prompt

```
Step 3: Align the existing code with the spec in README.md. Change only what's listed here.

1. Endpoints (all in NoteController; delete AdminNoteController):
   - GET /api/notes/public/all  -> public notes, NO authentication required (rename from /public)
   - GET /api/notes/my-notes    -> current user's notes (rename from /mine)
   - GET /api/notes/admin/all   -> all notes, ADMIN only (moved from /api/admin/notes)
   - GET/PUT/DELETE /api/notes/{id} and POST /api/notes stay as they are.

2. SecurityConfig:
   - permitAll for GET /api/notes/public/** and the H2 console
   - hasRole("ADMIN") for /api/notes/admin/** (remove the /api/admin/** rule)
   - anyRequest().authenticated()
   - Remove formLogin; keep HTTP Basic only, with SessionCreationPolicy.STATELESS
   - Keep CSRF ignored for /api/** and the H2 console, and frame options sameOrigin
   - Add a custom AuthenticationEntryPoint (401) and AccessDeniedHandler (403) that
     return JSON ProblemDetail bodies (application/problem+json), so filter-level
     errors look the same as the GlobalExceptionHandler responses
   - Keep the WWW-Authenticate: Basic header on 401 responses.

3. Method security instead of manual checks:
   - Add @EnableMethodSecurity
   - Create a @Component("noteSecurity") class NoteSecurity with:
       boolean canRead(Long noteId, Authentication auth)    // PUBLIC, owner, or ADMIN
       boolean canModify(Long noteId, Authentication auth)  // owner or ADMIN
     If the note does not exist, return true so the service throws NoteNotFoundException (404, not 403).
   - Annotate the controller (or service) methods:
       GET {id}   -> @PreAuthorize("@noteSecurity.canRead(#id, authentication)")
       PUT {id}   -> @PreAuthorize("@noteSecurity.canModify(#id, authentication)")
       DELETE {id}-> @PreAuthorize("@noteSecurity.canModify(#id, authentication)")
       admin/all  -> @PreAuthorize("hasRole('ADMIN')") as a second layer on top of the URL rule
   - Remove the manual isOwner/isAdmin checks from NoteService.
   - Rule change: an ADMIN CAN now update any note (owner or ADMIN).

4. Tests (NoteControllerTest):
   - Update all paths to the new ones
   - GET /api/notes/public/all with no credentials -> 200 with 3 notes
   - Replace adminCannotUpdateOthersNote with adminCanUpdateOthersNote -> 200
   - GET /api/notes/my-notes with no credentials -> 401 with a JSON body
   - GET /api/notes/admin/all with no credentials -> 401; as alice -> 403 with a JSON body
   - PUT a missing note as alice -> 404
   - Keep all other existing tests passing.

5. README.md: in the endpoints table, change GET /api/notes/{id} access to
   "Logged-in user (private notes: owner or admin)". Tick steps 3 to 6 in the Build steps list.

Then run `.\mvnw.cmd test` and report the results.
```

## Design notes

- Public endpoint is permitAll, matching the original task ("publicly accessible, no authentication required").
- Ownership rules live in one `NoteSecurity` bean used from `@PreAuthorize`, which is the standard Spring Security pattern and easy to explain in an interview.
- Missing notes return 404 rather than 403, so the security check must not hide "not found".
- Stateless HTTP Basic with no form login, because this is a REST API.

## Result

All 25 tests pass (22 controller, 2 repository, 1 context load).

- Endpoints match the spec: `/api/notes/public/all` (permitAll), `/my-notes` (authenticated), `/admin/all` (ADMIN via URL rule and `@PreAuthorize`). AdminNoteController removed.
- `NoteSecurity` bean (`canRead`, `canModify`) used from `@PreAuthorize`; manual checks removed from NoteService. A missing note returns 404, not 403.
- Stateless HTTP Basic, form login removed. `ProblemDetailAuthenticationEntryPoint` (401, keeps `WWW-Authenticate: Basic`) and `ProblemDetailAccessDeniedHandler` (403) return `application/problem+json`.
- New tests: anonymous public list, JSON 401/403 bodies, admin can update others' notes, PUT on a missing note returns 404.
