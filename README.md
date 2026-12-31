# Eventos FISI

[![Build](https://github.com/cesardl/academic-event-mgmt/actions/workflows/build.yml/badge.svg)](https://github.com/cesardl/academic-event-mgmt/actions/workflows/build.yml) [![Quality Gate](https://sonarcloud.io/api/project_badges/measure?project=pe.edu.unmsm.fisi.eventos&metric=alert_status)](https://sonarcloud.io/dashboard?id=pe.edu.unmsm.fisi.eventos) [![Coverage](https://sonarcloud.io/api/project_badges/measure?project=pe.edu.unmsm.fisi.eventos&metric=coverage)](https://sonarcloud.io/component_measures?id=pe.edu.unmsm.fisi.eventos&metric=coverage)

Academic event management. A 2006 university project that I found in my files and decided to bring back to life, now rebuilt with Spring Boot, PostgreSQL and plain JavaScript.

**What it does:** the landing page shows the upcoming events. Speakers can register, log in, and upload and download their file, and attendees can register, log in and see the complete conference list. This covers everything that worked in the original application, whose source is in the Git history (commit `8361bb1` and earlier). Its database schema is `db/eventos_fisi_schema.sql`.

## Requirements

Java 21, Maven and Docker.

## Run

```bash
git clone https://github.com/cesardl/academic-event-mgmt.git
cd academic-event-mgmt
cp .env.example .env          # local settings
docker compose up -d --wait   # PostgreSQL and the file server
mvn spring-boot:run           # http://localhost:8288
```

`compose.yaml` defines both containers. They are independent of the application: they keep running when it stops, and start again with Docker.

### Development database

PostgreSQL 18, in the container `eventos-fisi-postgres`. `mvn spring-boot:run` finds it without any settings. For an IDE or another client:

| | |
|---|---|
| URL | `jdbc:postgresql://localhost:5432/eventos_fisi` |
| User | `eventos_fisi` |
| Password | `local-only` (this container only accepts connections from your own computer) |

```bash
docker exec -it eventos-fisi-postgres psql -U eventos_fisi   # SQL console
docker compose stop                                          # stop both containers, keeping the data
docker compose down -v                                       # delete both with all their data
```

The application creates and updates the tables when it starts. They are empty except for the attendee types. To add fictitious speakers, attendees and events, start the application once and run `db/sample-data.sql`, from your database client or with:

```bash
docker exec -i eventos-fisi-postgres psql -U eventos_fisi -1 -v ON_ERROR_STOP=1 < db/sample-data.sql
```

In PowerShell, which has no `<`, write that command between quotes after `cmd /c`. The accounts and their passwords are listed at the top of the file. It is for local databases only. Load it again whenever the sample events are in the past: it moves them to new dates and leaves existing accounts alone.

### File server

An SFTP server ([atmoz/sftp](https://github.com/atmoz/sftp)), in the container `eventos-fisi-sftp`. The user, password and port come from `.env`. Files are kept in the volume `speaker-files`, so they survive if the container is deleted and created again. Other containers reach it as `sftp:22`; port 2222 only accepts connections from your own computer.

```bash
docker exec eventos-fisi-sftp ls -l /home/eventos_fisi/files   # list the files
```

## Test and package

```bash
mvn test      # uses its own temporary PostgreSQL and SFTP containers
mvn verify    # also builds target/eventos-fisi.jar and the coverage report in target/site/jacoco
```

The packaged application (`java -jar target/eventos-fisi.jar`) does not read `compose.yaml`. It takes its settings from environment variables:

| Variable | Example |
|---|---|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/eventos_fisi` |
| `SPRING_DATASOURCE_USERNAME` | `eventos_fisi` |
| `SPRING_DATASOURCE_PASSWORD` | |
| `SFTP_HOST`, `SFTP_PORT` | `sftp`, `22` (default: `localhost`, `2222`) |
| `SFTP_USERNAME`, `SFTP_PASSWORD` | |
| `SERVER_ADDRESS` | `0.0.0.0` to accept other computers (default: `127.0.0.1`). Passwords travel with the requests, so put HTTPS in front |

Speaker files go to the folder `files` of that SFTP server, never to the disk of the application. Back them up together with the database.

### Everything in Docker

The profile `app` adds the application as a third container. It uses port 8288, so stop any other copy first.

```bash
mvn package                                      # builds the JAR that goes into the image
docker compose --profile app up -d --build --wait
docker compose --profile app down                # deletes the containers and keeps the data
```

### From other devices

Port 8288 only accepts connections from this computer. Other devices in the Tailscale network open <https://events.lab.cesardl.dev>. HTTPS comes from an Nginx gateway, kept outside this repository, which expects the application on that port, whether it runs in Docker or not.

## Code analysis

The Sonar settings are in `pom.xml` and point to [SonarQube Cloud](https://sonarcloud.io/project/overview?id=pe.edu.unmsm.fisi.eventos). Pass the token on the command line or in the `SONAR_TOKEN` variable; never write it to a file in the repository.

```bash
mvn clean verify sonar:sonar -Dsonar.token=<SonarQube Cloud token>
mvn clean verify sonar:sonar -Dsonar.host.url=http://localhost:9000 -Dsonar.token=<local token>   # local server
```

The front end is analyzed but left out of the coverage figure, because it has no automated tests.

## CI/CD

GitHub Actions, in `.github/workflows/build.yml`:

| When | What |
|---|---|
| Push to `main`, or a pull request | Builds, tests, sends the analysis to Sonar and keeps the JAR as an artifact of the run |
| Push to `main` | Also submits the dependency graph, so that Dependabot sees transitive dependencies |
| Push of a tag such as `v2.0.0` | Builds, tests and publishes the JAR as a GitHub release |

The Sonar step needs the `SONAR_TOKEN` repository secret and is skipped without it. Nothing is deployed to a server.

## Documentation

- [Architecture, decisions and endpoints](docs/architecture.md)
- [Database](docs/database.md)
