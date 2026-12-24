# Eventos FISI

Academic event management. A 2006 university project that I found in my files and decided to bring back to life; it is now being modernized step by step.

**Status:** speakers can register, log in and upload their file, and attendees can register, log in and see the conference list (Phases 1 to 4). This covers everything that worked in the original application, which stays in `legacy/` until the final clean-up. See the [plan](docs/architecture.md#4-plan).

## Requirements

Java 21, Maven and Docker.

## Run

```bash
mvn spring-boot:run
```

Then open http://localhost:8080. This also starts PostgreSQL from `compose.yaml` on port 5432.

## Test and package

```bash
mvn test      # uses its own temporary PostgreSQL container
mvn package   # target/eventos-fisi.jar
```

The packaged application takes its settings from the environment:

| Variable | Example |
|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/eventos_fisi` |
| `SPRING_DATASOURCE_USERNAME` | `eventos_fisi` |
| `SPRING_DATASOURCE_PASSWORD` | |
| `EVENTOSFISI_UPLOAD_DIR` | `/var/lib/eventos-fisi/uploads` (default: `uploads` in the working directory) |

Back up the upload folder together with the database.

## Documentation

- [Architecture, decisions, plan and endpoints](docs/architecture.md)
- [Database](docs/database.md)
