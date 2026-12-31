# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

A 2006 university project (academic event management), rebuilt following `.ai/modernization-20261223.md`: Java 21, Spring Boot 4.2, PostgreSQL 18, vanilla JavaScript SPA.

`docs/architecture.md` has the package structure, decisions, endpoints and open questions; `docs/database.md` has the MySQL to PostgreSQL mapping. `.ai/assessment-report-20261223.md` explains the finding IDs (R1, S1...) and lists original behaviour that must not change. Its Java paths refer to the original application (see the end of this file).

## Commands

Docker must be running for both `test` and `spring-boot:run`. Compose and the application need a `.env`: copy `.env.example`.

```bash
docker compose up -d --wait   # development database and SFTP server: eventos-fisi-postgres (5432), eventos-fisi-sftp (2222)
mvn spring-boot:run       # http://localhost:8288, starts those containers if needed and never stops them
mvn test                  # Testcontainers, independent of compose.yaml
mvn test -Dtest=DatabaseSchemaTest#attendeeTypeMustExist
mvn verify                # target/eventos-fisi.jar and coverage in target/site/jacoco
mvn clean verify sonar:sonar -Dsonar.token=...   # SonarQube Cloud; add -Dsonar.host.url=http://localhost:9000 for a local server
```

There is no linter.

Port 8288 is for `mvn spring-boot:run` or the container `eventos-fisi-app`, not both at once, and it only accepts this computer. An Nginx gateway, kept outside this repository, serves it to other devices as https://events.lab.cesardl.dev, so changing the port means changing the gateway too.

## CI/CD

`.github/workflows/build.yml` runs `mvn clean verify` and the Sonar analysis on every pull request and push to `main`; pushing a `v*` tag publishes the JAR as a GitHub release. There is no deployment to a server. Actions are pinned by commit, with the version in a comment: change both together. The Sonar step is skipped when the `SONAR_TOKEN` secret is missing.

Sonar settings are properties in `pom.xml`. `sonar.sources` is set there because the default skips `src/main/resources` (the front end). SQL files are excluded: SonarQube reads them as Oracle code.

## Conventions

- TDD: write the failing test first. Integration tests use `@IntegrationTest` (whole application, real PostgreSQL and SFTP server; the database is rolled back after each test, the files are not). No H2.
- Code, comments, database names and docs in English; text shown to users in Spanish.
- SQL through `JdbcClient`, no JPA. Schema changes go in a new Flyway migration. `db/sample-data.sql` is development data loaded by hand, never a migration; `SampleDataTest` checks that it still fits the schema and can be loaded twice. Its passwords are stored as bcrypt hashes.
- `SecurityConfig` denies every path it does not list, so new public endpoints and static folders must be added there.
- No Node tooling. The CSP blocks inline scripts and styles, and views must insert data with `textContent`.
- The Bootstrap version appears in both `pom.xml` and `static/index.html`; a test checks that they agree.
- Login and logout are Spring Security filters configured in `SecurityConfig`, not controllers. Speakers and attendees are separate accounts with one filter chain each: `/api/attendees/**` has its own, and the main chain covers everything else. `SpeakerLoginService` and `AttendeeLoginService` supply the accounts, and re-hash imported `{noop}` passwords on login.
- In tests use `com.eventosfisi.Csrf.csrf()`, not the one from Spring Security, which alters the application context that all tests share.
- SPA: a view is a function that fills an element, registered in `js/app.js`. All requests go through `js/api.js` (it adds the CSRF header), forms through `js/form.js`, and everything about the session through `js/session.js`. Mark an element with `data-for` (`NONE`, `SPEAKER`, `ATTENDEE` or `USER`) to show it only to them.
- Speaker files live on the SFTP server, behind the interface `SpeakerFileStorage`. Never build a path from a client file name, and never log SFTP credentials. The image digest appears in both `compose.yaml` and `IntegrationTest`.
- Validation messages reach users, so the locale is fixed to Spanish.
- Speaker codes and attendee usernames ignore case: look them up with `lower(...)`.

## The original application

Servlet/JSP and MySQL, removed after its replacement was checked. Read it in the Git history: `git ls-tree -r --name-only 8361bb1`, then `git show 8361bb1:<path>`. Only the MySQL schema remains, `db/eventos_fisi_schema.sql`. It is a reconstruction from the queries, not an authority, and it starts with `DROP SCHEMA`.
