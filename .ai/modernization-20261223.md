# Eventos FISI – Incremental Modernization

## 1. Context and objectives

We are modernizing an old university project called **Eventos FISI**, an event management application.

The original implementation is legacy Java code with inconsistent naming conventions, poor separation of responsibilities, outdated dependencies and a partially reconstructed database schema.

I have already performed substantial recovery work:

- Manually reverse-engineered and reconstructed the database schema.
- Recovered application functionality.
- Identified and restored some business rules and hardcoded flags.
- Fixed several issues through successive Git commits.

An assessment report is available and should be treated as the primary reference for understanding the existing application.

### Main objectives

1. Preserve the existing functional scope and understood business rules.
2. Modernize the technology stack.
3. Introduce a clean, maintainable architecture.
4. Apply appropriate software design patterns and SOLID principles.
5. Establish automated testing using TDD.
6. Replace the existing frontend with a lightweight SPA.
7. Keep the implementation intentionally simple.

This is an incremental modernization, not a big-bang rewrite.

**Important distinction: Functional definition is already established by the existing application and assessment. Technical architecture and implementation should follow the guidelines in this document.**

Do not redesign the functional domain without identifying a concrete reason and explaining the impact.

---

## 2. Target technology stack

Use the following technology baseline.

### Backend

Java 21.

Spring Boot 4.2.0, using this exact Maven parent:

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>4.2.0</version>
    <relativePath/>
</parent>
```

Use Spring Framework 7.1.x as managed by Spring Boot.

Preferred technologies:

- Spring MVC.
- Spring Security.
- Spring JDBC (`JdbcClient` preferred).
- Bean Validation.
- Jackson for JSON serialization.
- Maven.

Use Spring Boot's dependency management. Avoid manually overriding Spring dependency versions unless there is a documented compatibility requirement.

Do not introduce JPA/Hibernate. SQL should remain explicit and understandable.

### Database

Replace MySQL with **PostgreSQL 18**, using the latest available minor release.

Use the official PostgreSQL JDBC driver.

Database configuration must be externalized through environment variables or application configuration.

Use Flyway for database schema migrations.

Important:
- The existing reconstructed schema is the functional baseline.
- Analyze the differences between MySQL and PostgreSQL.
- Translate data types, constraints, identifiers and SQL expressions appropriately.
- Preserve existing relationships and business rules.
- Do not blindly translate MySQL-specific SQL.
- Do not execute destructive scripts against existing databases.
- Do not invent additional tables based on unused legacy entities.

Document any database changes and their rationale.

For local development and integration testing, provide a simple and reproducible PostgreSQL setup, preferably using Docker Compose and Testcontainers where appropriate.

### Frontend

Use a lightweight SPA based on:

- HTML5.
- Bootstrap 5.
- Vanilla JavaScript.
- JavaScript ES Modules.
- Fetch API.
- A minimal client-side router.

Do NOT introduce Vue, React, Angular, TypeScript, Node.js build tooling or another frontend framework.

The frontend should be served by the Spring Boot application from its static resources.

Keep the frontend architecture simple and modular.

Suggested organization:

```text
src/main/resources/static/
├── index.html
├── css/
│   └── app.css
├── js/
│   ├── app.js
│   ├── router.js
│   ├── api.js
│   ├── auth.js
│   └── views/
└── assets/
```

Bootstrap should be included using a stable, pinned version. Prefer a reproducible dependency over relying on an unversioned CDN.

The SPA should communicate with the backend through REST endpoints using JSON where appropriate.

File uploads can use multipart/form-data.

Do not build a sophisticated frontend architecture. A small routing and view-rendering mechanism is enough.

---

## 3. Architecture and package organization

I want a **feature-based modular monolith**.

This is NOT a microservices architecture.

The application should have a single deployment unit, one Spring Boot application and one PostgreSQL database.

Organize packages around relevant business capabilities rather than grouping every class globally by technical layer.

Propose and implement a package structure similar to:

```text
com.eventosfisi
│
├── EventosFisiApplication.java
│
├── foundation/
│   ├── config/
│   ├── security/
│   ├── exception/
│   └── web/
│
├── attendee/
│   ├── api/
│   ├── application/
│   ├── domain/
│   └── infrastructure/
│
├── speaker/
│   ├── api/
│   ├── application/
│   ├── domain/
│   └── infrastructure/
│
└── conference/
    ├── api/
    ├── application/
    ├── domain/
    └── infrastructure/
