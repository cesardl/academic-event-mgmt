# Eventos FISI – Assessment Report

Answers the brief in `assessment-20261223.md`. Assessed at commit `8361bb1`. No source, schema, configuration or dependency was changed.

**How to read the claims**

- **[Tested]** – observed by running the code. The tests used scratch copies of the app and throwaway MySQL containers (5.7.44 and 8.0.46) loaded with `db/eventos_fisi_schema.sql`. For the main runs, MySQL 5.7 was set to ignore table-name case, as on Windows.
- **[Code]** – read directly in the source or the Git history.
- **[Inferred]** – a conclusion that the evidence supports but does not prove.

Java paths are relative to `src/main/java/`, pages to `src/main/webapp/`.

## Summary

The application starts, and both logins, speaker registration, file upload and the conference list work against the reconstructed schema. Four findings matter most:

1. **Attendee registration is completely broken, and the last commit broke it.** The 2006 code had its date check commented out. `8361bb1` re-enabled it, and one condition in it is always true, so every date is rejected. The commit before it registers attendees correctly. [Tested]
2. **Anyone can write files to the server without logging in,** and the file name can point outside the upload folder. The 2006 code did strip the path; `33837f7` lost that step. [Tested]
3. **Once it is repaired, registration will stop again at the 11th attendee,** because the next code is calculated from a text column. [Tested]
4. **`mvn test` cannot run on the JDKs installed here (14 and 21),** so nothing currently guards against regressions like the first two. [Tested]

All four have small, local fixes (iterations 1 to 4 in the roadmap).

**Correction to the brief:** it mentions eight commits after the initial one. This clone has **six** (seven in total, on `master` only). If you remember eight, two may exist only in another clone or remote.

---

## 1. Repository Overview

### Technology

| Area | What is used |
|---|---|
| Language / packaging | Java 8 source level, Maven WAR, context path `/EVENTOS_FISI` |
| Web | Servlet 2.5, JSP 2.1 with scriptlets, HTML framesets; no framework, no JSTL |
| Database | MySQL through plain JDBC, Connector/J 5.1.21; no pool, no transactions |
| Libraries | slf4j 1.7.5 with log4j 1.2, commons-fileupload 1.3.2, commons-lang 2.6 |
| Tests | JUnit 4.11, Mockito 1.10.19; 9 tests, 5 of which need a live database |
| Run | `mvn tomcat7:run` (works on JDK 14 and 21) [Tested] |

### Structure: two stacks that do not share code

```
Attendee  JSP scriptlet -> Controlador -> Logica.BL* -> Datos.impl.DA* -> DAGeneral -> MySQL
Speaker   HTML form -> servlet ------------------------> conexion.Conexion ----------> MySQL
```

| Package | Responsibility today |
|---|---|
| `Controladora` | Five servlets, plus `Controlador`, a plain facade that JSPs instantiate |
| `Logica` | Attendee validation and pass-through calls |
| `Datos`, `Datos.impl` | Attendee, attendee-type, payment and conference SQL |
| `conexion` | Connection **and** SQL for speakers |
| `Entidad` | 13 data classes, of which only `Asistente`, `Tipo_Asistente` and `Ponente` are used |
| `utils` | Database settings, date parsing, object-to-text for logs |

**[Inferred]** The two stacks look like the work of different people on the same team. Their style differs, and the 2006 version even used different database accounts and URLs for each.

### Execution flow

`index.jsp` is a frameset: banner (`inicio1.htm`), menu (`Inicio.jsp`) and content (`MenuP.jsp`). Of the five menu buttons, `Inicio`, `Usuario` and `Ponente` lead somewhere. `Eventos` and `Organizadores` post to an empty address (`Inicio.jsp:45,54`).

### Cross-cutting behaviour

