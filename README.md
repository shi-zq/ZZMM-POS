# ZZMM-POS

A small Java backend for a point-of-sale system. I built it to practice Spring Boot and SQL by implementing staff sign-in, session management, and employee account creation.

**Java 21 · Spring Boot · Spring JDBC · PostgreSQL · Gradle**

## How it works

The [controller](backend/src/main/java/com/pos/backend/auth/AuthController.java) handles HTTP requests and stores the signed-in account in `HttpSession`. The [service](backend/src/main/java/com/pos/backend/auth/AuthService.java) validates usernames and checks that only managers can create employees. The [repository](backend/src/main/java/com/pos/backend/auth/AuthRepository.java) runs parameterized SQL with `JdbcTemplate`.

Two requests can try to create the same username at the same time. A PostgreSQL `UNIQUE` constraint and `INSERT ... ON CONFLICT DO NOTHING` let the database handle that race in one statement. The API returns `201 Created` for a new account and `409 Conflict` for a duplicate.

## API

| Method | Endpoint | Purpose |
| --- | --- | --- |
| POST | `/api/auth/login` | Start a session with an existing username |
| GET | `/api/auth/me` | Get the current account and role |
| POST | `/api/employees` | Create an employee account as a manager |
| POST | `/api/auth/logout` | End the session |

Sign-in uses a username only. Anyone who knows a manager's username can access that role, so this demo is for local use only.

## Run locally

Install JDK 21 and PostgreSQL. Create a PostgreSQL login named `zzmm_pos` and a database of the same name owned by that login. From the project root, run the [setup script](backend/sql/init-auth.sql) to create the account table and seed the `admin` manager account.

```powershell
psql -h localhost -U zzmm_pos -d zzmm_pos -v ON_ERROR_STOP=1 -f backend/sql/init-auth.sql
```

Set `POS_DB_PASSWORD` in your environment or in the Git-ignored file `backend/pos-local.properties` using `POS_DB_PASSWORD=your_database_password`. Then start the API.

```powershell
cd backend
.\gradlew.bat bootRun
```

In a second PowerShell window, sign in and reuse the session to check the manager's role.

```powershell
$api = 'http://localhost:8080/api'
Invoke-RestMethod "$api/auth/login" -Method Post -ContentType 'application/json' -Body '{"username":"admin"}' -SessionVariable pos
Invoke-RestMethod "$api/auth/me" -WebSession $pos
```
