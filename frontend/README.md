# CareerForge Frontend

React-based frontend application for the CareerForge AI-powered placement and career management platform.

## Overview

The CareerForge frontend provides a student-facing interface to manage career-related information, explore career guidance, complete assessments, and work with resumes.

The application communicates with the Spring Boot backend through REST APIs.

## Technology Stack

| Technology | Version / Purpose |
|---|---|
| React | 19.2.8 |
| React DOM | 19.2.8 |
| JavaScript | Application language |
| React Router DOM | 7.18.3 |
| Vite | 8.2.2 |
| ESLint | 10.9.0 |
| html2canvas | 1.4.1 |
| jsPDF | 4.2.1 |

## Application Pages

The frontend includes the following pages and modules:

| Page / Module | Purpose |
|---|---|
| Home | Main application landing page |
| Login | User authentication |
| Register | Student registration |
| Dashboard | Student dashboard |
| Profile | Student profile management |
| Assessment | Career assessment |
| AI Guidance | AI-assisted career guidance |
| Resume Builder | Resume creation and PDF export |
| Career Roadmap | Career roadmap information |

Protected routes are handled through the `ProtectedRoute` component.

## Project Structure

```text
frontend/
|
|-- public/
|-- src/
|   |-- pages/
|   |-- services/
|   |   `-- api.js
|   |-- components/
|   |-- App.jsx
|   `-- main.jsx
|
|-- index.html
|-- package.json
`-- vite.config.js
```

The exact application structure may evolve as development continues.

## Prerequisites

- Node.js
- npm
- CareerForge Spring Boot backend
- Backend running and accessible

## Installation

Navigate to the frontend directory:

```bash
cd frontend
```

Install project dependencies:

```bash
npm install
```

## Environment Configuration

Create a `.env` file in the frontend root directory.

Configure the backend API base URL:

```env
VITE_API_BASE_URL=http://localhost:8080/api
```

The application uses this environment variable to connect to the backend. If it is not configured, the API client defaults to `http://localhost:8080/api`.

Do not put private credentials or server-side secrets in frontend environment variables. Vite exposes variables prefixed with `VITE_` to client-side code.

## Run the Development Server

Start the frontend:

```bash
npm run dev
```

Vite will display the local development URL in the terminal.

Make sure the Spring Boot backend and MySQL database are configured and running for API-dependent functionality.

## Available Scripts

| Command | Description |
|---|---|
| `npm run dev` | Start the Vite development server |
| `npm run build` | Generate the production build |
| `npm run lint` | Run ESLint checks |
| `npm run preview` | Preview the production build locally |

## Build for Production

Create an optimized production build:

```bash
npm run build
```

The generated files are stored in the `dist/` directory.

To preview the production build locally:

```bash
npm run preview
```

## Backend Integration

The frontend communicates with the CareerForge backend using the API client:

```text
src/services/api.js
```

Default local API base URL:

```text
http://localhost:8080/api
```

Backend documentation:

[Backend README](../backend/backend/README.md)

## Related Documentation

- [Main Project README](../README.md)
- [Backend README](../backend/backend/README.md)
- [MIT License](../LICENSE)

## Author

**Kamlesh Purohit**

GitHub: [kamleshpurohit14](https://github.com/kamleshpurohit14)

Portfolio: [Personal Portfolio](https://kamleshpurohit14.github.io/new-portfolio/)