# Backstage - Job Management API

A minimal Java 17 backend for managing asynchronous jobs.

## Quick Start

```bash
# Build and run
mvn compile exec:java

# Server starts on http://localhost:8080
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/health` | Health check |
| POST | `/jobs` | Create a new job |
| GET | `/jobs/{jobId}` | Get job status |

### Examples

```bash
# Health check
curl http://localhost:8080/health

# Create a job
curl -X POST http://localhost:8080/jobs
# Returns: { "jobId": "uuid-here" }

# Check job status
curl http://localhost:8080/jobs/{jobId}
# Returns: { "jobId": "...", "status": "PENDING|RUNNING|COMPLETED|FAILED" }
```

## Project Structure

```
src/main/java/com/example/
├── App.java                    # HTTP server & routing
├── Job.java                    # Job domain model
├── JobStatus.java              # Status enum (PENDING, RUNNING, COMPLETED, FAILED)
├── JobRepository.java          # Storage interface (abstraction)
├── InMemoryJobRepository.java  # In-memory implementation
└── JobService.java             # Business logic
```

## Architecture

This project follows **Dependency Inversion Principle**:

```
┌─────────────────────────────────────────────────────┐
│                    JobService                        │
│              (high-level business logic)             │
│                        │                             │
│                        ▼                             │
│               JobRepository                          │
│                 (interface)                          │
│                        │                             │
│                        ▼                             │
│           InMemoryJobRepository                      │
│            (low-level detail)                        │
└─────────────────────────────────────────────────────┘
```

- **JobRepository** — Pure interface defining storage contract
- **InMemoryJobRepository** — Concrete implementation (swappable)
- **JobService** — Business logic depending only on the abstraction

To switch storage (e.g., to PostgreSQL), create `JdbcJobRepository implements JobRepository` and inject it.

## Testing

Run the test script:

```bash
./test-api.sh
```

Or manually:

```bash
# Create a job and watch status change
JOB_ID=$(curl -s -X POST http://localhost:8080/jobs | grep -o '"jobId": "[^"]*"' | cut -d'"' -f4)
echo "Created: $JOB_ID"

# Check immediately (PENDING or RUNNING)
curl http://localhost:8080/jobs/$JOB_ID

# Wait 3+ seconds, check again (COMPLETED)
sleep 4 && curl http://localhost:8080/jobs/$JOB_ID
```

## Requirements

- Java 17+
- Maven 3.6+

## License

MIT
