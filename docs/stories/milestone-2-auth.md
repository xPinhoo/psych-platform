# Milestone 2: Authentication and roles

Goal: users log in with email and password, and the API and UI only show each role what it
is allowed to see.

## Design decisions (agreed before coding)

| Topic | Decision | Why |
|---|---|---|
| Session model | Stateless **JWT** access token (signed with HMAC-SHA256), sent as `Authorization: Bearer <token>` | Standard for a REST API used by a separate frontend. No server-side session store to scale. |
| Library | `spring-boot-starter-security` + `spring-boot-starter-oauth2-resource-server` (Nimbus `JwtEncoder` / `JwtDecoder`) | Built into Spring and used widely in real projects. No third-party JWT library needed. |
| Passwords | BCrypt via `PasswordEncoder` | Slow hash with a salt. Never store or log plain passwords. |
| Roles | `ADMIN`, `PSYCHOLOGIST`, `PATIENT`, stored on the user and put in the token as a `role` claim | Simple role-based access control (RBAC). Finer permissions can come later. |
| Token lifetime | 1 hour, no refresh token yet | Keeps the scope small. Refresh tokens are a stretch goal. |
| Secret | Read from the `JWT_SECRET` env var, with a dev-only default in `application.yml` | Secrets never go in git for real environments. |

---

## Story 2.1: Psychologist logs in (backend), done

**As a** psychologist
**I want to** log in with my email and password
**So that** I can access my private area.

Acceptance criteria:
- [x] A Flyway migration `V3` creates an `app_user` table: `id`, `email` (unique, not null),
      `password_hash`, `role`, `psychologist_id` (nullable FK to `psychologist`), `created_at`.
- [x] A dev seed user exists for Ana Ribeiro with role `PSYCHOLOGIST` (BCrypt hash in the migration).
- [x] `POST /api/v1/auth/login` with `{ "email", "password" }`:
  - valid → `200` with `{ "accessToken": "...", "expiresAt": "..." }`
  - wrong password or unknown email → `401` problem+json with the **same message** for both cases
    (so the API doesn't reveal which emails exist)
  - missing or blank fields → `400`
- [x] `GET /api/v1/auth/me` with a valid token → `200` with `{ id, email, role }`; with no token → `401`.
- [x] Public endpoints still work without a token: `GET /api/v1/psychologists/**`, `/actuator/health`.
- [x] Tests: unit test for the login service (good password, bad password, unknown email) and
      MockMvc tests for the two endpoints.

## Story 2.2: Lock down the API by role, done

**As the** clinic
**I want** every non-public endpoint to require the right role
**So that** patients can never reach psychologist-only data.

Acceptance criteria:
- [x] Default rule: any request not explicitly public needs authentication.
- [x] Method security enabled (`@EnableMethodSecurity`), with `@PreAuthorize("hasRole('PSYCHOLOGIST')")`
      used on at least one new placeholder endpoint, e.g. `GET /api/v1/psychologist/dashboard`.
- [x] A user with the wrong role gets `403`; a request without a token gets `401`. Both return problem+json.
- [x] MockMvc tests cover 200, 401 and 403 for that endpoint.

## Story 2.3: New patient signs up, done

**As a** new patient
**I want to** create an account
**So that** I can book my first appointment online.

Acceptance criteria:
- [x] `POST /api/v1/auth/register` with `{ fullName, email, password }` creates a `PATIENT` user.
- [x] Validation: valid email format, password at least 10 characters → `400` with field errors otherwise.
- [x] Email already used → `409 Conflict`.
- [x] A `patient` table (V4) holds patient details; `app_user.patient_id` links to it.
- [x] Tests for success, validation error and duplicate email.

## Story 2.4: Log in from the Angular app, done

**As a** user
**I want** a login page that keeps me logged in while I use the app
**So that** I don't have to deal with tokens.

Acceptance criteria:
- [x] `/login` page with a reactive form (email, password), validation messages and a server error message.
- [x] An `AuthService` stores the token and exposes the current user as a **signal**.
- [x] A functional **HTTP interceptor** adds the `Authorization` header to `/api` calls.
- [x] A functional **route guard** sends logged-out users to `/login`.
- [x] A `401` response from the API logs the user out and sends them to `/login`.
- [x] The header shows the logged-in user's email and a "Log out" button.
- [x] Specs for the interceptor, the guard and the login component.

## Story 2.5: Separate areas per role (frontend), done

**As a** psychologist or patient
**I want to** land on my own area after logging in
**So that** I only see what's relevant to me.

Acceptance criteria:
- [x] Routes `/psychologist/**`, `/patient/**` and `/admin/**`, each protected by a guard that checks the role
      (the admin area is an empty placeholder until story 2.6).
- [x] After login, the user is redirected to the area for their role.
- [x] A user who opens the other role's URL is redirected to their own area.
- [x] A `/register` page for new patients (uses story 2.3).

## Story 2.6: Clinic admin adds psychologists, done

**As a** clinic admin
**I want to** create accounts for the clinic's psychologists
**So that** psychologists never sign up through the public patient registration.

Acceptance criteria:
- [x] A seeded dev admin account (`admin@clinic.test`, role `ADMIN`) via a Flyway migration.
- [x] `POST /api/v1/admin/psychologists` (ADMIN only) with `{ fullName, specialty, bio, email, password }`
      creates the psychologist profile and its PSYCHOLOGIST login in one transaction → `201`.
- [x] Same validation and `409` rules as patient registration; non-admins get `403`.
- [x] The new psychologist appears in the public team list and can log in.
- [x] Angular admin area: a list of psychologists and an "Add psychologist" form with field errors.
- [x] Tests for the endpoint (201/400/403/409) and the admin form.

Design note: public registration (`/auth/register`) always creates a PATIENT and the request has no
`role` field, so it can never be used to create staff accounts (avoids "mass assignment").

---

## Stretch goals (optional)

- Refresh tokens with rotation
- Rate limiting on `/auth/login` to slow down brute-force attempts
- Account lockout after N failed attempts
- Swap H2 for **Testcontainers** in the backend tests now that Docker is installed
