# Architecture and modernization plan

Answers the first execution request of `.ai/modernization-20261223.md`. Finding IDs such as R1 or S1 refer to `.ai/assessment-report-20261223.md`. Schema details are in [database.md](database.md).

## 1. Package structure

One Spring Boot application, one PostgreSQL database, packages by feature. Packages appear when they get their first class; nothing is created empty.

```text
com.eventosfisi
├── EventosFisiApplication
├── foundation
│   ├── security      SecurityConfig: public paths, login, logout, roles; current session
│   └── web           API error format
├── speaker           done
│   ├── api           REST controller
│   ├── application   registration, credential generation, account lookup for login, file rules
│   └── infrastructure   JdbcClient repository, SFTP file storage
├── attendee          done, same shape
└── conference        done: controller, repository and one record per list
```

Differences from the brief's sketch, all for simplicity:

- **No `domain` package until a rule needs one.** The rules so far are field limits, declared on the registration records, and code generation, which belongs in SQL to be safe under concurrency.
- **`conference` stays flat.** It is two read-only queries; four sub-packages would hold one class each.
- **No `foundation/config` or `foundation/exception`** until something belongs there.

Features do not call each other's repositories. The conference list reads speaker names through its own SQL join, as the original does.

## 2. Main decisions

| Decision | Reason and trade-off |
|---|---|
| The original application is removed | All six capabilities were checked in the new one first. Its source stays in the Git history: commit `8361bb1` and earlier. Its MySQL schema stays in `db/`. |
| Executable JAR with embedded Tomcat | One command to run. A WAR would only help if an external server were required. |
| Repositories are concrete classes using `JdbcClient` | Each would have a single implementation. Services receive them by constructor, so Dependency Inversion can still be introduced where a real boundary appears. |
| Speaker files behind the interface `SpeakerFileStorage` | Here there is a real boundary: another server and a client library. The speaker rules own the interface, and only `SftpSpeakerFileStorage` knows about SFTP. |
| JSch as the SFTP client | One JAR without dependencies. Spring Integration would bring a messaging framework for three operations. |
| Hash routes in the SPA (`#/…`) | The server needs no fallback rule for deep links. The cost is a `#` in addresses. |
| Bootstrap 5.3.8 as a WebJar | Version pinned in Maven, served locally, no Node tooling and no CDN. The version also appears in `index.html`; a test fails if the two differ. |
| Health through Spring Boot Actuator | `/actuator/health` already checks the database, so there is no controller to write. |
| Everything is denied unless listed in `SecurityConfig` | A new endpoint cannot be public by accident, which is how the original upload became anonymous (S1). |
| Content Security Policy limited to the application's own files | Second line of defence for the unescaped output in S5. Inline scripts and styles do not work, by design. |
| Database credentials are not in the application | In development they come from `compose.yaml`, whose container runs independently of the application; elsewhere from environment variables. The JAR has no default password (D2). |
| Code and identifiers in English, screens in Spanish | The users are the same. Seeded attendee types keep their Spanish text for the same reason. |

### Security model

- Server-side session with roles `SPEAKER` and `ATTENDEE`. No JWT.
- Speakers and attendees are separate accounts, so each has its own login address and filter chain. One browser session holds one of them at a time, and a login is refused until that session ends.
- All tabs of a browser share the session, so logging out in one ends it in all, and the others update themselves (`js/session.js`). Different browsers have independent sessions, also for the same account.
- The pages show each kind of user only their own options, and both logins to anonymous visitors. That is presentation: `SecurityConfig` decides who can call each endpoint.
- Spring Security handles login and logout, so there is no controller for them.
- Sessions end after 30 minutes without activity.
- CSRF: the token arrives in the `XSRF-TOKEN` cookie, and `js/api.js` returns it in the `X-XSRF-TOKEN` header. Logging out deletes the cookie, so `api.js` gets a new one when it is missing.
- The application listens on `127.0.0.1`, and a proxy on the same computer adds HTTPS for other devices. Tomcat believes that proxy's `X-Forwarded-Proto` header, so cookies are `Secure` over HTTPS and still work on `http://localhost`. It only accepts the header from private addresses.
- Only wrong credentials answer 401. A database failure answers 500, so the two are no longer confused (R7).
- Passwords use Spring's delegating encoder. Imported plain-text passwords are stored as `{noop}…` and re-hashed on the first successful login, so nobody loses an account.

### Speaker rules

- The code is 8 random letters taken from the first names, as in the original. If that name has no free codes left, it becomes random text. It is unique and accepted in any case.
- The password is 8 random characters, no longer taken from the surname (S2). It is shown once, and its case matters.
- DNI, first names, paternal surname, birth date and sex are required. The original crashed without a surname.
- Any past birth date is accepted. The original list ran from 1970 to 1990 and skipped 1984.

`SpeakerRegistration` is both the request body and the service input. Two identical 14-field records would add nothing; split them if they ever differ.

### Speaker files

- One file per speaker, up to 512 KB: PDF, PPT, PPTX, DOC or DOCX. A new upload replaces the previous file and deletes it; the original left it on disk.
- The type is checked by extension and by the first bytes of the content. Any ZIP file renamed to `.docx` or `.pptx` still passes, which is acceptable while the server never opens the files.
- Files are stored on an SFTP server, in its own container and volume, under generated names (S1), so speakers no longer overwrite each other's. Nothing is kept on the disk of the application.
- A speaker downloads their own file through the application, always as an attachment. The original had no download.
- When the SFTP server fails, the answer is 503 after at most 5 seconds without a connection, and the previous file stays.
- Each operation opens its own connection. Use a pool if uploads become frequent.
- The application does not check the key of the SFTP server. That is acceptable on `localhost` or a private Docker network, and must change before using a server across any other network.
- The new file is written first, then the database, then the old file is deleted. A failure can leave an unused file behind, but never a reference to a missing one.
- Organizers find a file through `speaker.stored_file_name`.

