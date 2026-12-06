# CareerForge

**AI-Powered Placement & Career Management Platform**

CareerForge is a full-stack web application designed to help students organize their professional profiles, assess career interests, manage career-related information, and prepare for placement opportunities.

The platform combines a React frontend with a Spring Boot backend and MySQL database, with AI-assisted career guidance capabilities.

## Key Features

- **Student Authentication:** User registration, login, and JWT-based authentication.
- **Student Profile Management:** Manage personal and academic profile information.
- **Skills Management:** Add, update, and manage technical skills.
- **Project Management:** Maintain a record of academic and personal projects.
- **Certification Management:** Organize professional certifications.
- **Education & Internship Management:** Maintain education and internship records.
- **Career Assessment:** Submit and manage career assessment information.
- **Career Recommendations:** Get career recommendations based on student information.
- **AI Career Guidance:** Access AI-assisted career guidance and content-generation features.
- **Resume Builder:** Create and manage resumes, with PDF export support.
- **Career Roadmap:** Access career roadmap information.

## Technology Stack

| Layer | Technologies |
|---|---|
| Frontend | React, JavaScript, React Router |
| Frontend Tooling | Vite, ESLint |
| Backend | Java 21, Spring Boot 3.5.6 |
| Backend Frameworks | Spring Web, Spring Data JPA, Spring Security |
| Authentication | JWT |
| Database | MySQL 8 |
| AI Integration | Google GenAI |
| PDF Export | html2canvas, jsPDF |
| Build Tool | Maven, npm |

## Application Architecture

```text
                 Student
                    |
                    v
          React Frontend (Vite)
                    |
                    | REST API / HTTP
                    v
          Spring Boot Backend
                    |
          +---------+---------+
          |         |         |
          v         v         v
      Controllers Services Security
                    |
                    v
             Spring Data JPA
                    |
                    v
                MySQL DB

          AI-assisted capabilities
             Google GenAI
```

## Project Structure

```text
CareerForge/
|
|-- backend/
|   `-- backend/
|       |-- src/
|       |   |-- main/
|       |   `-- test/
|       `-- pom.xml
|
|-- frontend/
|   |-- src/
|   |-- public/
|   `-- package.json
|
|-- .gitignore
|-- LICENSE
`-- README.md
```

## Getting Started

### Prerequisites

Install the following before running the project:

- Java Development Kit (JDK) 21
- Apache Maven 3.9+
- Node.js and npm
- MySQL Server 8.0+

### 1. Clone the Repository

```bash
git clone https://github.com/kamleshpurohit14/CareerForge.git
cd CareerForge
```

### 2. Configure the Backend

Navigate to the backend application:

```bash
cd backend/backend
```

Create a MySQL database and configure the backend environment variables.

| Variable | Description |
|---|---|
| `SPRING_PROFILES_ACTIVE` | Spring profile; defaults to `local` |
| `DB_URL` | MySQL JDBC connection URL |
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |
| `DDL_AUTO` | Hibernate schema-management setting; defaults to `validate` |
| `JWT_SECRET` | Secret used for JWT signing |
| `JWT_EXPIRATION` | JWT expiration time in milliseconds; defaults to `86400000` |
| `PORT` | Backend server port; defaults to `8080` |

Example values for local development (replace placeholders with your own configuration):

```properties
DB_URL=jdbc:mysql://localhost:3306/careerforge
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password
JWT_SECRET=your_long_random_secret
DDL_AUTO=validate
PORT=8080
```

Do not commit passwords, JWT secrets, or other credentials to Git.

Start the backend:

```bash
mvn spring-boot:run
```

The backend will run at:

```text
http://localhost:8080
```

### 3. Configure the Frontend

Open a new terminal and navigate to the frontend:

```bash
cd frontend
```

Install dependencies:

```bash
npm install
```

Create a `.env` file in the frontend directory:

```env
VITE_API_BASE_URL=http://localhost:8080/api
```

Start the development server:

```bash
npm run dev
```

Vite will display the local frontend URL in the terminal.

## Available Frontend Scripts

Run these commands from the `frontend` directory:

| Command | Purpose |
|---|---|
| `npm run dev` | Start the development server |
| `npm run build` | Create a production build |
| `npm run lint` | Run ESLint checks |
| `npm run preview` | Preview the production build |

## Backend Testing

Run backend tests from the `backend/backend` directory:

```bash
mvn test
```

The backend test suite includes tests for authentication, JWT functionality, student access control, and service-layer functionality.

## API Modules

The backend exposes REST API endpoints under `/api`.

| Module | Base Path |
|---|---|
| Authentication | `/api/auth` |
| Students | `/api/students` |
| Skills | `/api` |
| Projects | `/api` |
| Certifications | `/api` |
| Education | `/api` |
| Internships | `/api` |
| Career Assessment | `/api/students` |
| Career Recommendations | `/api/recommendations` |
| Career Roadmap | `/api/roadmap` |
| Resume Management | `/api/resumes` |
| AI Features | `/api/ai` |

Refer to the backend controllers for the individual endpoint methods and request details.

## Security

CareerForge includes security measures such as:

- Spring Security integration.
- Stateless JWT-based authentication.
- Authenticated access to protected API routes.
- Student ownership checks for student-specific resources.
- Role-based access checks for student and administrator operations.
- Environment-based configuration for database credentials and JWT secrets.

For production deployment, configure strong secrets, secure database access, HTTPS, and an appropriate persistent storage solution.

## Current Development Status

CareerForge is under active development. Features, documentation, and deployment configuration may evolve as the project progresses.

## Future Improvements

Potential areas for further development include:

- Additional UI and accessibility improvements.
- Expanded career recommendation capabilities.
- Production deployment and monitoring.
- Further integration and end-to-end testing.

## License

This project is licensed under the [MIT License](LICENSE).

## Author

**Kamlesh Purohit**

- GitHub: [kamleshpurohit14](https://github.com/kamleshpurohit14)
- Portfolio: [Personal Portfolio](https://kamleshpurohit14.github.io/new-portfolio/)