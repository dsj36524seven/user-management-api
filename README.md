# User Management API

A production-grade RESTful API built with **Spring Boot 3** and **Java 17**, demonstrating real-world backend engineering patterns including JWT authentication, layered architecture, input validation, global error handling, and Docker deployment.

> **Frontend:** The React + TypeScript UI for this API lives at [user-management-ui](https://github.com/dsj36524seven/user-management-ui)

---

## Branches

| Branch | Description |
|--------|-------------|
| `master` | Production-ready REST API with JWT auth, full CRUD, role-based access |
| `feature/websocket-notifications` | Extends the API with real-time notifications via WebSocket and STOMP — broadcasts `USER_CREATED`, `USER_UPDATED`, and `USER_DELETED` events to all connected clients |

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Framework | Spring Boot 3.2 |
| Language | Java 17 |
| Security | Spring Security + JWT (JJWT 0.12) |
| Database | PostgreSQL 16 |
| ORM | Spring Data JPA / Hibernate |
| Build | Maven |
| Docs | SpringDoc OpenAPI 3 (Swagger UI) |
| Testing | JUnit 5, Mockito, Spring MockMvc |
| Containers | Docker + Docker Compose |

---

## Features

- **JWT Authentication** — stateless register/login with Bearer token
- **Full CRUD** — create, read, update, delete users
- **Role-based access** — `USER` and `ADMIN` roles with method-level security
- **Input validation** — `@Valid` annotations with descriptive error messages
- **Global exception handling** — consistent JSON error responses
- **Pagination** — all list endpoints support page/size/sort query params
- **Swagger UI** — interactive API documentation at `/swagger-ui.html`
- **Dockerised** — single command to run the full stack

---

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.9+
- Docker & Docker Compose

### Run with Docker (recommended)

```bash
# Clone the repo
git clone https://github.com/dsj36524seven/user-management-api.git
cd user-management-api

# Start the database and API
docker-compose up --build
```

The API will be available at `http://localhost:8080`.

### Run locally (requires PostgreSQL)

```bash
# Create the database
psql -U postgres -c "CREATE DATABASE user_management;"
psql -U postgres -d user_management -f src/main/resources/schema.sql

# Set environment variables (or update application.yml)
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
export JWT_SECRET=your-secret-key-min-32-chars

# Start the application
mvn spring-boot:run
```

---

## API Endpoints

### Authentication (public)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/auth/register` | Register a new user |
| POST | `/api/v1/auth/login` | Login and receive JWT |

### Users (requires Bearer token)

| Method | Endpoint | Description | Role |
|--------|----------|-------------|------|
| GET | `/api/v1/users` | Get all users (paginated) | ADMIN |
| GET | `/api/v1/users/{userId}` | Get user by ID | Any |
| GET | `/api/v1/users/by-email?email=` | Get user by email | Any |
| PATCH | `/api/v1/users/{userId}` | Update user fields | Any |
| DELETE | `/api/v1/users/{userId}` | Delete user | ADMIN |

### Interactive Docs

Visit `http://localhost:8080/swagger-ui.html` for the full Swagger UI.

---

## Example Requests

### Register

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "userFirstname": "Jane",
    "userSurname": "Doe",
    "userEmail": "jane.doe@example.com",
    "userPhone": "+447911123456",
    "password": "securePass123"
  }'
```

### Login

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "userEmail": "jane.doe@example.com",
    "password": "securePass123"
  }'
```

### Get user (authenticated)

```bash
curl http://localhost:8080/api/v1/users/{userId} \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

---

## Project Structure

```
src/
├── main/java/com/portfolio/usermanagement/
│   ├── controller/        # REST controllers
│   ├── service/           # Business logic
│   ├── repository/        # Spring Data JPA repositories
│   ├── entity/            # JPA entities
│   ├── dto/
│   │   ├── request/       # Incoming request DTOs
│   │   └── response/      # Outgoing response DTOs
│   ├── security/          # JWT filter & service
│   ├── exception/         # Custom exceptions & global handler
│   ├── config/            # Security & OpenAPI config
│   └── websocket/         # WebSocket config, events & service (feature branch)
└── test/                  # Unit & integration tests
```

---

## Running Tests

```bash
mvn test
```

Tests use an **H2 in-memory database** — no external dependencies needed.

---

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `DB_USERNAME` | `postgres` | PostgreSQL username |
| `DB_PASSWORD` | `postgres` | PostgreSQL password |
| `JWT_SECRET` | (dev key) | JWT signing secret (min 32 chars) |

> **Note:** Always override `JWT_SECRET` in production with a strong secret.

---

## License

MIT
