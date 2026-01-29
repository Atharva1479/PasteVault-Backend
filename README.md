# PasteVault - Backend API

A secure, lightweight Pastebin-like REST API built with Spring Boot. Create and share text pastes with optional expiration and view limits.

## Features

- Create text pastes with shareable URLs
- Optional time-based expiry (TTL)
- Optional view count limits
- Atomic view counting (concurrency-safe)
- Rate limiting (100 requests/minute per IP)
- XSS protection for HTML rendering
- Deterministic time testing support

## Tech Stack

- **Framework:** Spring Boot 4.0.2
- **Language:** Java 17
- **Database:** PostgreSQL
- **ORM:** Spring Data JPA / Hibernate
- **Security:** Spring Security
- **Rate Limiting:** Bucket4j

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/healthz` | Health check |
| `POST` | `/api/pastes` | Create a paste |
| `GET` | `/api/pastes/{id}` | Get paste (JSON) |
| `GET` | `/p/{id}` | View paste (HTML) |

### Create Paste

```bash
POST /api/pastes
Content-Type: application/json

{
  "content": "Hello World",
  "ttl_seconds": 3600,
  "max_views": 10
}
```

**Response:**
```json
{
  "id": "a7Bx9kLm",
  "url": "https://your-domain.com/p/a7Bx9kLm"
}
```

### Get Paste

```bash
GET /api/pastes/{id}
```

**Response:**
```json
{
  "content": "Hello World",
  "remaining_views": 9,
  "expires_at": "2026-01-30T12:00:00Z"
}
```

## Running Locally

### Prerequisites

- Java 17+
- PostgreSQL database
- Maven (or use included wrapper)

### Setup

1. **Clone the repository:**
   ```bash
   git clone https://github.com/your-username/pastevault-backend.git
   cd pastevault-backend
   ```

2. **Create PostgreSQL database:**
   ```sql
   CREATE DATABASE pastebin;
   ```

3. **Set environment variables:**
   ```bash
   export DATABASE_URL="jdbc:postgresql://localhost:5432/pastebin"
   export DATABASE_USERNAME="postgres"
   export DATABASE_PASSWORD="your_password"
   export CORS_ORIGINS="http://localhost:3000"
   export TEST_MODE="true"
   export JWT_SECRET="your-secret-key"
   export JWT_EXPIRATION_MS="86400000"
   ```

4. **Run the application:**
   ```bash
   ./mvnw spring-boot:run
   ```

5. **Verify:**
   ```bash
   curl http://localhost:8080/api/healthz
   # {"ok": true}
   ```

## Persistence Layer

### Database: PostgreSQL

PostgreSQL was chosen as the persistence layer for the following reasons:

1. **ACID Compliance:** Ensures data integrity for atomic view count operations
2. **Concurrent Access:** Handles multiple simultaneous requests safely with row-level locking
3. **Serverless Compatibility:** Works with Neon (serverless PostgreSQL) for free hosting
4. **Production Ready:** Battle-tested for production workloads

### Schema

```sql
CREATE TABLE pastes (
    id VARCHAR(12) PRIMARY KEY,
    content TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    expires_at TIMESTAMP,
    max_views INTEGER,
    view_count INTEGER DEFAULT 0,
    version BIGINT
);

CREATE INDEX idx_paste_expires_at ON pastes(expires_at);
```

### Atomic View Counting

View counts are incremented atomically using a single UPDATE query to prevent race conditions:

```sql
UPDATE pastes
SET view_count = view_count + 1
WHERE id = :id
  AND (expires_at IS NULL OR expires_at > :now)
  AND (max_views IS NULL OR view_count < max_views)
```

This ensures that concurrent requests cannot exceed the `max_views` limit.

## Design Decisions

### 1. Atomic Operations
Used database-level atomic updates instead of application-level locks to handle concurrent view counting safely.

### 2. Deterministic Time Testing
Supports `TEST_MODE=true` with `x-test-now-ms` header for deterministic expiry testing without waiting for real time to pass.

### 3. ID Generation
Uses 8-character alphanumeric IDs (62^8 ≈ 218 trillion combinations) with `SecureRandom` for collision resistance.

### 4. XSS Prevention
All paste content is HTML-escaped when rendered in the `/p/{id}` HTML view using Spring's `HtmlUtils.htmlEscape()`.

### 5. Rate Limiting
Implements per-IP rate limiting (100 req/min) using Bucket4j to prevent abuse.

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `DATABASE_URL` | JDBC PostgreSQL URL | *required* |
| `DATABASE_USERNAME` | Database username | *required* |
| `DATABASE_PASSWORD` | Database password | *required* |
| `CORS_ORIGINS` | Allowed CORS origins | `http://localhost:3000` |
| `TEST_MODE` | Enable test time header | `true` |
| `PORT` | Server port | `8080` |
| `JWT_SECRET` | JWT signing secret | *required* |
| `JWT_EXPIRATION_MS` | JWT expiration time | `86400000` |

## Deployment

### Docker

```bash
docker build -t pastevault-api .
docker run -p 8080:8080 --env-file .env pastevault-api
```

### Render

1. Connect GitHub repository
2. Select **Docker** runtime
3. Add environment variables
4. Deploy

