# Microservices Application

This project consists of two microservices:
- **Identity Service**: Handles user authentication and authorization
- **Task Service**: Manages tasks for authenticated users

## Running the Services

You can run each service independently or together using Docker Compose profiles.

### Prerequisites

- Docker and Docker Compose installed on your system
- Java 21 (if you want to run the services locally without Docker)

### Running Both Services Together

```bash
docker-compose --profile all up
```

### Running Identity Service Only

```bash
docker-compose --profile identity up
```

### Running Task Service Only

```bash
docker-compose --profile task up
```

## Service Information

### Identity Service

- **Port**: 8080
- **Endpoints**:
  - Authentication endpoints
  - User management endpoints
- **H2 Console**: http://localhost:8080/h2-console (when running)

### Task Service

- **Port**: 8081
- **Endpoints**:
  - Task management endpoints
- **H2 Console**: http://localhost:8081/h2-console (when running)

## Notes on Independent Operation

- The Task Service can operate independently of the Identity Service as it validates JWT tokens locally.
- When running the Task Service independently, you'll need valid JWT tokens (which would normally be issued by the Identity Service).
- Both services use the same JWT secret for token validation, configured via environment variables.