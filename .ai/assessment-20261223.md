# Eventos FISI – Legacy Code Assessment & Incremental Modernization

## Context

This repository contains an old university project called **Eventos FISI**, originally developed as part of a university course.

The application manages events, but its original implementation is in very poor technical condition:

- No consistent architectural patterns.
- No recognizable Java coding standards.
- Inconsistent naming conventions, including the absence of basic camelCase conventions.
- Poor separation of responsibilities.
- Legacy implementation decisions that may not follow current Java practices.
- The original database schema was lost.

I have already invested significant effort in bringing this application back to life.

In particular, I manually reverse-engineered the database structure, reconstructed much of the schema, restored application functionality, and identified or recovered some hardcoded flags and business rules.

**My work is reflected in the Git history. There are eight commits after the initial commit.**

This history is important: it contains implementation decisions, database reconstruction work, fixes, and discoveries that must be understood before proposing further changes.

## Phase 1 – Repository and Domain Understanding

Do not modify any files during this phase.

### 1. Git history analysis

Review the complete Git history, starting from the initial commit through the latest commit.

There are eight commits after the initial commit. Analyze:

- What changed in each commit.
- Which original problems were addressed.
- Which database structures or relationships were reconstructed.
- Which assumptions or business rules were introduced.
- Which hardcoded flags or values were recovered.
- Whether subsequent commits corrected or superseded earlier implementations.

Pay particular attention to understanding the rationale behind my changes, rather than simply evaluating the final code.

### 2. Application architecture and code analysis

Build an understanding of the current application:

- Technology stack, framework versions, dependencies and build configuration.
- Application entry points and execution flow.
- Main modules, packages, classes and responsibilities.
- Existing architectural patterns, if any.
- Database access strategy and transaction management.
- Error handling and validation.
- Configuration management.
- Naming conventions and coding standards.
- Security and authentication, if applicable.

Identify dependencies between components and areas where responsibilities are mixed.

Do not assume that the current architecture is intentional or correct.

### 3. Database and SQL analysis

This is a particularly important part of the assessment.

Analyze all database-related code, including:

- SQL queries embedded in Java classes.
- Prepared statements and dynamically constructed SQL.
- Database access methods.
- Table relationships and inferred foreign keys.
- Joins, aggregations and filtering conditions.
- Stored procedures, functions, triggers or views, if present.
- Hardcoded database values and business flags.

Reconstruct a conceptual understanding of the database based on the actual application code and the work reflected in Git history.

Identify:
- What is known with high confidence.
- What is inferred from code.
- What remains uncertain.
- Potential inconsistencies between SQL queries and the reconstructed schema.

Do not silently change or reinterpret business rules.

### 4. Functional understanding

Identify the application's main business capabilities.

For each major functionality, document:

- Its purpose.
- Its execution flow.
- The relevant classes and methods.
- The database tables and queries involved.
- Dependencies on other functionalities.
- Known limitations or suspicious implementations.

The objective is to understand what the application actually does, not what a typical event-management application should do.

## Phase 2 – Technical Assessment and Modernization Proposal

Once the understanding phase is complete, provide a prioritized modernization proposal.

### 1. Technical debt assessment

Classify findings into meaningful categories:

- Architecture and design.
- Java standards and code quality.
- Database and SQL.
- Security.
- Error handling and reliability.
- Dependency and framework maintenance.
- Testing and maintainability.

For each finding, explain:
- Current situation.
- Why it matters.
- Potential impact.
- Recommended improvement.
- Estimated complexity.

Distinguish critical issues from cosmetic improvements.

### 2. Incremental modernization roadmap

I explicitly do NOT want a big-bang rewrite.

Propose a sequence of small, independently deliverable improvements.

Prioritize quick wins that provide measurable improvements without introducing unnecessary architectural complexity.

For example:
- Naming convention corrections.
- Package organization.
- Removing duplicated code.
- Extracting responsibilities from oversized classes.
- Improving SQL readability and maintainability.
- Centralizing hardcoded configuration or flags.
- Introducing basic automated tests.
- Improving error handling.
- Gradually introducing appropriate architectural patterns.

These are examples, not mandatory changes. Base the actual roadmap on repository evidence.

For each proposed iteration, include:

| Attribute | Description |
|---|---|
| Objective | What problem does it solve? |
| Scope | Which components are affected? |
| Benefit | Expected improvement |
| Risk | Potential regression or compatibility concerns |
| Complexity | Low / Medium / High |
| Validation | How to verify that behavior remains correct |

Prefer changes that can be reviewed, tested and committed independently.

### 3. Compatibility and regression considerations

This application has already required substantial manual recovery work.

Preserving existing functionality is a priority.

Explicitly identify:
- Existing behavior that must remain unchanged.
- Database assumptions that must not be broken.
- Potential regressions introduced by refactoring.
- Areas where tests or manual validation are needed before modifying code.

Do not recommend framework upgrades or major dependency changes without first assessing their compatibility and actual value.

## Expected Deliverables

Produce the following documentation:

1. **Repository Overview:** Technology stack, architecture, modules and execution flow.
2. **Git History Analysis:** A chronological explanation of the eight commits after the initial commit.
3. **Database Understanding:** Reconstructed conceptual schema, relationships, important SQL queries and business rules.
4. **Functional Inventory:** Main application capabilities and their implementation.
5. **Technical Debt Assessment:** Prioritized findings with supporting code references.
6. **Modernization Roadmap:** Small, incremental iterations ordered by value, risk and complexity.

Use actual file paths, class names, method names and line references whenever possible.

Clearly distinguish facts, assumptions and recommendations.

## Important Constraints

- Do not modify source code, database scripts, configuration files or dependencies during this assessment.
- Do not generate speculative implementations.
- Do not introduce architectural patterns simply because they are considered best practices.
- Do not assume that reconstructed database structures are necessarily identical to the original schema.
- Preserve the business logic and recovered behavior unless a concrete defect is demonstrated.
- Avoid unnecessary complexity and overengineering.

**The first objective is understanding. The second is proposing improvements. Implementation will be handled in subsequent, explicitly approved iterations.**
