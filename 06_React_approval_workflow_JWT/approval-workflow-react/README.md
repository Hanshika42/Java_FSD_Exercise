# Approval Workflow – Frontend

## Project Overview

A React-based frontend for the Approval Workflow Management System. It communicates with the Spring Boot backend and provides role-based interfaces for users, reviewers, and administrators.

### Technologies Used
- React
- JavaScript
- Vite
- Axios
- React Router
- HTML and CSS

### Features
- User registration and login
- Role-based dashboards
- Request creation and tracking
- Request review and approval
- User administration
- JWT cookie-based authentication
- CSRF protection
- Backend API integration

## Live Deployment

- **Frontend:** https://approval-workflow-ruddy.vercel.app/
- **Backend API:** https://approval-workflow-api-yxji.onrender.com
- **GitHub Repository:** https://github.com/Hansika42/Java_FSD_Exercise

## Local Setup

### Prerequisites
- Node.js
- npm

### Install Dependencies

```bash
npm install
```

### Run Development Server

```bash
npm run dev
```

The frontend runs at the local Vite URL displayed in the terminal.

### Build for Production

```bash
npm run build
```

### Preview Production Build

```bash
npm run preview
```

## API Configuration

The frontend communicates with the backend through `/api`.

- Axios handles API requests.
- Credentials are included for cookie-based authentication.
- CSRF tokens are handled for protected operations.
- Vite proxy configuration supports local development.
- Vercel rewrites route production API requests to the deployed Render backend.

## Deployment

The frontend is deployed on Vercel.

| Setting | Value |
|---|---|
| Framework | Vite |
| Root Directory | `06_React_approval_workflow_JWT/approval-workflow-react` |
| Build Command | `npm run build` |
| Output Directory | `dist` |

