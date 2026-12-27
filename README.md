# Budget application

## Run the frontend, API, and MySQL with Docker Compose

Clone `budget-api` and `budget-ui` into sibling directories. From the
`budget-api` directory, create a local `.env` file containing:

```dotenv
MYSQL_ROOT_PASSWORD=choose-a-local-root-password
MYSQL_DATABASE=choose-a-database-name
MYSQL_USER=choose-a-database-username
MYSQL_PASSWORD=choose-a-local-database-password
JWT_SECRET_KEY=replace-with-a-generated-base64-key
```

Choose values for `MYSQL_DATABASE` and `MYSQL_USER`; Compose requires both and
uses them to configure MySQL and the API connection.

Generate a 256-bit Base64 JWT key in Windows PowerShell:

```powershell
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$bytes = New-Object byte[] 32
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
$rng.Dispose()
```

Put the generated value in `.env`, then start the full stack:

```powershell
docker compose up --build
```

Open the frontend at `http://localhost:8081`. The API is available at
`http://localhost:8080`; MySQL is available locally on port `3307` by default,
and its data is kept in the named `mysql_data` volume.
The credentials and JWT key are local development settings: do not commit
`.env` or reuse these values for a deployed environment.

To stop the containers while keeping database data, run
`docker compose down`. To remove the database volume as well, run
`docker compose down --volumes`; this permanently deletes the saved local
database contents.

## Annual budget workflow

Only users with the existing `ROLE_ADMINISTRATOR` role can create or approve
annual budgets. New registrations receive the regular user role; administrator
access must be granted by a trusted operator. Self-registration cannot grant
administrator access.

An administrator submits a fiscal year, amount, and source/approval reference to
create a draft. A different administrator must approve it. Regular users see
approved budgets only, and the dashboard uses approved budget records for its
annual budget figure. The current workflow allows one budget record per fiscal
year and does not permit editing an approved record; a formal amendment workflow
would be a separate feature.

## Paginated list endpoints

The existing unpaged endpoints remain available:

- `GET /api/contracts`
- `GET /api/invoices`

Paged endpoints accept zero-based `page`, `size` (capped at 100), and optional
`search` query parameters:

- `GET /api/contracts/paged?page=0&size=10&search=cloud`
- `GET /api/invoices/paged?page=0&size=10&search=cloud`

Each paged response contains `content`, `page`, `size`, `totalElements`,
`totalPages`, `first`, and `last`.

