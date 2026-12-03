# Sift

Scaffold for a Java RAG application. Dependencies, configuration, and package structure are in place. Document upload, ingestion, retrieval, and chat are not implemented.

## Prerequisites

- Docker
- JDK 21 (the Gradle toolchain can download one)
- Node.js 22 or newer

## Run

From the repository root:

```bash
cp .env.example .env
cp frontend/.env.example frontend/.env.local
docker compose up -d
```

Wait until Postgres, Kafka, MinIO, and Redis are healthy (`docker compose ps`).

In a second terminal, start the API on port 8080:

```bash
cd backend
./gradlew :api-service:bootRun --args='--spring.profiles.active=local'
```

In a third terminal, start the ingestion worker on port 8081:

```bash
cd backend
./gradlew :ingestion-worker:bootRun --args='--spring.profiles.active=local'
```

In a fourth terminal, start the frontend:

```bash
cd frontend
npm install
npm run dev
```

- API health: http://localhost:8080/actuator/health
- Worker health: http://localhost:8081/actuator/health
- Frontend: http://localhost:3000

The Compose file pins the local service credentials (`sift` / `sift` for Postgres, `minioadmin` / `minioadmin` for MinIO). It does not read `POSTGRES_USER` from the shell, because that variable is often already set and would initialize Postgres as a different role. Docker Compose reads `.env` for the other substitutions. The Spring Boot processes do not. The `local` profile points them at `127.0.0.1` on the published ports. To use environment variables instead, export the `DATABASE_*`, `KAFKA_BOOTSTRAP_SERVERS`, `REDIS_*`, `S3_*`, and `OPENAI_API_KEY` values from `.env.example` and omit the profile.

If startup reports `role "sift" does not exist`, or Redis is not the Compose instance, another Postgres or Redis is already listening on `127.0.0.1:5432` or `127.0.0.1:6379`. Change the host side of those port mappings in `docker-compose.yml` and the matching values in the `local` profile.

Spring AI is on the classpath, and model auto-configuration is turned off (`spring.ai.model.*=none`) so the apps start without calling OpenAI. Remove those settings when you implement chat and embeddings, and set `OPENAI_API_KEY`.

Flyway runs only in `api-service`. The single migration enables the `vector` extension and creates no tables. The ingestion worker uses the same database and does not migrate it.

## Architecture

Planned flow, not implemented:

1. A person uploads a document from the `/upload` page.
2. The API stores the file in MinIO and inserts a document row in Postgres.
3. The API publishes a Kafka event for that document.
4. The ingestion worker consumes the event, extracts the text, splits it into chunks, embeds the chunks, and writes the vectors to Postgres with pgvector.
5. A query endpoint embeds the question, retrieves nearby chunks, and sends the question plus those chunks to the LLM.

The UI routes are `/` (document list), `/upload`, and `/chat`. Each page currently renders its title only.

## Layout

- `backend/common` — shared DTO and event records
- `backend/api-service` — Spring Boot API, port 8080
- `backend/ingestion-worker` — Spring Boot worker, port 8081, actuator only
- `frontend` — Next.js App Router
- `docker-compose.yml` — Postgres with pgvector, Kafka in KRaft mode, MinIO, and Redis. The official `minio/minio` image is no longer anonymously pullable, so Compose uses the last public Bitnami MinIO image.

## Checks

```bash
cd backend && ./gradlew build
cd frontend && npm run lint && npm run format:check && npm run build
```

Spotless formats the Java sources (`./gradlew spotlessApply`). Prettier formats the frontend (`npm run format`).