- **Connections:** opened by hand per operation. `Conexion` never closes its connection. `ultCodigo`, `tipoAsistente` and `enviarConferencias` also leave theirs open.
- **Transactions:** none; every statement commits on its own.
- **Errors:** SQL errors are logged and turned into `null`, `false` or `0`. A missing connection surfaces as a `NullPointerException` and a 500 page.
- **Configuration:** constants in `utils/EventosFISIUtils.java:17-20`; the upload folder is in `web.xml`.
- **Security:** speakers have a session; attendees do not, and their credentials are checked on the single request that needs them.

---

## 2. Git History Analysis

All commits are by César Díaz. "Later" records whether a subsequent commit corrected or replaced the work.

### `e8fd109` – 2018-06-02 – Initial version
The 2006 code as found, with a Maven build. There was no schema and no tests, and no servlet mappings in `web.xml`. SQL for speakers was built by joining strings. Both date validation and payment verification were **already commented out** in `BLAsistente`.

### `82cc5bd` – 2018-06-02 – Database schema from the data-access queries
- **Problem solved:** the schema was lost and the servlets were unreachable.
- **Reconstructed:** `tipo_asistente`, `ambiente`, `ponente`, `conferencia_programada`, `asistente`, `cuenta_pago`, with three foreign keys and seed rows.
- **Also:** servlet mappings, logging in place of `System.out` and empty `catch` blocks, one shared set of connection settings, and the first tests.
- **Rule introduced:** when there are no attendees, the last code is `0` (`ifnull(max(...), 0)`), so the first attendee gets code 1.
- **Later:** column types refined in the next two commits.

