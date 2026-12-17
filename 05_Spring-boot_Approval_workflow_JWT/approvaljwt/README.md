# Approval Workflow API

A Spring Boot REST API for managing an approval workflow. The backend provides authentication, role-based authorization, request management, and workflow operations using MongoDB.

## Technology Stack

- Java 17
- Spring Boot 4
- Spring Web
- Spring Security
- Spring Data MongoDB
- MongoDB Atlas
- JWT authentication
- HttpOnly cookies
- CSRF protection
- Bean Validation
- Springdoc OpenAPI / Swagger UI
- Maven

## Features

### Authentication and security

- User registration and login.
- JWT-based authentication.
- JWT stored in an HttpOnly cookie named `accessToken`.
- CSRF protection for state-changing requests.
- Role-based access control.
- Authenticated user details endpoint.
- Logout functionality.

### User management

- Retrieve the current authenticated user.
- List and retrieve users.
- Update user information.
- Activate or deactivate accounts.

### Approval requests

- Create and view requests.
- Update requests.
- Submit requests for approval.
- Assign reviewers.
- Approve or reject requests.
- Escalate requests.
- Close and archive requests.
- Delete requests where permitted.

## Database

Database name:

`approval_flow_db`

Collections:

| Collection | Purpose |
|---|---|
| `users` | Stores user accounts, roles and account information. |
| `requests` | Stores approval requests, workflow state and related information. |

The application uses MongoDB. Configure a MongoDB Atlas connection string or a suitable local MongoDB connection through `MONGODB_URI`.

## Prerequisites

- Java 17
- MongoDB Atlas account or local MongoDB
- Maven (or the included Maven Wrapper)
- Git

## Configuration

The application reads configuration from environment variables.

| Variable | Required | Description |
|---|---|---|
| `MONGODB_URI` | Yes | MongoDB connection string. |
| `JWT_SECRET` | Yes | Secure secret used to sign JWTs. |
| `JWT_EXPIRATION_MS` | No | JWT expiration duration in milliseconds. Defaults to 3600000. |
| `COOKIE_SECURE` | No | Enables the Secure cookie attribute. Defaults to false in the current local configuration. |
| `PORT` | No | Server port. Defaults to 8080. |

Do not put actual credentials or secrets in this README or commit them to GitHub.

### Windows PowerShell example

Set the variables in your terminal before starting the application:

```powershell
$env:MONGODB_URI = "YOUR_MONGODB_CONNECTION_STRING"
$env:JWT_SECRET = "YOUR_SECURE_BASE64_SECRET"
$env:JWT_EXPIRATION_MS = "3600000"
$env:COOKIE_SECURE = "false"
```

Replace the placeholders locally. Do not commit real values.

For a persistent Windows environment variable, configure it through Windows Environment Variables settings.

## Running the Application

Navigate to the backend directory:

```powershell
cd 05_Spring-boot_Approval_workflow_JWT\approvaljwt
```

Start the application using Maven Wrapper:

```powershell
.\mvnw.cmd spring-boot:run
```

Alternatively, build and run the JAR:

```powershell
.\mvnw.cmd clean package
java -jar target\approvaljwt-0.0.1-SNAPSHOT.jar
```

The application runs on:

`http://localhost:8080`

## Sample Data

The `sample-data` directory contains development seed data for the `users` and `requests` collections.

If using a local MongoDB instance, import the JSON files with MongoDB Database Tools:

```powershell
mongoimport --uri="mongodb://localhost:27017/approval_flow_db" --collection=users --jsonArray --file=sample-data/users.json

mongoimport --uri="mongodb://localhost:27017/approval_flow_db" --collection=requests --jsonArray --file=sample-data/requests.json
```

For MongoDB Atlas, use your configured Atlas connection string instead of the local URI.

Seed data is intended for development and testing. Do not use default or shared demo credentials in production.

## API Reference

Base URL:

`http://localhost:8080`

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/auth/csrf` | Obtain CSRF token information. |
| POST | `/api/auth/register` | Register a user. |
| POST | `/api/auth/login` | Authenticate a user. |
| POST | `/api/auth/logout` | Log out the current user. |

### Users

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/users/me` | Get the authenticated user's details. |
| GET | `/api/users` | Retrieve users. |
| GET | `/api/users/{id}` | Retrieve a user by ID. |
| PUT | `/api/users/{id}` | Update a user. |
| PATCH | `/api/users/{id}/active` | Update account active status. |

User-management operations are subject to backend authorization rules.

### Approval Requests

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/requests` | Create a request. |
| GET | `/api/requests` | Retrieve requests. |
| GET | `/api/requests/by-user/{userId}` | Retrieve requests for a user. |
| GET | `/api/requests/{id}` | Retrieve a request by ID. |
| PUT | `/api/requests/{id}` | Update a request. |
| POST | `/api/requests/{id}/submit` | Submit a request. |
| PATCH | `/api/requests/{id}/assign/{reviewerId}` | Assign a reviewer. |
| POST | `/api/requests/{id}/approve` | Approve a request. |
| POST | `/api/requests/{id}/reject` | Reject a request. |
| POST | `/api/requests/{id}/escalate` | Escalate a request. |
| POST | `/api/requests/{id}/close` | Close a request. |
| POST | `/api/requests/{id}/archive` | Archive a request. |
| DELETE | `/api/requests/{id}` | Delete a request where permitted. |

Authorization and workflow rules are enforced by the backend.

## Authentication and CSRF Flow

The application uses cookie-based JWT authentication.

1. The client requests `GET /api/auth/csrf`.
2. The server provides the CSRF token in the `XSRF-TOKEN` cookie.
3. The client sends login credentials to `POST /api/auth/login`.
4. The server sets the JWT in an HttpOnly cookie named `accessToken`.
5. The browser sends the authentication cookie with subsequent requests.
6. For POST, PUT, PATCH and DELETE requests, the client sends the CSRF token in the `X-XSRF-TOKEN` header.
7. Logout invalidates the client session cookie through the logout endpoint.

The JWT cookie is HttpOnly, so frontend JavaScript cannot read its value directly.

## Swagger / OpenAPI

Once the backend is running, open:

`http://localhost:8080/swagger-ui/index.html`

OpenAPI specification:

`http://localhost:8080/v3/api-docs`

Swagger UI supports interactive API testing. Authenticated and state-changing operations must follow the application's authentication and CSRF requirements.

## Project Structure

```text
approvaljwt/
│
├── src/
│   ├── main/
│   │   ├── java/com/example/approvaljwt/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── exception/
│   │   │   ├── model/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   └── service/
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│
├── sample-data/
├── pom.xml
└── README.md
```

The exact package contents may evolve as the project is extended.

## Frontend

The React frontend is maintained separately:

`../../06_React_approval_workflow_JWT/approval-workflow-react`

See the [Frontend README](../../06_React_approval_workflow_JWT/approval-workflow-react/README.md).

## Deployment

The backend can be deployed to a Java-compatible hosting platform such as Render.

Production deployment requires:

- A production MongoDB Atlas connection string.
- A strong, unique JWT secret.
- Secure cookie configuration.
- Correct CORS configuration for the deployed frontend.
- Compatible cross-origin cookie and CSRF settings.
- Production environment variables configured through the hosting provider.

Never commit production secrets to the repository.
