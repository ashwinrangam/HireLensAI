# HireLens Backend

Spring Boot multi-module backend for the HireLens AI platform. Domain logic is split into modules so teams can develop features in parallel while sharing common utilities and response models.

## Prerequisites

- **Java 17+** (required for Spring Boot 3.x)
- **JAVA_HOME** set to your JDK installation (e.g. `C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot` on Windows)
- **Maven 3.9+** (or use the included Maven Wrapper)
- **Docker Desktop** (for local infrastructure via Docker Compose)

## Modules

| Module | Description |
|--------|-------------|
| `common` | Shared utilities, exceptions, constants, and API response models |
| `auth` | Authentication and authorization |
| `candidate` | Candidate profiles and workflows |
| `employer` | Employer accounts and management |
| `jobs` | Job postings and applications |
| `ai` | AI-powered features |
| `search` | Search and discovery |
| `integration` | Third-party integrations |
| `app` | Runnable Spring Boot application |

Each domain module follows the standard package layout:

```
controller/
service/
repository/
dto/
entity/
config/
```

## Build

From the `backend` directory:

```bash
# Using Maven Wrapper (recommended)
./mvnw clean install

# Windows
mvnw.cmd clean install

# Using a globally installed Maven
mvn clean install
```

## Run locally (without Docker infrastructure)

```bash
# Using Maven Wrapper
./mvnw spring-boot:run -pl app

# Windows
mvnw.cmd spring-boot:run -pl app

# Run the packaged JAR
java -jar app/target/app-0.0.1-SNAPSHOT.jar
```

The API starts on **http://localhost:8080**.

## Local infrastructure (Docker Compose)

Local platform dependencies (PostgreSQL, Redis, OpenSearch, MinIO) run via Docker Compose so the backend team gets a consistent development environment.

### 1. Configure environment

```bash
cp .env.example .env
```

Edit `.env` if you need to change ports or credentials. All variables are documented in `.env.example`.

### 2. Start everything (infra + backend)

```bash
docker compose up -d --build
```

This starts:

| Service | Purpose | Host port |
|---------|---------|-----------|
| `postgres` | Primary database | 5432 |
| `redis` | Cache / sessions | 6379 |
| `opensearch` | Search indexing | 9200 |
| `minio` | Object storage (resumes/documents) | 9000 (API), 9001 (console) |
| `backend` | Spring Boot API | 8080 |

Services share the `hirelens-net` Docker network. The backend container uses the `docker` Spring profile and connects to services by container name.

### 3. Start infrastructure only

Run the backend on your host against Dockerized services:

```bash
docker compose up -d postgres redis opensearch minio minio-init
```

Create a `.env` (or export variables) with host-facing values:

```env
POSTGRES_HOST=localhost
REDIS_HOST=localhost
OPENSEARCH_HOST=localhost
MINIO_ENDPOINT=http://localhost:9000
SPRING_PROFILES_ACTIVE=docker
```

Then start the app:

```bash
# Windows PowerShell
$env:SPRING_PROFILES_ACTIVE="docker"
$env:POSTGRES_HOST="localhost"
$env:REDIS_HOST="localhost"
$env:OPENSEARCH_HOST="localhost"
$env:MINIO_ENDPOINT="http://localhost:9000"
mvnw.cmd spring-boot:run -pl app
```

### 4. Shutdown

```bash
docker compose down
```

Remove volumes (reset all local data):

```bash
docker compose down -v
```

### Docker build only

```bash
docker compose build backend
```

## Health checks

| Endpoint | Description |
|----------|-------------|
| `GET /api/v1/health` | Application health (JSON) |
| `GET /api/v1/health/infrastructure` | Postgres, Redis, OpenSearch, MinIO connectivity (docker profile) |
| `GET /actuator/health` | Spring Actuator aggregate health |
| `GET /actuator/health/readiness` | Readiness probe (includes DB, Redis, OpenSearch, MinIO when docker profile is active) |