```

This is an initial proposal, not a rigid template.

Adapt the structure to the actual complexity of each feature.

### Package responsibilities

- `api`: REST controllers and request/response DTOs.
- `application`: application services and use cases.
- `domain`: business rules and relevant domain objects.
- `infrastructure`: database repositories and technical integrations.
- `foundation`: genuinely shared infrastructure and cross-cutting concerns.

Avoid creating empty packages or unnecessary classes simply to comply with the proposed structure.

Do not create an artificial domain model for simple CRUD operations.

### Design patterns and SOLID

Apply appropriate patterns where they solve real problems.

Expected architectural concepts include:

- MVC.
- Service Layer.
- Repository.
- Dependency Injection.
- DTO.
- Strategy or other patterns when a concrete use case justifies them.

Apply SOLID principles pragmatically:

- Single Responsibility: classes should have clear responsibilities.
- Open/Closed: avoid unnecessary modifications to stable components when extending behavior.
- Liskov Substitution: respect behavioral contracts.
- Interface Segregation: keep interfaces focused.
- Dependency Inversion: application logic should not depend directly on low-level infrastructure implementations.

Do not introduce interfaces for every class when there is only one implementation and no meaningful abstraction boundary.

Do not implement patterns for the sake of demonstrating patterns.

**KISS is a primary architectural constraint.**

---

## 4. Java coding standards

All source code must be written in English.

This includes:

- Package names.
- Class names.
- Method names.
- Variable names.
- Constants.
- Database identifiers and migration scripts.
- Comments and documentation.
- Test names and descriptions.

Existing Spanish identifiers should be translated when their corresponding functionality is migrated.

Use conventional Java naming standards:

| Element | Convention | Example |
|---|---|---|
| Packages | lowercase | `com.eventosfisi.attendee` |
| Classes | PascalCase | `AttendeeService` |
| Methods | camelCase | `registerAttendee` |
| Variables | camelCase | `attendeeCode` |
| Constants | UPPER_SNAKE_CASE | `MAX_UPLOAD_SIZE` |
| DTOs | PascalCase | `AttendeeRequest` |

Additional guidelines:

- Use meaningful names.
- Prefer immutable objects where appropriate.
- Use constructor injection.
- Avoid static mutable state.
- Avoid unnecessary utility classes.
- Avoid magic numbers and unexplained hardcoded flags.
- Use appropriate Java 21 language features without making the code unnecessarily sophisticated.
- Prefer `LocalDate`, `LocalDateTime` and appropriate Java time types over legacy date APIs.
- Use try-with-resources where applicable.
- Follow consistent formatting and import conventions.

Do not preserve legacy naming conventions simply for backward compatibility. HTTP contracts and database compatibility should be handled explicitly.

---

## 5. Functional scope and business rules

Use the assessment report and existing implementation as the source of truth.

The main capabilities to preserve are:

1. Attendee registration.
2. Attendee authentication.
3. Conference listing.
4. Speaker registration.
5. Speaker authentication and logout.
6. Speaker file upload.

Some functionality is incomplete or broken in the legacy implementation.

Correct demonstrated defects during migration, but do not invent new business capabilities.

Pay particular attention to:

- Attendee registration date validation.
- Attendee code generation.
- Registration result codes and validation rules.
- Existing attendee types.
- Speaker identifiers and credentials.
- Session management.
- Conference queries.
- File upload constraints and behavior.

The assessment identifies several security issues, including plaintext passwords, exposed credentials in logs and unrestricted file uploads.

These should be addressed as part of the modernization.

### Security expectations

- Use Spring Security.
- Use session-based authentication rather than introducing JWT without a concrete requirement.
- Protect endpoints according to the authenticated user's role.
- Use secure password hashing for credentials.
- Consider a progressive migration strategy for existing plaintext passwords so existing accounts are not unnecessarily lost.
- Apply CSRF protection for session-based browser interactions.
- Use appropriate session cookie settings.
- Validate uploaded files, filenames and sizes.
- Store uploads outside the publicly accessible static resources.
- Never log passwords, session identifiers or sensitive credentials.

Preserve the existing functional behavior while improving its security.

---

## 6. Testing strategy – TDD

Test-Driven Development is an explicit requirement.

Follow the Red → Green → Refactor cycle.

For each meaningful business rule or defect:

1. Write a failing test that demonstrates the expected behavior.
2. Implement the minimum necessary code.
3. Make the test pass.
4. Refactor while keeping the tests green.

Use the testing infrastructure managed by Spring Boot 4.2.0.

Preferred testing approach:

- JUnit 6, using the version managed by the Spring Boot dependency management.
- Mockito when mocking is justified.
- Spring Boot testing support.
- Integration tests against real PostgreSQL behavior, preferably using Testcontainers.

Do not use H2 as a replacement for PostgreSQL integration testing. Database compatibility is one of the objectives of this modernization.

Cover:

- Successful scenarios.
- Validation failures.
- Authentication and authorization.
- Database interactions.
- Important business rules.
- Regression cases identified in the assessment.

Avoid excessive mocking. Test business behavior rather than implementation details.

The project must have a reproducible Maven test command.

---

## 7. Incremental modernization strategy

I am comfortable updating the Maven configuration and establishing the new package structure early.

Do not spend multiple iterations polishing the old architecture before moving to the new technology stack.

Modernize while recovering functionality.

Propose a migration roadmap based on vertical slices.

Suggested phases:

### Phase 0 – Technical baseline

- Review the current repository and Git history.
- Check the working tree and preserve uncommitted changes.
- Review the assessment report.
- Propose the final package organization.
- Update the Maven configuration to Spring Boot 4.2.0.
- Configure Java 21.
- Establish the new application entry point.
- Configure PostgreSQL connectivity.
- Introduce Flyway.
- Establish the initial test infrastructure.
- Configure Bootstrap and the Vanilla JavaScript SPA foundation.
- Create a minimal health endpoint and frontend integration.

Do not blindly move all legacy classes into the new structure.

Identify which legacy components should be rewritten, migrated or discarded.

### Phase 1 – Speaker management

Migrate:

- Speaker registration.
- Speaker authentication.
- Session management.
- Logout.

Apply the new architecture, security model, validation and automated tests.

### Phase 2 – File management

Migrate speaker file uploads.

Preserve the relevant functional constraints while correcting the identified security problems.

### Phase 3 – Attendee management

Migrate:

- Attendee registration.
- Attendee authentication.
- Existing validation and business rules.
- Registration code generation.

Ensure that the known date validation and attendee code generation defects are corrected.

### Phase 4 – Conference management

Migrate the conference listing and its database queries.

Preserve the existing result semantics.

### Phase 5 – Legacy cleanup

Once the new application covers the existing functional scope:

- Remove obsolete JSPs, servlets and legacy dependencies.
- Remove duplicated implementations.
- Review package organization.
- Review naming conventions.
- Review database migrations.
- Validate the complete application.

The order can be adjusted if the technical analysis identifies a better dependency sequence.

---

## 8. Database migration and data preservation

PostgreSQL is a new database engine for this project.

Do not assume that MySQL-specific behavior is automatically portable.

Explicitly review:

- Identifier generation.
- Text versus numeric comparisons.
- Case sensitivity.
- Date handling.
- Boolean representation.
- SQL joins and aggregations.
- Constraints and indexes.
- Transactions.

Use Flyway to manage the new database schema.

Keep the migrations versioned and reproducible.

Do not delete the existing reconstructed MySQL schema or its historical scripts.

If existing data needs to be migrated, document the approach separately and validate data integrity.

Do not run destructive database operations against any existing database.

---

## 9. Working methodology and deliverables

Work iteratively, with independently reviewable changes.

Before each meaningful implementation phase:

- Explain the objective.
- Identify the affected features and components.
- Explain relevant design decisions.
- Identify compatibility and regression risks.

After implementation:

- Run Maven tests.
- Validate the application build.
- Report changed files.
- Report tests executed and their results.
- Document outstanding issues.

Maintain concise technical documentation:

- README with setup and execution instructions.
- Architecture overview.
- Database schema and migration notes.
- API endpoint documentation.
- Important design decisions.

Do not create extensive documentation for trivial implementation details.

### First execution request

Start by reviewing the repository and assessment report.

Then:

1. Present the proposed final package structure.
2. Explain the main architectural decisions.
3. Identify the legacy components that can be migrated directly and those that should be rewritten.
4. Present the incremental implementation plan.
5. Identify any unresolved functional or technical assumptions.

Once that proposal is ready, implement Phase 0: establish the new Maven/Spring Boot/PostgreSQL foundation, Java package structure, initial Flyway migration, test infrastructure and SPA skeleton.

Do not attempt to migrate all application functionality in this first phase.

Preserve the legacy implementation as a reference until its replacement is validated.

---

## Final guiding principle

**Build a modern, maintainable event management application without overengineering it.**

This is not Ticketmaster, but it should not remain a Hello World application either.

Use appropriate architectural patterns, SOLID principles, TDD and current Java standards.

Prefer simple solutions that solve real problems.

Modernize the technology and the code while preserving the functional knowledge already recovered from the legacy project.

When a technical decision has multiple reasonable alternatives, explain the trade-offs and follow the target architecture defined in this document rather than unilaterally introducing another technology.