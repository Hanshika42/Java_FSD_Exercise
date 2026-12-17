# Approval Workflow - React Frontend

A React-based frontend for the Approval Workflow Management System. It communicates with the Spring Boot REST API to provide authentication, user management, and approval request workflows.

## Technology Stack

- React
- JavaScript
- Vite
- React Router
- Axios
- HTML
- CSS

## Features

- User registration and login.
- Authentication state management.
- Role-based navigation and interface.
- Dashboard views.
- Approval request creation and management.
- Request listing and details.
- Request submission and workflow actions.
- Administrative user management.
- API communication with the Spring Boot backend.
- Cookie-based authentication support.
- CSRF token handling.

## Prerequisites

- Node.js
- npm
- Running Approval Workflow backend

## Installation

Navigate to the frontend directory:

```powershell
cd 06_React_approval_workflow_JWT\approval-workflow-react
```

Install dependencies:

```powershell
npm install
```

## Backend Connection

The frontend communicates with the backend API using Axios.

For local development, the Vite development server proxies API requests to the backend running at:

`http://localhost:8080`

The local `.env` configuration uses:

```env
API_TARGET=http://localhost:8080
```

Keep local environment files out of Git. Configure the correct API routing and backend URL for production deployment; the local Vite development proxy does not automatically apply to a deployed frontend.

## Running the Frontend

Start the Vite development server:

```powershell
npm run dev
```

Vite displays the local development URL in the terminal. The default is usually:

`http://localhost:5173`

Make sure the Spring Boot backend is running before testing features that require API access.

## Production Build

Create a production build:

```powershell
npm run build
```

The generated production files are placed in:

`dist/`

To preview the production build locally:

```powershell
npm run preview
```

## Authentication and API Communication

The frontend uses cookie-based authentication with the backend.

- Axios sends requests with credentials enabled.
- The authentication JWT is stored in an HttpOnly cookie managed by the backend.
- The frontend obtains CSRF token information from the backend.
- State-changing requests include the CSRF token in the expected request header.
- Authentication state is checked when the application loads.
- Unauthorized responses are handled by the API client and authentication flow.

The frontend does not need to read the JWT cookie directly.

## Backend API

The frontend connects to the Spring Boot backend.

Local backend:

`http://localhost:8080`

Swagger documentation:

`http://localhost:8080/swagger-ui/index.html`

For endpoint details, see the [Backend README](../../05_Spring-boot_Approval_workflow_JWT/approvaljwt/README.md).

## Project Structure

```text
approval-workflow-react/
│
├── public/
├── src/
│   ├── api/
│   ├── assets/
│   ├── components/
│   ├── context/
│   ├── pages/
│   ├── App.jsx
│   └── main.jsx
│
├── .env
├── index.html
├── package.json
├── vite.config.js
└── README.md
```

Refer to the actual source folders for the complete implementation.

## Deployment

The frontend can be deployed to a static hosting platform such as Vercel.

Typical Vite deployment settings:

| Setting | Value |
|---|---|
| Framework | Vite |
| Build command | `npm run build` |
| Output directory | `dist` |
| Root directory | `06_React_approval_workflow_JWT/approval-workflow-react` |

Production deployment must use a reachable backend API URL and compatible routing, CORS, cookie and CSRF settings.

The local Vite proxy is intended for development and is not a production API proxy.

## Related Documentation

- [Main Repository README](../../README.md)
- [Backend API README](../../05_Spring-boot_Approval_workflow_JWT/approvaljwt/README.md)
