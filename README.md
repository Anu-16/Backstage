# Backstage - Job Management API

A minimal Java 17 backend for managing asynchronous jobs. Storage can be **PostgreSQL** or **in-memory**.

## Quick start

```bash
mvn compile exec:java
```

Server listens on **http://localhost:8080**.

## Configuration

Copy `.env.example` to `.env` (optional; defaults match local Docker Postgres).

| Variable | Values | Description |
|----------|--------|-------------|
| `STORAGE` | `postgres` (default), `memory` | Where jobs are stored |
| `DB_URL` | JDBC URL | e.g. `jdbc:postgresql://localhost:5432/backstage` |
| `DB_USER` | string | Postgres user |
| `DB_PASSWORD` | string | Postgres password |

`.env` is gitignored; use `.env.example` as a template.

## PostgreSQL schema

Create the table once (e.g. in `psql`):

```sql
CREATE TABLE IF NOT EXISTS jobs (
  id     TEXT PRIMARY KEY,
  status TEXT NOT NULL
);
```

## API

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/health` | Health check |
| POST | `/jobs` | Create a job |
| GET | `/jobs/{jobId}` | Job status |

```bash
curl http://localhost:8080/health
curl -X POST http://localhost:8080/jobs
curl http://localhost:8080/jobs/<jobId>
```

## Project layout

```
src/main/java/com/example/
├── App.java                   # HTTP server, wiring, env
├── Job.java
├── JobStatus.java
├── JobRepository.java
├── InMemoryJobRepository.java
├── PostgresJobRepository.java
└── JobService.java
```

## Architecture

`JobService` depends on `JobRepository`. `App` picks the implementation from `STORAGE` and injects it.

## Docker Postgres

```bash
docker compose up -d
```

Defaults: database `backstage`, user/password `postgres`, port `5432`.

```bash
docker compose down
```

## Testing

```bash
./test-api.sh
```

## Requirements

- Java 17+
- Maven 3.6+
- Docker (optional) — for Postgres

## License

MIT
