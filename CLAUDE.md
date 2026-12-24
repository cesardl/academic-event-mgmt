# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

A 2006 university project (academic event management) being modernized phase by phase, following `.ai/modernization-20261223.md`. Two applications live here:

- **The new one** (root `pom.xml`, `src/`): Java 21, Spring Boot 4.2, PostgreSQL 18, vanilla JavaScript SPA.
- **The original** (`legacy/`): Servlet/JSP and MySQL. Reference only: do not fix or refactor it. It is removed in Phase 5.

`docs/architecture.md` has the package structure, decisions, plan and open questions; `docs/database.md` has the MySQL to PostgreSQL mapping. `.ai/assessment-report-20261223.md` explains the finding IDs (R1, S1...) and lists legacy behaviour that must not change. Its Java paths are now under `legacy/`.

## Commands

Docker must be running for both `test` and `spring-boot:run`.

```bash
mvn spring-boot:run       # http://localhost:8080, starts PostgreSQL from compose.yaml
mvn test                  # Testcontainers, independent of compose.yaml
mvn test -Dtest=DatabaseSchemaTest#attendeeTypeMustExist
mvn package               # target/eventos-fisi.jar
```

There is no linter.

## Conventions for the new application

- TDD: write the failing test first. Integration tests use `@IntegrationTest` (whole application, real PostgreSQL, rolled back after each test). No H2.
- Code, comments, database names and docs in English; text shown to users in Spanish.
- SQL through `JdbcClient`, no JPA. Schema changes go in a new Flyway migration.
- `SecurityConfig` denies every path it does not list, so new public endpoints and static folders must be added there.
- No Node tooling. The CSP blocks inline scripts and styles, and views must insert data with `textContent`.
- The Bootstrap version appears in both `pom.xml` and `static/index.html`; a test checks that they agree.
- Login and logout are Spring Security filters configured in `SecurityConfig`, not controllers. Speakers and attendees are separate accounts with one filter chain each: `/api/attendees/**` has its own, and the main chain covers everything else. `SpeakerLoginService` and `AttendeeLoginService` supply the accounts, and re-hash imported `{noop}` passwords on login.
- In tests use `com.eventosfisi.Csrf.csrf()`, not the one from Spring Security, which alters the application context that all tests share.
- SPA: a view is a function that fills an element, registered in `js/app.js`. All requests go through `js/api.js` (it adds the CSRF header), forms through `js/form.js`, and pages that need a session through `js/session.js`.
- Speaker files live outside the database, in `eventosfisi.upload-dir` (`uploads/` in development, `target/test-uploads` in tests). Never build a path from a client file name.
- Validation messages reach users, so the locale is fixed to Spanish.
- Speaker codes ignore case: look them up with `lower(code)`.

# Legacy application

```bash
mvn -f legacy/pom.xml package -DskipTests
mvn -f legacy/pom.xml tomcat7:run     # http://localhost:8080/EVENTOS_FISI (login needs a DB)
```

Plain `mvn test` crashes there on JDK 14 and 21 (Surefire 2.20.1). On JDK 21:

```bash
mvn -f legacy/pom.xml test-compile org.apache.maven.plugins:maven-surefire-plugin:3.2.5:test "-DargLine=--add-opens=java.base/java.lang=ALL-UNNAMED"
```

Its tests need MySQL 5.x (the driver cannot connect to 8.0) on `localhost:3306`, user `travis`, empty password, loaded with `db/eventos_fisi_schema.sql`, which starts with `DROP SCHEMA`. That schema was reverse-engineered from the queries, so it is a reconstruction, not an authority. `ControlPonentesTest.processRequestExistsPonenteTest` fails because its speaker is not in the seed data.

## Architecture

There are two independent stacks, one per kind of user, and they share only `EventosFISIUtils`:

- **Asistente (attendee):** JSP scriptlets → `Controladora.Controlador` → `Logica.BL*` → `Datos.impl.DA*` (extending `DAGeneral`). `Controlador` is a plain facade, not a servlet; the JSPs instantiate it directly. Flow: `Verificar.jsp` (login form) → `Bienvenido.jsp` (checks credentials, lists conferences), and `registrarUsuario.jsp` → `Registro.jsp`. There is no session: `Bienvenido.jsp` authenticates from request parameters each time.
- **Ponente (speaker):** static HTML forms → servlets in `Controladora` → `conexion.Conexion`, which holds both the connection and the SQL. Flow: `registroPonentes.html` → `ControlInsercionPonente` (generates the code and password) → `ponenteInsertado.jsp`; `ponentesIngreso.html` → `ControlPonentes` → `MostrarPonente.jsp` → `UploadFichero` / `LogoutServlet`. The logged-in speaker is the `ponente` session attribute.

Servlets are mapped in `WEB-INF/web.xml`, not with annotations.

Only `Asistente`, `Tipo_Asistente` and `Ponente` from `Entidad` are used; the other entities are unused leftovers of the original design. `Eventos.jsp` (event enrolment) is an "under construction" stub, and the payment check (`cuenta_pago`) is commented out in `BLAsistente.registrarUsuario`.

## Behaviour to know before migrating it

- `BLAsistente.registrarUsuario` returns a numeric code: 0 ok, +1 password too long, +2 bad email, +100 bad date, 7 insert failed. `Registro.jsp` maps only 0–3 to messages; the others show a bare "Error en". The two must change together.
- Its 31-day-month condition (`mes != 1 || mes != 3 || ...`) is always true, so every date is rejected with +100 and attendee registration can never succeed. The only test covers an invalid date (30 February), so it does not catch this.
- Connections are managed by hand and unevenly. `Conexion` never closes its connection, and several `DA*` methods leave theirs open. `enviarConferencias` returns a live `ResultSet` up to the JSP, so closing the connection in the DA layer breaks `Bienvenido.jsp`.
- SQL errors are logged and turned into `null`, `false` or `0`, so callers cannot tell a database failure from "not found".
- `UploadFichero` writes to `saveDir` (`target/`, relative to the server's working directory) and stores the absolute path in `ponente.filename`. `mvn clean` therefore deletes uploads.
- Table names are cased inconsistently between queries (`Ponente` / `ponente`) and the database name differs between URL and schema, which matters on a case-sensitive MySQL (Linux).
