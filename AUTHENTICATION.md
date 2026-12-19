# Staff authentication

The API provides password login and short-lived JWT bearer access tokens for staff. Public tour and enquiry submission operations remain public. The enquiry list and staff administration require authenticated roles.

## Roles

- `ADMIN`: create staff accounts and access admin endpoints.
- `SALES`: read enquiries.
- `ACCOUNTS`: role is available for future payment and accounting endpoints; no accounts operations exist yet.

Only an administrator can create accounts through `POST /api/v1/admin/users`. There is no public registration route.

## Local configuration

Use a MySQL database. The API reads connection settings from `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`. Flyway applies the staff-user migration. On a database that already contains tables but has no Flyway history, Flyway baselines at version 0 so this migration can run; inspect the target database and take a backup before deployment.

Set `JWT_SECRET` to base64-encoded output containing at least 32 random bytes. Set `FRONTEND_ORIGINS` to the exact comma-separated browser origins allowed to call the API. GraphiQL is disabled by default; enable it only in a trusted development environment.

For the first startup only, set `BOOTSTRAP_ADMIN_EMAIL` and `BOOTSTRAP_ADMIN_PASSWORD`. The bootstrap creates an administrator only when the staff table is empty. Remove both bootstrap variables from the runtime environment after the account is created. Store secrets in the deployment secret manager, never in source control.

## API

- `POST /api/v1/auth/login` accepts `email` and `password`; returns a bearer access token, its lifetime, and staff profile.
- `GET /api/v1/auth/me` returns the current staff profile and requires a bearer token.
- `POST /api/v1/admin/users` creates an account and requires the `ADMIN` role. The password in this request is a temporary credential that should be shared securely and changed through a future password-change workflow.

The access token expires after 15 minutes. The initial version does not issue refresh tokens; the UI should keep the token in memory and require a new login after expiry or a full page reload. Do not persist the token in local storage.

## Deployment notes

The checked-in datasource previously included a database password. Rotate that database credential before deployment, configure the replacement through the environment/secret manager, and consider purging the old value from Git history according to your credential-incident process. The migration is MySQL-specific because that is the datasource configured in the API.
