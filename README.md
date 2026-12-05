# DevConnect – Developer Social Platform (Backend)

A REST API for a developer social network. Users register, log in with JWT, manage profiles, publish posts, comment, like, and receive live updates.

Built with **Java 21, Spring Boot, PostgreSQL and Spring Security**.

## Features

- Registration and login with BCrypt-hashed passwords and JWT authentication
- Profile view and update, plus public profiles that never expose the email
- Posts: create, read, update and delete (owner only), with a paginated feed (newest first)
- Comments and likes (one like per user per post); deleting a post also removes its comments and likes
- Live updates with Server-Sent Events (new posts, new comments, like changes)
- Consistent JSON error responses with field-level validation messages
- Interactive API documentation with Swagger UI
- 11 unit tests with JUnit 5 and Mockito

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot (Web, Data JPA, Validation, Security) |
| Database | PostgreSQL |
| Authentication | JWT (jjwt) and BCrypt |
| API docs | springdoc-openapi (Swagger UI) |
| Testing | JUnit 5, Mockito, AssertJ |
| Build tool | Maven |

## Architecture

```
Client -> Controller -> Service -> Repository -> PostgreSQL
              |
        JwtAuthFilter (checks the token on every request)
```

- **Controller:** handles HTTP, validation and status codes
- **Service:** business rules (ownership checks, duplicates, password hashing)
- **Repository:** database access with Spring Data JPA
- **DTOs:** the API never returns entities, so password hashes never leave the server
- **GlobalExceptionHandler:** one error format for the whole API

## API overview

| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |
| GET | `/api/users/me` | Logged in |
| PUT | `/api/users/me` | Logged in |
| GET | `/api/users/{id}` | Logged in |
| POST | `/api/posts` | Logged in |
| GET | `/api/posts?page=0&size=10` | Logged in |
| GET | `/api/posts/{id}` | Logged in |
| PUT | `/api/posts/{id}` | Owner only |
| DELETE | `/api/posts/{id}` | Owner only |
| POST | `/api/posts/{postId}/comments` | Logged in |
| GET | `/api/posts/{postId}/comments` | Logged in |
| DELETE | `/api/comments/{id}` | Owner only |
| POST | `/api/posts/{postId}/like` | Logged in |
| DELETE | `/api/posts/{postId}/like` | Logged in |
| GET | `/api/posts/{postId}/likes` | Logged in |
| GET | `/api/events` | Logged in (live stream) |

Full interactive documentation is available at `/swagger-ui/index.html` when the app runs.

## Run locally

**Prerequisites:** JDK 21 and PostgreSQL.

1. Create the database:

```sql
CREATE DATABASE devconnect;
```

2. Set the environment variables (Windows PowerShell):

```powershell
$env:DB_PASSWORD="your_postgres_password"
$env:JWT_SECRET="a-long-random-secret-at-least-32-characters"
```

3. Start the app:

```powershell
git clone https://github.com/khushiagrawal05/devconnect-spring-boot.git
cd devconnect-spring-boot
.\mvnw spring-boot:run
```

The API runs on `http://localhost:8081`. Swagger UI: `http://localhost:8081/swagger-ui/index.html`.

Secrets are never stored in the code. The database password and the JWT secret come from environment variables.

## Run the tests

```powershell
.\mvnw test
```

## Live updates (Server-Sent Events)

Open a stream with a valid token. The server pushes an event whenever a post, comment or like changes:

```powershell
curl.exe -N -H "Authorization: Bearer YOUR_TOKEN" http://localhost:8081/api/events
```

Events: `post-created`, `comment-created`, `like-changed`.

## Screenshots

### Swagger UI
![Swagger UI](docs/swagger.png)

### Unit tests passing
![Tests](docs/tests.png)

### Live events
![Live events](docs/live-events.png)

## Design decisions

- **Stateless JWT authentication:** the server keeps no session, so the app is easy to scale.
- **The logged-in user always comes from the token**, never from the request body, so users cannot change other users' data.
- **Pagination with a size cap of 50** protects the server from huge responses.
- **`@EntityGraph`** loads post authors in one query and avoids the N+1 problem.
- **One like per user per post** is enforced in the service and by a database unique constraint.
- **Events are published after the service method returns**, so no event is sent for data that failed to save.

## Future improvements

- Docker and a CI pipeline
- Flyway database migrations
- Refresh tokens and rate limiting
- Integration tests with Testcontainers
- Cloud deployment

## Author

**Khushi Agrawal** – [LinkedIn](https://www.linkedin.com/in/khushi-agrawal-861735265/) · [GitHub](https://github.com/khushiagrawal05)