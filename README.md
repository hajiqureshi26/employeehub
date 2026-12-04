# EmployeeHub

EmployeeHub is an employee and department management application with an independent React client and Spring Boot REST API. The database is an externally managed MySQL 8 schema named `employeehub`; Flyway manages application tables inside that schema. This repository contains application source and local development instructions only.

## Technology and structure

- **Frontend:** React 18, Vite 8, JavaScript, Tailwind CSS, Axios, React Router 7, Recharts, Lucide React
- **Backend:** Java 21, Spring Boot 3.5, Spring Web, Spring Security, Spring Data JPA, Hibernate, Bean Validation, Actuator
- **Database:** MySQL 8, Flyway, HikariCP
- **API docs:** Springdoc OpenAPI and Swagger UI

```text
frontend/                 React app, API client, tests and Vite configuration
backend/                  Spring Boot app, Gradle build and Gradle Wrapper
  src/main/java/           API, DTO, service, repository, domain and config layers
  src/main/resources/      application.yml and Flyway migrations
  src/test/                H2-backed service, API and security tests
```

## Prerequisites

- Java 21 JDK
- Node.js 20.19+ or 22.12+ and npm
- Access credentials and network access to an already existing MySQL 8 database/schema named `employeehub`

Check the installed runtimes with `java -version`, `node --version`, and `npm --version`. Gradle does not need to be installed separately; the checked-in wrapper downloads Gradle 8.10.2 on first use. Do not create a database server as part of this application setup. The backend tests use H2 and do not need MySQL access.

## Database connection

The application connects to a database that already exists. Set `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` using the connection details supplied by the database owner. For a managed MySQL endpoint, the JDBC URL format is:

```text
jdbc:mysql://<existing-mysql-endpoint>:3306/employeehub
```

Use the TLS options and trust configuration required by the database owner. Never put credentials in the JDBC URL or commit them. Flyway creates the application tables on first startup and applies later migrations. Hibernate uses `ddl-auto: validate`; it checks that the tables match the entities and does not modify/drop data. If Flyway finds an existing schema history, it applies only pending migrations.

`backend/.env.example` contains placeholders. Spring Boot does not load `.env` files automatically; set variables in the shell or IDE run configuration. Never enable seed data against a production/shared database.

## Configure and run on Windows PowerShell

Open PowerShell at the project root. Supply database access details from the database owner and generate a new JWT key for this shell session. The cryptography calls below work with Windows PowerShell and PowerShell 7:

```powershell
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$keyBytes = New-Object byte[] 32
$rng.GetBytes($keyBytes)
$env:JWT_SECRET = [Convert]::ToBase64String($keyBytes)
$rng.Dispose()

$env:DB_URL = 'jdbc:mysql://<existing-mysql-endpoint>:3306/employeehub'
$env:DB_USERNAME = 'your-database-username'
$env:DB_PASSWORD = 'your-database-password'
$env:APP_CORS_ALLOWED_ORIGINS = 'http://localhost:5173'
```

Optional development seeding is disabled by default. Enable it only against a throwaway development schema. It creates a BCrypt-hashed Admin, sample departments and employees when the corresponding tables are empty. To also create an Employee login linked to the sample Avery Shah employee, set:

```powershell
$env:APP_SEED_ENABLED = 'true'
$env:APP_SEED_ADMIN_EMAIL = 'admin@employeehub.local'
$env:APP_SEED_ADMIN_PASSWORD = 'choose-a-local-admin-password'
$env:APP_SEED_EMPLOYEE_EMAIL = 'avery.shah@example.local'
$env:APP_SEED_EMPLOYEE_PASSWORD = 'choose-a-local-employee-password'
```

Both seed passwords must be at least 12 characters. No plaintext password is stored. Seeding does not overwrite existing users or sample rows.

Start the backend in one PowerShell window:

```powershell
Set-Location .\backend
.\gradlew.bat bootRun
```

Start the frontend in a second window:

```powershell
Set-Location .\frontend
npm install
npm run dev
```

Open http://localhost:5173. Use the configured seed account if development seeding is enabled. Otherwise, use an account already provisioned by the application's account-management process.

## Linux shell

Set `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, and `APP_CORS_ALLOWED_ORIGINS` to the externally supplied values, and generate a JWT key:

```sh
export JWT_SECRET="$(openssl rand -base64 32)"
export DB_URL='jdbc:mysql://<existing-mysql-endpoint>:3306/employeehub'
export DB_USERNAME='your-database-username'
export DB_PASSWORD='your-database-password'
export APP_CORS_ALLOWED_ORIGINS='http://localhost:5173'
```

Run the backend:

```sh
cd backend
chmod +x gradlew   # only if the executable bit was not preserved when copying files
./gradlew bootRun
```

In a second terminal:

```sh
cd frontend
npm install
npm run dev
```

## Build and test

From `backend/`:

Windows PowerShell:

```powershell
.\gradlew.bat clean test
.\gradlew.bat build
```

Linux:

```sh
./gradlew clean test
./gradlew build
```

The backend tests use isolated H2 in-memory databases in MySQL compatibility mode. They run the Flyway migrations and cover JWT secret validation, employee service CRUD, login, HTTP CRUD/validation, dashboard data, self-profile, and authorization. H2 checks do not replace verification against the externally managed MySQL server.

From `frontend/`:

```sh
npm install
npm test
npm run build
npm run preview
```

`npm run preview` serves the last production build locally. `VITE_API_BASE_URL` sets the API base URL; the default is `http://localhost:8080/api`.

