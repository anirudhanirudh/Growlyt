# Growlyt Backend

AI-Powered Digital Marketing Department in a Box - Backend API

## Technology Stack

- **Java**: 21
- **Framework**: Spring Boot 3.2
- **Database**: PostgreSQL 16 + Flyway migrations
- **Cache**: Redis 7
- **Queue**: RabbitMQ 3
- **Object Storage**: MinIO (S3-compatible)
- **Monitoring**: Prometheus + Grafana + Loki + Jaeger

## Prerequisites

- Java 21 JDK
- Maven 3.9+
- Docker & Docker Compose

## Getting Started

### 1. Start Infrastructure Services

```bash
# From the project root
docker-compose up -d
```

### 2. Run the Application

```bash
cd growlyt-backend
./mvnw spring-boot:run
```

The application will start on http://localhost:8080

### 3. Access Services

| Service | URL | Credentials |
|---------|-----|-------------|
| API | http://localhost:8080 | - |
| Swagger UI | http://localhost:8080/swagger-ui.html | - |
| Prometheus | http://localhost:9090 | - |
| Grafana | http://localhost:3001 | admin / growlyt_dev_password |
| RabbitMQ | http://localhost:15672 | growlyt / growlyt_dev_password |
| MinIO Console | http://localhost:9001 | growlyt / growlyt_dev_password |
| Jaeger UI | http://localhost:16686 | - |
| MailHog | http://localhost:8025 | - |

## Project Structure

```
src/main/java/com/growlyt/
├── GrowlytApplication.java          # Main application entry point
├── config/                          # Configuration classes
│   ├── SecurityConfig.java          # Spring Security configuration
│   ├── JacksonConfig.java           # JSON serialization configuration
│   ├── CorsConfig.java              # CORS configuration
│   ├── RedisConfig.java             # Redis caching configuration
│   ├── AsyncConfig.java             # Async execution configuration
│   └── OpenApiConfig.java           # Swagger/OpenAPI configuration
├── common/                          # Shared utilities
│   ├── dto/                         # Data transfer objects
│   │   ├── ApiResponse.java         # Standard API response
│   │   ├── PagedResponse.java       # Paginated response
│   │   └── ErrorResponse.java       # Error response
│   ├── exception/                   # Exception classes
│   │   ├── GlobalExceptionHandler.java
│   │   ├── BusinessException.java
│   │   ├── ResourceNotFoundException.java
│   │   └── ValidationException.java
│   └── util/                        # Utility classes
│       ├── DateTimeUtil.java
│       └── SlugUtil.java
└── module/                          # Feature modules
    └── [per-module packages]
```

## API Documentation

API documentation is available at:
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## Testing

```bash
# Run unit tests
./mvnw test

# Run integration tests
./mvnw verify

# Run with coverage report
./mvnw verify -Pcoverage
```

## Building for Production

```bash
# Build JAR
./mvnw clean package -DskipTests

# Build Docker image
docker build -t growlyt/growlyt-backend:latest -f docker/Dockerfile .

# Run with Docker
docker run -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e DATABASE_URL=jdbc:postgresql://host:5432/growlyt \
  growlyt/growlyt-backend:latest
```

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| SPRING_PROFILES_ACTIVE | Active Spring profile | dev |
| DATABASE_URL | PostgreSQL connection URL | jdbc:postgresql://localhost:5432/growlyt |
| DATABASE_USERNAME | Database username | growlyt |
| DATABASE_PASSWORD | Database password | growlyt_dev_password |
| REDIS_HOST | Redis host | localhost |
| REDIS_PORT | Redis port | 6379 |
| JWT_SECRET | JWT signing secret | (dev secret) |
| MINIO_ENDPOINT | MinIO endpoint URL | http://localhost:9000 |

## License

Proprietary - Growlyt Platform
