# Java FSD Exercise Repository

A collection of Java Full Stack Development exercises and projects covering Java, object-oriented programming, Spring Boot, REST APIs, databases, authentication, and frontend development.

## Featured Project: Approval Workflow Management System

A full-stack approval workflow application built using Spring Boot, Spring Security, MongoDB, JWT authentication, and React.

### Project components

| Component | Technology | Location |
|---|---|---|
| Backend REST API | Java 17, Spring Boot, Spring Security | `05_Spring-boot_Approval_workflow_JWT/approvaljwt` |
| Frontend | React, Vite, JavaScript | `06_React_approval_workflow_JWT/approval-workflow-react` |
| Database | MongoDB Atlas | `approval_flow_db` |
| API documentation | Swagger / OpenAPI | Backend Swagger UI |

### Main features

- User registration and login.
- JWT-based authentication using HttpOnly cookies.
- CSRF protection for state-changing requests.
- Role-based access control.
- User and account management.
- Request creation, submission, assignment, approval and rejection.
- Request escalation, closure and archiving.
- Request history and status tracking.
- React-based user interface connected to the Spring Boot API.

## Running the Approval Workflow Project

### Prerequisites

- Java 17
- Node.js and npm
- MongoDB Atlas account or a local MongoDB instance
- Git

### 1. Start the backend

Open a terminal:

```powershell
cd "05_Spring-boot_Approval_workflow_JWT\approvaljwt"
```

Configure the required environment variables:

- `MONGODB_URI`
- `JWT_SECRET`

Optional:
- `JWT_EXPIRATION_MS`
- `COOKIE_SECURE`

Then run:

```powershell
.\mvnw.cmd spring-boot:run
```

Backend default address:

`http://localhost:8080`

Swagger UI:

`http://localhost:8080/swagger-ui/index.html`

### 2. Start the frontend

Open another terminal:

```powershell
cd "06_React_approval_workflow_JWT\approval-workflow-react"
npm install
npm run dev
```

The Vite development server will display the frontend address in the terminal, usually:

`http://localhost:5173`

Start the backend before using the frontend.

## Detailed Documentation

- [Backend Documentation](05_Spring-boot_Approval_workflow_JWT/approvaljwt/README.md)
- [Frontend Documentation](06_React_approval_workflow_JWT/approval-workflow-react/README.md)

## Security Notes

- Do not commit `.env` files, database connection strings, JWT secrets, or other credentials.
- Configure secrets through environment variables.
- Seed accounts and sample data are intended for development and testing.
- Use secure cookie settings and production-specific security configuration when deploying.

## Repository Structure

```text
Java_FSD_Exercise/
│
├── 01_.../
├── 02_.../
├── 03_.../
├── 04_Oops_ChennaiRideApp/
│   └── ChennaiRideApp/
│
├── 05_Spring-boot_Approval_workflow_JWT/
│   └── approvaljwt/
│       ├── src/
│       ├── sample-data/
│       ├── pom.xml
│       └── README.md
│
└── 06_React_approval_workflow_JWT/
    └── approval-workflow-react/
        ├── src/
        ├── public/
        ├── package.json
        └── README.md
```

The numbered folders contain separate exercises and projects. Refer to the README inside each project for its specific instructions.
