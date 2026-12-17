# Approval Workflow – Backend

## Project Overview

A role-based approval workflow system built using Spring Boot, Spring Security, JWT authentication, and MongoDB.

### Technologies Used
- Java 17
- Spring Boot
- Spring Security
- Spring Data MongoDB
- JWT Authentication
- Maven
- MongoDB Atlas
- Swagger / OpenAPI

### Features
- User registration and login
- JWT-based authentication using secure cookies
- Role-based access control (USER, REVIEWER, ADMIN)
- Request creation and management
- Approval and rejection workflows
- MongoDB persistence
- CSRF protection

## Live Deployment

- **Backend API:** https://approval-workflow-api-yxji.onrender.com
- **Swagger UI:** https://approval-workflow-api-yxji.onrender.com/swagger-ui/index.html
- **GitHub Repository:** https://github.com/Hanshika42/Java_FSD_Exercise

## Local Setup

### Prerequisites
- Java 17
- Maven
- MongoDB Atlas account

### Configuration

Configure the following environment variables:

| Variable | Description |
|---|---|
| `MONGODB_URI` | MongoDB connection URI |
| `JWT_SECRET` | JWT signing secret |
| `JWT_EXPIRATION_MS` | Token expiration time |
| `COOKIE_SECURE` | Secure cookie configuration |

Never commit database credentials or JWT secrets.

### Run the Application

```bash
mvn spring-boot:run
```

The backend runs at:

`http://localhost:8080`

Swagger documentation:

`http://localhost:8080/swagger-ui/index.html`

### Build

```bash
mvn clean package
```

## Deployment

The backend is deployed on Render using Docker and MongoDB Atlas.