### `33837f7` – 2018-06-02 – Stabilising file upload
- **Problem solved:** uploads were hardcoded to `c:\` and used a deprecated API. The folder now comes from the `saveDir` parameter.
- **Schema:** added `ponente.filename`; speaker `DNI` became 8 characters, required and unique; speaker birth date became a real `DATE`; attendee password was limited to 20, matching the rule in `BLAsistente`.
- **Defects introduced:**
  - The original reduced the uploaded name to its last part (`fichero.getName()`). The new code uses the name as sent, although the comment still says the path is discarded. **Still present** (S1).
  - Birth months were stored one month late, because `Calendar` months start at 0. **Corrected** in `af4bc4b`. Speakers registered between the two commits may hold a wrong month.

### `38d90be` – 2018-06-03 – Session management
- **Problem solved:** a failed speaker login still led to the speaker page. Added a session check, cookie and `LogoutServlet`.
- **Security:** speaker lookup and file update moved to parameterised SQL, which closed the SQL injection on login. The speaker insert was still built from strings.
- **Schema:** attendee code, password, birth date and DNI became required; code and DNI became unique.
- **Assumption introduced:** sessions last 2 minutes, although the comment says 30 (`ControlPonentes.java:55-56`).

### `af4bc4b` – 2018-09-15 – Flow review
- Completed the move to parameterised SQL with the speaker insert.
- Moved the speaker birth date to `LocalDate`, which fixed the month error.
- Cleaned up parameter names, the entities and the Maven coordinates.

### `23ebec4` – 2019-06-23 – Servlet tests
- Moved the data classes to `Datos.impl`, and added `ControlPonentesTest`.
- Added a Facebook login button and `FacebookCallbackServlet`, which only writes a log line. **Never completed.**
- Narrowed `catch (Exception)` to specific types. Side effect: with the database down, speaker login now shows a 500 page instead of "No seleccionó bien". This is arguably more honest, but it is a behaviour change.

### `8361bb1` – 2019-06-23 – Logic-layer tests
- Attendee types are now returned as a list instead of an open `ResultSet`; the duplicate login query was removed; an attendee's connection is now closed reliably on login.
- Speaker registration now also requires the DNI.
- **Regression introduced:** date validation was uncommented, which blocks all attendee registration (R1). The accompanying test only checks that 30 February is rejected, so it could not reveal that valid dates are rejected too.

### What the history shows

The direction is consistent: recover first, then remove SQL injection, then add types and tests. Both serious regressions came from changes that looked like clean-up, in places where no test covered the *successful* case. The roadmap therefore starts with tests of working behaviour.

---

## 3. Database Understanding

### Conceptual schema

```
tipo_asistente 1 ──< asistente
ponente        1 ──< conferencia_programada >── 1 ambiente
cuenta_pago    (no declared relationship)
```

### Confidence

| Element | Confidence | Basis |
|---|---|---|
| Table and column names used in queries | High | They appear literally in the 2006 SQL |
| `conferencia_programada` joins to `ponente` and `ambiente` | High | Join in `DAConferenciaProgramada.java:37-39` |
| `asistente.codtipoasistente` refers to `tipo_asistente` | High | The registration form fills one from the other |
| Attendee password limited to 20 | High | Rule in `BLAsistente.java:54` |
| Speaker code and password of 8 characters | High | Generated at that length in `ControlInsercionPonente.java:67-68` |
| Column types and other lengths; required and unique columns | Inferred | Chosen during recovery; the code does not dictate them |
| The three attendee types and their numbers | Uncertain | First appear in the 2018 seed data; no 2006 source found |
| Technical keys (`id_asistente`, `id_cuenta_pago`, ...) | Inferred | No query uses them |
| `cuenta_pago.codigotipo` refers to `tipo_asistente` | Inferred | The commented-out code passes the attendee type to it |

### Evidence of what is missing

The unused entities describe a larger original design [Code]. None of the following exists in the schema:

- `Conferencia`, `Ponencia`, `Evaluacion`, `Organizador`, `Tipo_Equipo_Organizador`, `Auspiciador` and `Asistente_Conferencia` have no table.
- `Conferencia_Programada` refers to a **conference** code; the reconstructed table refers directly to a **speaker**, as the query requires.
- `Cuenta_Pago` also has a concept and an amount, and `Ambiente` a capacity.
- `Ponencia` has a download link. **[Inferred]** Uploaded files may have been meant to belong to a talk, not to a speaker.

These are clues, not requirements. Do not create tables from them without a feature that needs them.

### Queries

| Location | Purpose | Notes |
|---|---|---|
| `DAasistente:41` | Attendee login | Compares plain-text password |
| `DAasistente:70` | Register attendee | 17 parameters |
| `DAasistente:111` | Mark payment account | **Cannot work**: runs an `UPDATE` with `executeQuery()`. [Tested] Unused. |
| `DAasistente:129` | Check payment account | Unused |
| `DAasistente:155` | Attendee types | |
| `DAasistente:176` | Highest attendee code | Defect R2 |
| `DAConferenciaProgramada:37` | Conference list | Old-style join, no ordering; returns an open `ResultSet` |
| `Conexion:61` | Speaker login | Compares plain-text password |
| `Conexion:99` | Register speaker | 16 parameters |
| `Conexion:131` | Save file path | One file per speaker; a new upload replaces the old path |

All current SQL is parameterised. There are no stored procedures, triggers, views or aggregations beyond `max`.

### Hardcoded values and flags

| Value | Meaning | Location |
|---|---|---|
| `"N"` / `"S"` | Payment account unused / used [Inferred] | `BLAsistente:98-104` (commented out) |
| `1`, `2`, `3` | University student / university teacher / outside the faculty | Seed data |
| `0, 1, 2, 3, 7, 100` | Registration result codes | `BLAsistente`, partly read by `Registro.jsp` |
| `1930` | Earliest birth year | `BLAsistente:74` |
| `512 KB` | Upload limit | `UploadFichero:139` |
| `2 * 60` | Speaker session, in seconds | `ControlPonentes:56` |

### Inconsistencies between code and schema

1. **Letter case.** Speaker queries use `Ponente`, the schema `ponente`; the URL uses `Eventos_Fisi`, the schema `eventos_fisi`. On a case-sensitive server (the Linux default) the app fails with "Unknown database", and after fixing that with "Table doesn't exist". [Tested]
2. **Attendee code is text but treated as a number** (R2).
3. **Birth date** is a real date for speakers and free text for attendees.
4. **Lengths.** The speaker form allows a 60-character address, the column 45. The insert fails and the user sees only the generic error page. [Tested]
5. **Case-insensitive credentials.** The schema's default text comparison ignores case, so speaker code and password are accepted in any case. [Tested] This also makes generated codes more likely to collide.

---

## 4. Functional Inventory

| # | Capability | State |
|---|---|---|
| F1 | Attendee registration | **Broken** |
| F2 | Attendee login and conference list | Works |
| F3 | Conference enrolment | Not built |
| F4 | Speaker registration | Works, with crashes on some input |
| F5 | Speaker login and logout | Works |
| F6 | Speaker file upload | Works, insecure |
| F7 | Payment check, Facebook login, organizers | Not functional |

### F1. Attendee registration
- **Flow:** `registrarUsuario.jsp` → `Registro.jsp` → `Controlador` → `BLAsistente.registrarUsuario` → `DAasistente.registrarUsuario`.
- **Tables:** `tipo_asistente` (read), `asistente` (read and insert).
- **Rules:** code = highest code + 1; password up to 20; year 1930 or later; result codes add up.
- **Observed:** all 366 dates of the year 2000 return 100. The page shows "Error en" with no reason, because `Registro.jsp` handles only 0 to 3. A date in another format gives a 500 page. [Tested]
- **Suspicious:** the form shows an `@` between two email fields, but the parts are joined **without** it (`Registro.jsp:38`), so `ana` + `mail.com` is stored as `anamail.com`. The 2006 code did the same, so existing data may look like this. [Code]

### F2. Attendee login and conference list
- **Flow:** `Verificar.jsp` → `Bienvenido.jsp` → `Controlador` → login query, twice, then `enviarConferencias`.
- **Tables:** `asistente`, `conferencia_programada`, `ponente`, `ambiente`.
- **Observed:** correct greeting and list; "ERROR DE ACCESO" on failure. [Tested]
- **Limitations:** no session, so the next page does not know who the attendee is. There is no screen to create conferences or rooms, and the seed has none, so the list is empty until rows are added by hand.

### F3. Conference enrolment
"Inscribirme" opens `Eventos.jsp`, which says "En construcción". There is no table for it. It depends on F2 remembering the attendee.

### F4. Speaker registration
- **Flow:** `registroPonentes.html` → `ControlInsercionPonente` → `Conexion.insertarPonente` → `ponenteInsertado.jsp`.
- **Rules:** DNI and name required. The code is 8 random characters from the **name**, and the password 8 from the **paternal surname**. Both are shown once.
- **Observed** [Tested]: success and duplicate DNI behave properly. An empty surname or 30 February gives a 500 page. A name made only of spaces loops forever (R4).

### F5. Speaker login and logout
- **Flow:** `ponentesIngreso.html` → `ControlPonentes` → `MostrarPonente.jsp`; `LogoutServlet` ends the session.
- **Observed** [Tested]: login, failed login and logout work. Opening `MostrarPonente.jsp` without a session gives a 500 page instead of the intended redirect, because the code continues after redirecting (`MostrarPonente.jsp:27-29`). Logging out after the session expires also gives a 500 page, because the session is used before the null check (`LogoutServlet.java:38-39`). With 2-minute sessions, both are easy to hit.

### F6. Speaker file upload
- **Flow:** `MostrarPonente.jsp` → `UploadFichero` → disk, then `Conexion.guardarFicheroPonente`.
- **Depends on:** the session from F5.
- **Limitations:** two speakers uploading the same file name overwrite each other. The default folder is `target/`, which `mvn clean` deletes. There is no way to download a file. See S1.

### F7. Not functional
- **Payment check:** commented out since 2006; its `UPDATE` cannot run as written.
- **Facebook:** the button shows a name on the page, and nothing reaches the application.
- **Organizers:** a menu button and unused entities only.

---

## 5. Technical Debt Assessment

Complexity: **L** is about one small commit, **M** several files, **H** a schema or data change. SOLID principles are named where one explains the problem.

### Critical – broken or exploitable

| ID | Category | Current situation | Impact | Recommendation | Cx |
|---|---|---|---|---|---|
| R1 | Reliability | `BLAsistente.java:83`: `dia == 31 && mes != 1 \|\| mes != 3 \|\| ...` is always true [Tested] | Nobody can register as an attendee | Replace the hand-written date arithmetic with `LocalDate.parse`, keeping the 1930 limit | L |
| S1 | Security | `UploadFichero` never checks login, and joins the client's file name to the folder (`:57`, `:167-170`). A file sent without login was saved, and `../name` was written outside the folder [Tested] | Anonymous writes to any folder the server can write to. If that includes a deployed web folder, an uploaded JSP could run on the server [Inferred] | Reject requests with no speaker before reading the file; keep only the last part of the name | L |
| R2 | Database | `max()` on a text code: after 1 to 10 it returns 9, so the next code is always 10 [Tested on `23ebec4`] | Hidden behind R1: registration stops at the 11th attendee | Compare as a number in the query; later, use the existing auto-increment key | L |
| R3 | Testing | Surefire 2.20.1 crashes on JDK 14 and 21; Mockito 1 also needs a JVM flag on 21 [Tested] | No regression protection | Raise the Surefire version and set the flag | L |

### High

| ID | Category | Current situation | Impact | Recommendation | Cx |
|---|---|---|---|---|---|
| R4 | Reliability | A name or surname of only spaces never leaves the loop in `ControlInsercionPonente.java:72-85` [Tested with a blank name] | One request occupies a server thread until restart; anyone can send it | Treat blank as empty | L |
| S2 | Security | The speaker password contains only letters of the surname, from a predictable generator (`:41`, `:86`), ignoring case | Easy to guess for anyone who knows the name | Generate with `SecureRandom` over a fixed alphabet, same length | L |
| S3 | Security | Speaker passwords are written to the log at login (`ControlPonentes.java:44`), session IDs at logout [Tested]. The session ID is also shown on the page | Credentials leak through logs | Log the speaker code only | L |
| S4 | Security | Passwords stored as plain text in both tables | A database leak exposes every account | Hash them; needs wider columns and a plan for existing rows | H |
| S5 | Security | User text is printed without escaping. HTML in a speaker name reached the page unchanged [Tested]. Uploaded file names and attendee names follow the same pattern [Code] | Script injection | Escape on output | M |
| R5 | Reliability | Connections leak: 20 failed speaker logins left 20 more open [Tested] | The database runs out of connections until the garbage collector closes some | `try`-with-resources; return a list from `enviarConferencias` | M |
| M1 | Maintenance | Connector/J 5.1.21 cannot connect to MySQL 8.0, even with the older login method [Tested] | Tied to MySQL 5.x, which is past end of support | Raise the driver on its own, tested against 5.7 and 8.0 | M |

### Medium

| ID | Category | Current situation | Impact | Recommendation | Cx |
|---|---|---|---|---|---|
| R6 | Reliability | 500 pages on missing session, repeat logout, bad dates, empty surname [Tested] | Confusing for normal users | Return after redirecting; check for null first; validate input | L |
| R7 | Error handling | Result codes 7 and 100 show no message; database failure looks like "wrong password" | Users and maintainers cannot tell what failed | Add the missing messages; stop hiding connection errors | L |
| A1 | Architecture | `Conexion` combines connection and speaker SQL, and duplicates `DAGeneral` (**S**ingle Responsibility) | Every connection fix must be made twice | Move speaker SQL to a `DAPonente` on `DAGeneral` | M |
| A2 | Architecture | Every class creates its own collaborators (**D**ependency Inversion) | Logic cannot be tested without MySQL | Pass the collaborator through a constructor where a test needs it. No framework, and no interfaces with one implementation | L |
| A3 | Architecture | JSPs create `Controlador`, and `Registro.jsp` calculates the next code | Business rules live in pages | Move the code calculation to `BLAsistente` first; turn pages into servlets only when they change for another reason | M |
| D1 | Database | Name case differs between code and schema | Fails on a default Linux MySQL | Use the schema's lower case in the code | L |
| D2 | Configuration | Connection settings compiled in | Rebuild for each environment | Read system properties or environment variables, with today's values as defaults | L |
| M2 | Maintenance | log4j 1.2 is end-of-life. commons-fileupload 1.3.2 has known vulnerabilities (CVE-2016-1000031, CVE-2023-24998) | Exposure, mainly in upload | Raise fileupload within 1.x; replace the logging backend later | L |
| S6 | Privacy | The seed row for the speaker looks like a real person's name, DNI, phone and address. The 2006 database password was in the history (`e8fd109`); both were removed from every commit on 2026-12-24 | Personal data in the repository | Use fictitious seed data; make sure that password is not used anywhere | L |

### Low – cosmetic

| ID | Current situation | Recommendation |
|---|---|---|
| C1 | Names such as `Apellido_Pat`, `setCod_asistente`, `DAasistente`, and capitalised packages | Rename gradually; see iteration 11 |
| C2 | Ten unused entities; a duplicate `WEB-INF/ponenteInsertado.jsp`; three Flash buttons and one image never referenced; `formatShortDate`; both payment methods | Remove after your decision, since they document the original design |
| C3 | NetBeans template comments; two files with damaged accents (`DAGeneral.java`, `UploadFichero.java`) | Clean up when touching the file |
| C4 | Layout by non-breaking spaces, nested forms, frames | Leave, unless the interface is redesigned |

---

## 6. Modernization Roadmap

Each iteration is one reviewable change that can be delivered on its own. None starts without your approval. The order puts broken features and exposure first, then safety for later refactoring, then structure.

### Stage A – Repair (quick wins)

| Attribute | 1. Tests that run | 2. Restore attendee registration | 3. Secure the upload |
|---|---|---|---|
| Objective | Get a safety net (R3) | Fix R1 and R2 together, since R2 appears as soon as R1 is fixed | Fix S1 |
| Scope | `pom.xml` test plugin; one speaker for `ControlPonentesTest` | `BLAsistente`, one query in `DAasistente`, messages in `Registro.jsp` | `UploadFichero` |
| Benefit | `mvn test` works | A main feature works again | Closes the most serious hole |
| Risk | Very low; no application code | Impossible dates accepted until 2019 are now rejected, as intended | Clients that send a full path will store only the name, as in 2006 |
| Complexity | Low | Low | Low |
| Validation | All 9 tests pass with the database | Tests: valid dates, 31 January, 29 February in leap and other years, 1929; register 11 attendees in a row | Upload logged in, not logged in, and with `../` |

| Attribute | 4. Stop the crashes | 5. Protect speaker credentials |
|---|---|---|
| Objective | Fix R4 and R6 | Fix S2 and S3 |
| Scope | `ControlInsercionPonente`, `MostrarPonente.jsp`, `LogoutServlet` | `ControlInsercionPonente`, `ControlPonentes`, `LogoutServlet`, `MostrarPonente.jsp` |
| Benefit | No hung threads; expired sessions lead to login | No passwords in logs; passwords that cannot be guessed from the name |
| Risk | Low | Low; existing codes and passwords stay valid |
| Complexity | Low | Low |
| Validation | Blank name, empty surname, 30 February, expired session, double logout | Register, log in, and search the log for the password |

### Stage B – Stabilise

| Attribute | 6. Close connections | 7. Settings and name case | 8. Escape output |
|---|---|---|---|
| Objective | Fix R5 | Fix D1 and D2 | Fix S5 |
| Scope | `Conexion`, `DAasistente`, `DAConferenciaProgramada`, `Bienvenido.jsp` | `EventosFISIUtils`, speaker queries | Four JSPs and `UploadFichero` |
| Benefit | Stable under use | Runs on Linux and in several environments | No script injection |
| Risk | Medium: the conference page reads an open `ResultSet`, so query and page must change together | Low, if today's values stay as defaults | Low; watch for double-escaped accents |
| Complexity | Medium | Low | Medium |
| Validation | Connection count is steady after 20 logins; list unchanged | Tests on case-sensitive and case-insensitive MySQL | Names with `<`, `&` and accents |

### Stage C – Structure

| Attribute | 9. One data-access style | 10. Logic testable without MySQL | 11. Naming |
|---|---|---|---|
| Objective | A1 | A2, and the code calculation from A3 | C1 |
| Scope | `Conexion` becomes `DAPonente` on `DAGeneral`; three servlets | `BLAsistente`, `Registro.jsp` | One entity per commit, `Tipo_Asistente` first |
| Benefit | One place for connection handling | Fast tests of the business rules | Readable, conventional Java |
| Risk | Low after 6 | Low | JSPs fail only when opened, not at compile time |
| Complexity | Medium | Low | Medium, repetitive |
| Validation | Speaker tests and the speaker flow by hand | Tests pass with the database stopped | Compile, then open every page that uses the class |

### Stage D – Larger decisions

| Attribute | 12. Driver and libraries | 13. Password hashing |
|---|---|---|
| Objective | M1, M2 | S4 |
| Scope | `pom.xml`, driver class name, connection URL | Both logins and registrations, two columns, existing rows |
| Benefit | MySQL 8, maintained libraries | A leak no longer exposes passwords |
| Risk | Medium: time zone and date handling differ in the new driver | High: irreversible for existing accounts |
| Complexity | Medium | High |
| Validation | Full tests on 5.7 and 8.0; compare stored birth dates | Old and new accounts log in; tested on a copy first |

### Not recommended now

- **Spring, JPA or a front-end rewrite.** The application has five working flows and ten queries. The defects are local and do not come from lacking a framework.
- **Tomcat 10 or later.** It requires moving from `javax` to `jakarta` packages, with no functional gain today.
- **Interfaces for every class.** Constructor parameters already give the tests what they need.
- **Building payments, enrolment or organizers from the unused entities.** Those would be new features and need requirements.

### Behaviour that must not change

- Result codes: 0 for success, adding 1 (password) and 2 (email), and 7 for a failed insert.
- Attendee codes are numeric and consecutive; the first is 1.
- The code and password of existing speakers, including upper and lower case being accepted. If that becomes strict, some users could be locked out.
- DNI is unique for speakers and for attendees.
- The attendee types and their numbers, because existing rows refer to them.
- A new upload replaces the speaker's previous file reference.
- Addresses and form field names, because the static pages depend on them.

### Where regressions are likely

| Area | Why | Before changing it |
|---|---|---|
| JSPs | Not compiled by Maven; errors appear when opened | Open each page by hand, or script the requests |
| `enviarConferencias` | The page reads from the open connection | Test with at least one conference; the seed has none |
| `registrarUsuario` | Only the rejection case is tested | Add the success case first |
| Schema script | It starts by dropping the database | Never run it on data you want to keep |

### Decisions only you can make

1. **Email:** should the missing `@` be added? It is a visible defect, but existing addresses were stored without it.
2. **Session length:** 2 minutes, as coded, or 30, as the comment and `web.xml` say?
3. **Unused entities and payment code:** keep as documentation, or remove, since Git preserves them?
4. **Facebook login:** finish it or remove it?
5. **Missing commits:** is there another copy of the repository with eight?

## Limits of this assessment

- The original 2006 database was not available, so nothing here confirms the schema against it.
- Pages were checked by their responses, not in a browser. The Facebook button was not tried.
- Behaviour with many simultaneous users was not measured. Two people registering at once could receive the same attendee code; this follows from the code but was not tested.
- Library vulnerabilities come from general knowledge, not from a scan.
