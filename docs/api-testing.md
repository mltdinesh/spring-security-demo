# Manual API testing (HTTP Basic)

These checks cover the API as of Step 4: CRUD, roles, ownership and registration, using HTTP Basic.
After Step 5 (JWT) the requests will need a Bearer token instead of `-u user:password`.

## Start the app

```
.\mvnw.cmd spring-boot:run
```

Then open a **second** Command Prompt for the requests below. They're written for cmd.
In PowerShell, type `curl.exe` instead of `curl`.

The database is in memory, so data resets every time the app restarts.

## Requests

```
:: Public notes, no login -> 200, 3 notes
curl -i http://localhost:8080/api/notes/public/all

:: My notes without login -> 401 with a JSON error
curl -i http://localhost:8080/api/notes/my-notes

:: My notes as alice -> 200, 3 notes
curl -i -u alice:alice123 http://localhost:8080/api/notes/my-notes

:: Admin list as alice -> 403, as admin -> 200, 6 notes
curl -i -u alice:alice123 http://localhost:8080/api/notes/admin/all
curl -i -u admin:admin123 http://localhost:8080/api/notes/admin/all

:: Create a note as alice -> 201 (note the id in the response)
curl -i -u alice:alice123 -H "Content-Type: application/json" -d "{\"title\":\"Test\",\"content\":\"hello\",\"securityLevel\":\"PRIVATE\"}" http://localhost:8080/api/notes

:: Bob tries to delete it -> 403; alice deletes it -> 204 (replace 7 with the id)
curl -i -u bob:bob123 -X DELETE http://localhost:8080/api/notes/7
curl -i -u alice:alice123 -X DELETE http://localhost:8080/api/notes/7

:: Register -> 201; register the same name again -> 409
curl -i -H "Content-Type: application/json" -d "{\"username\":\"charlie\",\"password\":\"charlie123\"}" http://localhost:8080/api/auth/register

:: The new user can log in -> 200, empty list
curl -i -u charlie:charlie123 http://localhost:8080/api/notes/my-notes
```

## Postman

Send the same requests from Postman, choosing **Basic Auth** on the Authorization tab.