### Attendee rules

- The code is the highest one plus one, starting at 1. The database calculates it while inserting, and a registration that loses a race tries again, so codes are unique and consecutive (R2).
- An attendee can also have a username, accepted at login in place of the code and in any case. Registration does not ask for it, so for now only the sample data has them.
- DNI, first names, paternal surname, password, birth date, sex and type are required. The original stored blanks, and even accepted a blank password.
- The attendee chooses the password: up to 20 characters as before, and now at least 8. Imported shorter ones keep working.
- The birth date must exist, be in the past and not be before 1930 (R1).
- The email is one field and is stored with its `@`. Imported ones may lack it.

The legacy result codes are replaced by HTTP errors that name the field:

| Legacy code | Meaning | Now |
|---|---|---|
| 0 | Registered | 201 with the code |
| 1, 2, 3 | Password, email, or both | 400 with `errors.password`, `errors.email` |
| 100 (added) | Date | 400, with `errors.birthDate` when the date exists but is not accepted |
| 7 | Insert failed | 409 if the DNI exists, 400 for an unknown type |

### Conferences and upcoming events

- The landing page shows every conference from today on as a card, to anyone: title, description, date, time and place. "Today" is the date in Lima. All cards share one placeholder image.
- Only signed-in attendees see the complete list, with the speakers and also past or undated conferences, as in the original. Its rows were compared with the legacy query on MySQL 5.7.
- Both are ordered by date and time, and undated conferences come last; the original had no defined order. Missing values are blank instead of "null".
- There is still no screen to create conferences or rooms; see [database.md](database.md#adding-conferences).
- The "Inscribirme" button was not migrated: it led to an "under construction" page.

## 3. What happened to the legacy components

Little was copied directly, because the defects were in the control flow. The SQL and the rules are what carried over.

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
| Ten unused entities, Flash files, `Eventos.jsp`, `FacebookCallbackServlet` | **Discard**: unused or unfinished |

## 4. Plan

Each phase is a separate reviewable change and starts with failing tests. The order of the brief is kept: Phase 2 needs the speaker session, and Phase 4 needs the attendee login, because the original shows conferences only after signing in.

| Phase | Delivers | Main risks | Done when |
|---|---|---|---|
| 0. Baseline (done) | Build, schema, test setup, security defaults, SPA shell | Few: no feature is migrated | Tests pass and the page shows the service status |
| 1. Speakers (done) | Register, log in, session, log out | Accounts that relied on case-insensitive passwords | R4, R6, S2, S3 covered by tests |
| 2. Files (done) | Authenticated upload | Existing files need moving to the new folder | S1, size limit and replacement covered |
| 3. Attendees (done) | Register, log in | Code generation under concurrency | R1, R2 and every legacy result code covered |
| 4. Conferences (done) | List for signed-in attendees | Dates and times were free text | Same rows as the legacy query |
| 5. Clean-up (done) | Original application removed, names and docs reviewed | Losing the reference too early | All six capabilities checked end to end |

## 5. Assumptions and open decisions

| Topic | Current state | Decide by |
|---|---|---|
| Real data to import from MySQL | None known; steps are in [database.md](database.md) | Before go-live |
| Payment accounts: in the schema, never used | Table kept, no code | When payments are needed, or drop it in a new migration |
| Facebook login | Not migrated; it never reached the server | If it is ever wanted |

## 6. Endpoints

| Method and path | Access | Purpose |
|---|---|---|
| `GET /actuator/health` | Public | `{"status":"UP"}`; status 503 when the database is unreachable |
| `GET /`, `/css/**`, `/js/**`, `/img/**`, `/webjars/**` | Public | The SPA |
| `GET /api/session` | Public | `role`: `SPEAKER`, `ATTENDEE` or null |
| `POST /api/speakers` | Public | Register. JSON body; 201 with `code` and `password`, 400 with `errors` per field, 409 if the DNI exists |
| `POST /api/speakers/login` | Public | Form fields `username` (the code) and `password`; 204, 401, or 409 if the browser already has a session of either kind |
| `GET /api/speakers/me` | Speaker | `code`, `firstNames`, `paternalSurname`, `fileName` |
| `PUT /api/speakers/me/file` | Speaker | Multipart part `file`; 204, 400 with the reason in `detail`, or 413 above 1 MB |
| `GET /api/speakers/me/file` | Speaker | The speaker's own file as an attachment; 404 if there is none |
| `GET /api/attendees/types` | Public | List of `id` and `description` |
| `POST /api/attendees` | Public | Register. JSON body; 201 with `code`, errors as for speakers |
| `POST /api/attendees/login` | Public | As for speakers; `username` is the code or the username |
| `GET /api/attendees/me` | Attendee | `code`, `firstNames`, `paternalSurname` |
| `GET /api/conferences/upcoming` | Public | List of `title`, `description`, `date`, `startTime`, `endTime`, `location` |
| `GET /api/conferences` | Attendee | List of `title`, `location`, `speaker`, `date`, `day`, `startTime`, `endTime` |
| `POST /api/logout` | Public | 204, also without a session |
| Anything else | 401 without a session, 403 with the wrong role | |

Both file endpoints answer 503 when the SFTP server is not available. Every `POST` and `PUT` needs the CSRF header, or answers 403. Errors with a body use problem details (RFC 9457).
