# Eventos FISI

Academic event management. A 2006 university project that I found in my files and decided to bring back to life, now rebuilt with Spring Boot, PostgreSQL and plain JavaScript.

**What it does:** speakers can register, log in and upload their file, and attendees can register, log in and see the conference list. This is everything that worked in the original application, whose source is in the Git history (commit `8361bb1` and earlier). Its database schema is in `db/`.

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

- [Architecture, decisions and endpoints](docs/architecture.md)
- [Database](docs/database.md)