## Authentication and permissions

`POST /api/auth/login` accepts `{ "email": "...", "password": "..." }` and returns a signed JWT. Send it as `Authorization: Bearer <token>`. `GET /api/auth/me` returns the authenticated account's email, role, and—when linked—only that account's own employee profile. Employee-role accounts cannot list, read by ID, create, update, or delete employee records. Admin-only employee-list and detail APIs are also enforced by Spring Security, regardless of frontend state. Employee dashboard responses omit the recent employee records.

Development Admin and Employee accounts can be seeded using the environment variables above. Employee seeding associates the account with the employee row so `/api/auth/me` can return the own-profile details. Without seeding, an administrator must be provided by the account provisioning process; there is no public signup endpoint.

## API routes

All API routes are under `/api`.

| Method and path | Access | Description |
|---|---|---|
| `POST /api/auth/login` | Public | Login and return JWT |
| `GET /api/auth/me` | Authenticated | Account and own profile |
| `GET /api/employees` | Admin | Search, filter, sort, paginate |
| `GET /api/employees/{id}` | Admin | Employee details |
| `POST`, `PUT`, `DELETE /api/employees[/{id}]` | Admin | Employee CRUD |
| `GET /api/departments`, `GET /api/departments/{id}` | Authenticated | Department list and details/counts |
| `POST`, `PUT`, `DELETE /api/departments[/{id}]` | Admin | Department CRUD |
| `GET /api/dashboard/stats` | Authenticated | Dashboard totals and (Admin only) recent employees |
| `GET /api/dashboard/department-distribution` | Authenticated | Counts by department |
| `GET /api/dashboard/status-distribution` | Authenticated | Counts by employment status |
| `GET /actuator/health` | Public | Application health |

Employee listing accepts `page`, `size`, `sort`, `search`, `departmentId`, and `status`. Pages start at zero; page size is capped at 100. Deleting a department with employees returns HTTP 409. Validation and application errors use a structured JSON error response.

Swagger UI: http://localhost:8080/swagger-ui.html. OpenAPI JSON: http://localhost:8080/v3/api-docs.

## Configuration reference

| Variable | Purpose |
|---|---|
| `DB_URL` | JDBC URL for the existing MySQL schema |
| `DB_USERNAME`, `DB_PASSWORD` | Database credentials |
| `DB_POOL_SIZE` | Hikari maximum pool size (default `10`) |
| `JWT_SECRET` | Required Base64 random secret, at least 32 decoded bytes |
| `JWT_EXPIRATION_MS` | JWT lifetime (default `3600000`) |
| `APP_CORS_ALLOWED_ORIGINS` | Allowed browser origins, comma-separated |
| `APP_SEED_ENABLED` | Development-only seed switch (default `false`) |
| `APP_SEED_ADMIN_EMAIL`, `APP_SEED_ADMIN_PASSWORD` | Seed Admin credentials |
| `APP_SEED_EMPLOYEE_EMAIL`, `APP_SEED_EMPLOYEE_PASSWORD` | Optional seed Employee credentials |
| `VITE_API_BASE_URL` | Frontend API base URL |

The backend validates `JWT_SECRET` at startup. Missing, malformed Base64, or shorter-than-32-byte secrets fail fast with an actionable message; generate a new value using the commands above. No production secret or database credential is included in this repository.

## Troubleshooting

- **Database connection fails:** verify the existing endpoint, schema name, credentials, network access, and TLS settings with the database owner. This project does not create or configure a database server.
- **Flyway or Hibernate validation fails:** inspect the migration history and schema. Do not manually drop/alter shared data to work around a migration error.
- **JWT startup error:** set a valid Base64 `JWT_SECRET` in the same terminal that starts the backend.
- **CORS error:** set `APP_CORS_ALLOWED_ORIGINS` to the exact frontend origin, including scheme and port, then restart the backend.
- **Linux wrapper permission error:** run `chmod +x gradlew` and retry `./gradlew ...`.
- **Frontend cannot reach API:** check backend availability and `VITE_API_BASE_URL`; restart Vite after changing frontend environment variables.
- **Login fails:** seed only in an isolated development schema or use an already provisioned account. The app has no public signup flow.

Environment examples: `backend/.env.example` and `frontend/.env.example`. Do not commit local environment files, passwords, tokens, or database endpoints containing credentials.