Examples:

```bash
curl http://localhost:8080/api/v1/health
curl http://localhost:8080/api/v1/health/infrastructure
curl http://localhost:8080/actuator/health
```

## Environment variables

See `.env.example` for the full list. Key variables:

| Variable | Description | Default |
|----------|-------------|---------|
| `POSTGRES_HOST` | PostgreSQL host | `postgres` (in Compose) |
| `POSTGRES_PORT` | PostgreSQL port | `5432` |
| `POSTGRES_DB` | Database name | `hirelens` |
| `POSTGRES_USER` | Database user | `hirelens` |
| `POSTGRES_PASSWORD` | Database password | `hirelens_dev` |
| `REDIS_HOST` | Redis host | `redis` |
| `REDIS_PORT` | Redis port | `6379` |
| `OPENSEARCH_HOST` | OpenSearch host | `opensearch` |
| `OPENSEARCH_PORT` | OpenSearch port | `9200` |
| `OPENSEARCH_INDEX` | Search index name | `hirelens-search` |
| `MINIO_ENDPOINT` | MinIO API URL | `http://minio:9000` |
| `MINIO_ACCESS_KEY` | MinIO access key | `minioadmin` |
| `MINIO_SECRET_KEY` | MinIO secret key | `minioadmin` |
| `MINIO_BUCKET` | Document upload bucket | `hirelens-documents` |
| `SPRING_PROFILES_ACTIVE` | Spring profile | `docker` (in Compose) |

## Dependencies

- Spring Web
- Spring Validation
- Spring Actuator
- Spring Security (placeholder configuration; endpoints currently open for local development)
- Spring Data JPA + PostgreSQL (docker profile)
- Spring Data Redis (docker profile)
- MinIO Java SDK (docker profile)
- OpenSearch via REST client (docker profile)

## Project structure

```
backend/
├── pom.xml                 # Parent POM
├── Dockerfile              # Backend container image
├── docker-compose.yml      # Local infrastructure stack
├── .env.example            # Environment variable template
├── observability/
│   ├── prometheus/         # Prometheus scrape config
│   └── grafana/            # Grafana provisioning + dashboards
├── common/
├── auth/
├── candidate/
├── employer/
├── jobs/
├── ai/
├── search/
├── integration/
└── app/                    # Bootstrap module
```

## CI/CD (GitHub Actions)

Workflows live in `.github/workflows/`:

| Workflow | Trigger | Purpose |
|----------|---------|---------|
| **Backend CI** | PRs and pushes to `main` / `develop` | Spotless format check, Maven build, unit tests, module compile verification, Docker build |
| **Deploy Preview** | Pull requests to `main` / `develop` | Builds preview image, creates deployment status, posts preview URL to the PR |

### Required PR checks

Configure branch protection so these jobs from **Backend CI** are required:

- `Lint & Format`
- `Build & Test`
- `Docker Build`

See [docs/BRANCH_PROTECTION.md](docs/BRANCH_PROTECTION.md) for setup instructions, secrets, and local CI parity commands.

### Run CI checks locally

```bash
./mvnw spotless:check
./mvnw clean verify
docker build -t hirelens-backend:local .
```

Apply formatting fixes:

```bash
./mvnw spotless:apply
```

### Preview deployment secrets

| Secret | Description |
|--------|-------------|
| `PREVIEW_BASE_URL` | Optional base URL for preview environments |
| `PREVIEW_DEPLOY_WEBHOOK_URL` | Optional webhook to promote preview builds |

Preview deployments use the `preview` Spring profile (`application-preview.yml`) — non-production configuration without production credentials.

## Authentication

JWT-based authentication with refresh tokens and role-based access control.

