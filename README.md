# Auth Service - Authentication Microservice

Production-ready authentication microservice built with Java 21, Spring Boot 3.3, and Hexagonal Architecture.

## Architecture

```
src/main/java/com/fiscalbenefit/auth/
├── domain/                          # Domain layer (no framework dependencies)
│   ├── model/                       # Entities and value objects
│   │   ├── User.java
│   │   ├── Role.java
│   │   ├── AuthTokens.java
│   │   └── RefreshToken.java
│   ├── port/                        # Ports (interfaces)
│   │   ├── UserRepository.java
│   │   ├── RefreshTokenRepository.java
│   │   ├── TokenBlacklistRepository.java
│   │   ├── PasswordHasher.java
│   │   └── TokenProvider.java
│   ├── service/                     # Domain services
│   │   └── AuthDomainService.java
│   └── exception/                   # Domain exceptions
│       ├── UserAlreadyExistsException.java
│       ├── InvalidCredentialsException.java
│       ├── InvalidTokenException.java
│       └── UserDisabledException.java
├── application/                     # Application layer (use cases)
│   └── usecase/
│       ├── RegisterUseCase.java
│       ├── LoginUseCase.java
│       ├── RefreshTokenUseCase.java
│       ├── LogoutUseCase.java
│       └── ValidateTokenUseCase.java
├── infrastructure/                  # Infrastructure layer
│   ├── persistence/
│   │   ├── entity/                  # JPA entities
│   │   ├── repository/             # Spring Data repositories
│   │   └── adapter/                # Port implementations
│   ├── security/
│   │   ├── JwtProvider.java
│   │   ├── BcryptPasswordHasher.java
│   │   ├── JwtAuthenticationFilter.java
│   │   └── SecurityConfig.java
│   └── config/
│       └── BeanConfig.java
└── adapter/                         # Adapters layer
    └── in/rest/
        ├── AuthController.java
        ├── GlobalExceptionHandler.java
        └── dto/
```

## Tech Stack

- Java 21
- Spring Boot 3.3.5
- Spring Security
- PostgreSQL
- Flyway (migrations)
- JJWT 0.12.6 (JWT tokens)
- BCrypt (password hashing)

## Getting Started

### Prerequisites

- Java 21+
- Docker & Docker Compose
- Maven 3.9+

### Run with Docker Compose

```bash
docker-compose up --build
```

The service will be available at `http://localhost:8081`.

### Run locally

```bash
# Start PostgreSQL
docker run -d --name auth-postgres \
  -e POSTGRES_DB=auth_db \
  -e POSTGRES_USER=auth_user \
  -e POSTGRES_PASSWORD=auth_pass \
  -p 5432:5432 postgres:16-alpine

# Build and run
./mvnw clean package -DskipTests
java -jar target/auth-service-1.0.0.jar
```

## API Endpoints

### Register

```bash
curl -X POST http://localhost:8081/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "securePass123",
    "firstName": "John",
    "lastName": "Doe"
  }'
```

Response (201):
```json
{
  "id": "uuid",
  "email": "john@example.com",
  "firstName": "John",
  "lastName": "Doe",
  "roles": ["USER"]
}
```

### Login

```bash
curl -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "john@example.com",
    "password": "securePass123"
  }'
```

Response (200):
```json
{
  "accessToken": "eyJhbGci...",
  "refreshToken": "eyJhbGci...",
  "tokenType": "Bearer"
}
```

### Refresh Token

```bash
curl -X POST http://localhost:8081/api/v1/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "<REFRESH_TOKEN>"
  }'
```

### Validate Token

```bash
curl -X POST http://localhost:8081/api/v1/auth/validate \
  -H "Authorization: Bearer <ACCESS_TOKEN>"
```

Response (200):
```json
{
  "valid": true,
  "email": "john@example.com",
  "userId": "uuid"
}
```

### Logout

```bash
curl -X POST http://localhost:8081/api/v1/auth/logout \
  -H "Authorization: Bearer <ACCESS_TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "<REFRESH_TOKEN>"
  }'
```

Response: 204 No Content

## Roles

| Role       | Description                    |
|------------|--------------------------------|
| USER       | Default role assigned on registration |
| ADMIN      | Administrative access          |
| ACCOUNTANT | Accounting/financial access    |

## Security Features

- Passwords hashed with BCrypt (strength 12)
- JWT access tokens (15 min TTL)
- JWT refresh tokens (7 day TTL) with rotation
- Token blacklisting on logout
- Stateless session management
- CORS/CSRF disabled (microservice behind API gateway)

## Configuration

| Property                     | Default                | Description            |
|------------------------------|------------------------|------------------------|
| `AUTH_DB_URL`                | `jdbc:postgresql://localhost:5432/auth_db` | Database URL |
| `AUTH_DB_USERNAME`           | `auth_user`            | Database username      |
| `AUTH_DB_PASSWORD`           | `auth_pass`            | Database password      |
| `JWT_SECRET`                 | (default dev key)      | JWT signing secret (min 256 bits) |
| `jwt.access-token-expiration`| `900000` (15 min)     | Access token TTL in ms |
| `jwt.refresh-token-expiration`| `604800000` (7 days) | Refresh token TTL in ms|

## Running Tests

```bash
./mvnw test
```

Tests use H2 in-memory database and mocked dependencies.
