# Architecture and modernization plan

Answers the first execution request of `.ai/modernization-20261223.md`. Finding IDs such as R1 or S1 refer to `.ai/assessment-report-20261223.md`. Schema details are in [database.md](database.md).

## 1. Package structure

One Spring Boot application, one PostgreSQL database, packages by feature. Packages appear when they get their first class; nothing is created empty.

```text
com.eventosfisi
├── EventosFisiApplication
├── foundation
│   ├── security      SecurityConfig (Phase 0); login and roles (Phase 1)
│   └── web           API error format (Phase 1, with the first endpoint that can fail)
├── speaker           Phases 1 and 2
│   ├── api           REST controllers, request and response records
│   ├── application   registration, credential generation, file upload
│   └── infrastructure   JdbcClient repository, file storage
├── attendee          Phase 3, same shape
└── conference        Phase 4: controller, repository and one record
```

Differences from the brief's sketch, all for simplicity:

- **No `domain` package until a rule needs one.** The attendee registration rules (Phase 3) are the likely first case. Speakers and conferences are plain data.
- **`conference` stays flat.** It is one read-only query; four sub-packages would hold one class each.
- **No `foundation/config` or `foundation/exception`** until something belongs there.

Features do not call each other's repositories. The conference list reads speaker names through its own SQL join, as the original does.

## 2. Main decisions

| Decision | Reason and trade-off |
|---|---|
| The original application moves to `legacy/`, with its own `pom.xml` | It uses `javax.servlet` and cannot compile next to Spring Boot 4. In its own folder it still builds and runs for comparison. `git mv` keeps the history. |
| Executable JAR with embedded Tomcat | One command to run. A WAR would only help if an external server were required. |
| Repositories are concrete classes using `JdbcClient` | Each would have a single implementation. Services receive them by constructor, so Dependency Inversion can still be introduced where a real boundary appears. File storage in Phase 2 is the first candidate. |
| Hash routes in the SPA (`#/…`) | The server needs no fallback rule for deep links. The cost is a `#` in addresses. |
| Bootstrap 5.3.8 as a WebJar | Version pinned in Maven, served locally, no Node tooling and no CDN. The version also appears in `index.html`; a test fails if the two differ. |
| Health through Spring Boot Actuator | `/actuator/health` already checks the database, so there is no controller to write. |
| Everything is denied unless listed in `SecurityConfig` | A new endpoint cannot be public by accident, which is how the original upload became anonymous (S1). |
| Content Security Policy limited to the application's own files | Second line of defence for the unescaped output in S5. Inline scripts and styles do not work, by design. |
| Database credentials are not in the application | In development they come from `compose.yaml`; elsewhere from environment variables. The JAR has no default password (D2). |
| Code and identifiers in English, screens in Spanish | The users are the same. Seeded attendee types keep their Spanish text for the same reason. |

### Security model (Phase 1 onwards)

- Server-side session with roles `SPEAKER` and `ATTENDEE`. No JWT.
- CSRF protection is already active. The SPA token exchange arrives with the first `POST`.
- Passwords use Spring's delegating encoder. Imported plain-text passwords are stored as `{noop}…` and re-hashed on the first successful login, so nobody loses an account.

## 3. What happens to the legacy components

Little is copied directly, because the defects are in the control flow. The SQL and the rules are what carry over.

| Legacy component | Outcome |
|---|---|
| Speaker SQL (`Conexion`), attendee SQL (`DAasistente`), conference join (`DAConferenciaProgramada`) | **Migrate** the statements to repositories, with English names |
| Rules in `BLAsistente` (password length, email, year 1930) | **Migrate** as tests first; rewrite the date check (R1) with `LocalDate` |
| `ControlInsercionPonente` | **Rewrite**: blank names hang it (R4), passwords are guessable (S2) |
| `ControlPonentes`, `LogoutServlet` | **Replace** with Spring Security |
| `UploadFichero` | **Rewrite**: no login check, path traversal (S1). Keep the 512 KB limit and one file per speaker |
| Attendee code in `Registro.jsp` and `ultCodigo` | **Rewrite** as a numeric, concurrency-safe calculation (R2) |
| JSPs, HTML forms, framesets | **Rewrite** as SPA views; keep fields, options and Spanish texts |
| `Asistente`, `Ponente`, `Tipo_Asistente` | **Replace** with records per use case |
| `DAGeneral`, `EventosFISIUtils`, log4j setup | **Discard**: covered by Spring Boot |
| Ten unused entities, Flash files, `Eventos.jsp`, `FacebookCallbackServlet` | **Discard** in Phase 5, unless you decide otherwise |

## 4. Plan

Each phase is a separate reviewable change and starts with failing tests. The order of the brief is kept: Phase 2 needs the speaker session, and Phase 4 needs the attendee login, because the original shows conferences only after signing in.

| Phase | Delivers | Main risks | Done when |
|---|---|---|---|
| 0. Baseline | Build, schema, test setup, security defaults, SPA shell | Few: no feature is migrated | Tests pass and the page shows the service status |
| 1. Speakers | Register, log in, session, log out | Accounts that relied on case-insensitive passwords | R4, R6, S2, S3 covered by tests |
| 2. Files | Authenticated upload | Existing files need moving to the new folder | S1, size limit and replacement covered |
| 3. Attendees | Register, log in | Code generation under concurrency | R1, R2 and every legacy result code covered |
| 4. Conferences | List for signed-in attendees | Dates and times are free text | Same rows as the legacy query |
| 5. Clean-up | Remove `legacy/`, review names and docs | Losing the reference too early | All six capabilities checked end to end |

## 5. Assumptions and open decisions

The assumption is what will be built unless you say otherwise.

| Topic | Assumption | Needed by |
|---|---|---|
| Session length: the code says 2 minutes, its comment says 30 | 30 minutes | Phase 1 |
| Password case: the original ignored it | Case matters for passwords, not for speaker codes. Hashing makes ignoring it impractical | Phase 1 |
| Accepted upload types: the original took any file | Needs your list; suggested: PDF, PPT/PPTX, DOC/DOCX | Phase 2 |
| Attendee email saved without `@` | New registrations store a valid address; old rows are left alone | Phase 3 |
| Real data to import from MySQL | None known; steps are in [database.md](database.md) | Before go-live |
| Payment accounts: in the schema, never used | Table kept, no code | Phase 5 |
| Facebook login | Not migrated; it never reached the server | Phase 5 |

## 6. Endpoints

| Method and path | Access | Purpose |
|---|---|---|
| `GET /actuator/health` | Public | `{"status":"UP"}`; status 503 when the database is unreachable |
| `GET /`, `/css/**`, `/js/**`, `/webjars/**` | Public | The SPA |
| Anything else | 401 without a session | |