### API endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/signup` | Register (`CANDIDATE` or `EMPLOYER_ADMIN` only) |
| POST | `/api/auth/login` | Login and receive access + refresh tokens |
| POST | `/api/auth/refresh-token` | Exchange refresh token for new access token |
| POST | `/api/auth/logout` | Revoke refresh token |
| POST | `/api/auth/forgot-password` | Password reset placeholder |

### Roles

- `CANDIDATE`
- `EMPLOYER_ADMIN`
- `RECRUITER`
- `ADMIN`

Protected routes require `Authorization: Bearer <access_token>`. Example RBAC rules:

- `/api/v1/candidate/**` — Candidate or Admin
- `/api/v1/employer/**` — Employer Admin, Recruiter, or Admin
- `/api/v1/admin/**` — Admin only

### Configuration

| Variable | Default | Description |
|----------|---------|-------------|
| `JWT_SECRET` | (dev default) | HMAC signing secret — **must override in production** |
| `JWT_ACCESS_EXPIRY` | `15m` | Access token lifetime |
| `JWT_REFRESH_EXPIRY` | `7d` | Refresh token lifetime |

### OpenAPI / Swagger

Interactive docs: **http://localhost:8080/swagger-ui.html**

## Observability

Metrics, structured logs, and distributed traces are configured for local development and future production use.

### Stack (Docker Compose)

| Service | URL | Purpose |
|---------|-----|---------|
| **Prometheus** | http://localhost:9090 | Scrapes `/actuator/prometheus` from the backend |
| **Grafana** | http://localhost:3000 | Dashboards (default login: `admin` / `admin`) |
| **Jaeger** | http://localhost:16686 | Trace visualization (OpenTelemetry OTLP) |

Start the full stack including observability:

```bash
docker compose up -d --build
```

### Metrics (Prometheus)

Actuator exposes Prometheus metrics at:

```bash
curl http://localhost:8080/actuator/prometheus
```

Available metrics include JVM memory/GC, HTTP server requests, and Spring Boot application tags.

Prometheus scrape config: `observability/prometheus/prometheus.yml` (targets `backend:8080`).

### Grafana dashboard

On first launch, Grafana auto-provisions:

- **Prometheus** data source (`http://prometheus:9090`)
- **HireLens Backend Overview** dashboard (`observability/grafana/dashboards/hirelens-backend-overview.json`)

Panels cover service health, JVM heap, HTTP request rate, average latency, and server errors.

### Tracing (OpenTelemetry)

- Micrometer tracing with OpenTelemetry bridge exports spans to Jaeger via OTLP HTTP
- Incoming API requests are traced automatically
- Response headers for correlation:
  - `X-Request-Id` — generated or forwarded per request
  - `X-Trace-Id` — OpenTelemetry trace ID

Configure the OTLP endpoint with `OTEL_EXPORTER_OTLP_ENDPOINT` (default in Compose: `http://jaeger:4318/v1/traces`).

### Structured logging

With the `docker` or `preview` profile, logs are emitted as JSON to stdout with:

| Field | Description |
|-------|-------------|
| `@timestamp` | Log timestamp |
| `service` | Application name (`hirelens-backend`) |
| `level` | Log level |
| `message` | Log message |
| `traceId` | OpenTelemetry trace ID (when available) |
| `requestId` | Request correlation ID from `X-Request-Id` |
| stack trace | Exception details on error logs |

Example (Docker logs):

```bash
docker compose logs -f backend
```

Outside Docker, logs use a plain-text format with `requestId` and `traceId` in the pattern.

### Observability environment variables

See `.env.example` for `PROMETHEUS_PORT`, `GRAFANA_PORT`, `GRAFANA_ADMIN_USER`, `GRAFANA_ADMIN_PASSWORD`, `JAEGER_UI_PORT`, and OpenTelemetry settings.

## OpenSearch note (Windows / Docker Desktop)

If OpenSearch fails to start, increase `vm.max_map_count` in Docker Desktop settings or WSL2. On Linux hosts:

```bash
sudo sysctl -w vm.max_map_count=262144
```
