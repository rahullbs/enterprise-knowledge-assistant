# Enterprise Knowledge Assistant

Enterprise Knowledge Assistant is a secure Retrieval-Augmented Generation (RAG) platform for enterprise document intelligence. Authenticated users upload PDF, DOCX, and TXT documents; the platform extracts and embeds their content asynchronously; then owner-scoped semantic search and grounded chat deliver cited answers through Amazon Bedrock.

## Capabilities

- JWT authentication with rotating refresh tokens and `USER` / `ADMIN` roles
- Validated document upload, S3-compatible object storage, and PostgreSQL metadata
- Kafka-driven extraction, chunking, embedding, and pgvector persistence
- Amazon Titan Embeddings V2 and Amazon Nova chat via Amazon Bedrock
- Cosine-similarity search with top-K, thresholds, and metadata filters
- Grounded RAG answers with source citations
- Redis caching for search, chat, and session summaries
- Prometheus-ready Micrometer metrics and Actuator health endpoints

## Architecture

The application follows clean-architecture boundaries: API delivery, application services, persistence, and cloud integrations are separated behind focused interfaces. The asynchronous ingestion path prevents uploads from waiting for text extraction or Bedrock requests.

See the [system architecture](docs/diagrams/system-architecture.mmd), [document upload sequence](docs/diagrams/sequence-document-upload.mmd), and [RAG flow](docs/diagrams/rag-flow.mmd).

## Repository structure

```text
src/main/java/com/enterprise/knowledge/
├── bedrock/       Bedrock LLM integration
├── cache/         Redis keys, sessions, and invalidation
├── config/        Spring, AWS, Redis, Kafka, and OpenAPI configuration
├── controller/    REST API endpoints
├── dto/           Immutable API contracts
├── embedding/     Chunking and embedding abstractions
├── entity/        JPA domain entities
├── messaging/     Kafka topics, events, producers, and consumers
├── repository/    JPA and pgvector persistence access
├── retrieval/     Vector search contracts and RAG prompt construction
├── security/      JWT authentication and authorization
├── service/       Application use cases
├── storage/       S3-compatible object storage abstraction
└── validation/    Upload validation
src/main/resources/
├── db/migration/  Flyway migrations
├── application.yml
├── application-local.yml
└── application-aws.yml
docs/
├── diagrams/      Mermaid architecture diagrams
└── postman/       Importable Postman collection
```

## Prerequisites

- JDK 21
- Maven 3.9+
- Docker Desktop
- AWS credentials with Bedrock model access for embedding and chat operations

## Quick start

1. Copy `.env.example` to `.env` as a local configuration reference and set a unique Base64-encoded `JWT_SECRET`. Export the required values in your shell before running `mvn spring-boot:run`; the Docker Compose application service supplies local dependency endpoints directly.
2. Start the local services:

   ```bash
   docker compose up -d postgres redis zookeeper kafka localstack prometheus
   ```

3. Start the application:

   ```bash
   mvn spring-boot:run
   ```

4. Open the chat client at `http://localhost:8080/` or Swagger UI at `http://localhost:8080/swagger-ui.html`.

The local profile uses PostgreSQL at port `5432`, Redis at `6379`, Kafka at `9092`, LocalStack S3 at `4566`, and Prometheus at `9090`. It defaults to real Amazon Bedrock for AI calls; provide AWS credentials and model access before uploading documents for full processing.

To run the entire stack, including the application container:

```bash
docker compose up --build
```

## Configuration

`application-local.yml` is the default development profile. `application-aws.yml` accepts production connection details from environment variables and is suitable for RDS PostgreSQL, ElastiCache Redis, MSK, Amazon S3, and Bedrock.

| Variable | Purpose |
| --- | --- |
| `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD` | PostgreSQL connection |
| `REDIS_HOST`, `REDIS_PORT` | Redis connection |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka bootstrap address |
| `AWS_REGION`, `AWS_S3_BUCKET` | AWS region and document bucket |
| `AWS_S3_ENDPOINT`, `AWS_S3_PATH_STYLE_ACCESS` | LocalStack/S3-compatible storage |
| `BEDROCK_CHAT_MODEL`, `BEDROCK_EMBEDDING_MODEL` | Bedrock model IDs |
| `JWT_SECRET` | Base64-encoded HMAC key; unique per environment |

See [.env.example](.env.example) for the complete list.

## API

| Area | Endpoint |
| --- | --- |
| Authentication | `POST /api/v1/auth/register`, `/login`, `/refresh` |
| Documents | `POST /api/v1/documents`, `GET /api/v1/documents/{documentId}` |
| Semantic search | `POST /api/v1/search` |
| RAG chat | `POST /api/v1/chat` |
| Built-in chat client | `GET /` |
| OpenAPI | `GET /api-docs`, `GET /swagger-ui.html` |
| Health | `GET /actuator/health` |
| Prometheus | `GET /actuator/prometheus` |

Import [Enterprise Knowledge Assistant.postman_collection.json](docs/postman/Enterprise%20Knowledge%20Assistant.postman_collection.json) into Postman to exercise the API.

## Testing

Run the complete test suite with:

```bash
mvn test
```

Tests use JUnit 5, Mockito, Spring Test, and Testcontainers. The pgvector integration test starts a `pgvector/pgvector` PostgreSQL container and skips automatically when Docker is unavailable.

## AWS deployment

Build and publish the application image, then deploy it to ECS, EKS, or another container platform. Use the `aws` profile and supply managed service endpoints through environment variables. Grant the workload identity least-privilege access to its S3 bucket and the configured Bedrock models. Run Flyway migrations as part of the deployment release process before shifting traffic.

## Observability

Prometheus scrapes `/actuator/prometheus`. Important metrics include `http_server_requests`, `knowledge_database_latency`, `knowledge_embedding_latency`, `knowledge_chat_latency`, and `knowledge_cache_hit_ratio`.

## Screenshots

Add deployment-specific screenshots here for Swagger UI, the chat client, Prometheus dashboards, and operational alerts.

## Future enhancements

- Conversation persistence and multi-turn chat history
- Per-document access-control lists and organization tenancy
- Hybrid keyword/vector search with re-ranking
- Asynchronous document deletion and retention policies
- Streaming responses for chat
- Dead-letter topics and operational replay tooling

## License

This project is distributed under the [MIT License](LICENSE).
