# Task Service

## Overview
The Task Service is a microservice that allows authenticated users to manage their personal tasks. It integrates with the Identity Service for user authentication and authorization.

## Features
- Create, read, update, and delete tasks
- Multi-tenancy: tasks are owned by authenticated users
- JWT-based authentication
- RESTful API

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| POST | /tasks | Create a new task |
| GET | /tasks | List all tasks for user |
| PUT | /tasks/{id} | Update an existing task |
| DELETE | /tasks/{id} | Delete an existing task |

## Integration with Identity Service

The Task Service relies on the Identity Service for authentication. Here's how the integration works:

1. Users authenticate with the Identity Service to obtain a JWT token
2. The JWT token is included in the Authorization header for requests to the Task Service
3. The Task Service validates the token and extracts the user ID
4. The Task Service ensures that users can only access their own tasks

### Authentication Flow

```
┌─────────────┐      ┌─────────────────┐      ┌─────────────┐
│             │      │                 │      │             │
│    User     │─────▶│ Identity Service│─────▶│ Task Service│
│             │      │                 │      │             │
└─────────────┘      └─────────────────┘      └─────────────┘
       │                      │                      │
       │ 1. Login             │                      │
       │─────────────────────▶│                      │
       │                      │                      │
       │ 2. JWT Token         │                      │
       │◀─────────────────────│                      │
       │                      │                      │
       │                      │                      │
       │ 3. Request with JWT  │                      │
       │─────────────────────────────────────────────▶
       │                      │                      │
       │ 4. Response          │                      │
       │◀─────────────────────────────────────────────
```

## Security

- JWT validation middleware extracts and verifies user ID
- Tasks are scoped to the authenticated user
- Unauthorized access attempts are rejected

## Data Model

```
Task {
  id: UUID,
  user_id: UUID,
  title: string,
  description: string,
  due_date: datetime,
  is_completed: boolean,
  created_at: datetime,
  updated_at: datetime
}
```

## Running the Service

The Task Service can be run using Docker Compose:

```bash
docker-compose up
```

This will start both the Identity Service and the Task Service.

## Environment Variables

- `JWT_SECRET`: Secret key for JWT validation (must match Identity Service)
- `JWT_EXPIRATION`: Token expiration time in milliseconds
- `SPRING_PROFILES_ACTIVE`: Active Spring profile (dev, test, prod)