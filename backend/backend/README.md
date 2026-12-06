# CareerForge Backend

Spring Boot REST API for the CareerForge student placement and career management platform.

## Overview

The backend provides REST APIs for authentication, student profiles, skills, projects, education, internships, certifications, career assessments, recommendations, resumes, and AI-assisted features.

## Technology Stack

| Technology | Version / Purpose |
|---|---|
| Java | 21 |
| Spring Boot | 3.5.6 |
| Spring Web | REST API development |
| Spring Data JPA | Database persistence |
| Spring Security | API security |
| Spring Validation | Request validation |
| JWT | Stateless authentication |
| MySQL | Relational database |
| Google GenAI | AI-assisted features |
| Maven | Dependency and build management |
| Lombok | Java boilerplate reduction |

## Project Structure

```text
backend/
|
|-- src/
|   |-- main/
|   |   |-- java/
|   |   `-- resources/
|   `-- test/
|       `-- java/
|
`-- pom.xml
```

## Prerequisites

- JDK 21
- Apache Maven 3.9+
- MySQL Server 8.0+

## Configuration

The application reads database, JWT, and server configuration through environment variables.

| Variable | Description | Default |
|---|---|---|
| `SPRING_PROFILES_ACTIVE` | Active Spring profile | `local` |
| `DB_URL` | MySQL JDBC URL | Required |
| `DB_USERNAME` | Database username | Required |
| `DB_PASSWORD` | Database password | Required |
| `DDL_AUTO` | Hibernate schema-management setting | `validate` |
| `JWT_SECRET` | JWT signing secret | Required |
| `JWT_EXPIRATION` | Token expiration in milliseconds | `86400000` |
| `PORT` | Application server port | `8080` |

Configure these values in your local environment. Create the MySQL database before starting the application.

Never commit database passwords, JWT secrets, or private configuration files.

## Run Locally

Open a terminal in the backend application directory:

```bash
cd backend/backend
```

Run the Spring Boot application:

```bash
mvn spring-boot:run
```

The default backend address is:

```text
http://localhost:8080
```

The frontend can communicate with the backend through the `/api` base path.

## API Modules

The REST API uses the `/api` base path.

| Module | Base Path |
|---|---|
| Authentication | `/api/auth` |
| Student Management | `/api/students` |
| Career Assessment | `/api/students` |
| Skills | `/api` |
| Projects | `/api` |
| Education | `/api` |
| Certifications | `/api` |
| Internships | `/api` |
| Recommendations | `/api/recommendations` |
| Career Roadmap | `/api/roadmap` |
| Resume Management | `/api/resumes` |
| AI Features | `/api/ai` |

For individual routes, HTTP methods, request bodies, and response structures, refer to the corresponding controller classes.

## Security

The backend uses Spring Security and JWT-based stateless authentication.

Security-related capabilities include:

- Authentication through registration and login endpoints.
- JWT authentication for protected API requests.
- Student-specific resource ownership checks.
- Role-based access checks for student and administrator operations.
- Environment-based configuration of sensitive credentials.

Do not expose JWT secrets or database credentials in source code or public repositories.

## Testing

Run the backend test suite:

```bash
mvn test
```

Tests cover authentication, JWT functionality, access control, and service-layer behavior.

## Build

Create the application build:

```bash
mvn clean package
```

The generated build artifacts are placed in the `target/` directory.

## Related Documentation

- [Main Project README](../../README.md)
- [Frontend README](../../frontend/README.md)
- [MIT License](../../LICENSE)

## Author

**Kamlesh Purohit**

GitHub: [kamleshpurohit14](https://github.com/kamleshpurohit14)