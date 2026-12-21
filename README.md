# Code Master
A web app where software teams review each other's code. Reviewers comment on specific lines, discuss changes, approve or reject pull requests, and track progress on a dashboard.

## Features
- Sign up and log in with email (verified by a 6-digit code), or with Google or GitHub
- Forgot password with an OTP sent to email
- Projects with team members and roles (Manager, Developer, Reviewer)
- Import GitHub repositories and review their pull requests
- Line-by-line comments, replies, resolve/reopen, and code suggestions
- Approve, request changes, or reject a review
- Live updates: see who is viewing and new comments in real time
- Team chat and file attachments
- Code checks for common issues and AI review suggestions
- Dashboard, history, and charts
- Admin panel to manage users and projects
- Light and dark themes, works on phones too

## Tech Stack
- **Frontend:** React, Vite
- **Backend:** Java 21, Spring Boot
- **Database:** PostgreSQL
- **Live updates:** WebSocket (STOMP)
- **Hosting:**
  - Frontend: Vercel
  - Backend: Render
  - Database: Neon

## Project Structure

```
code-review-platform/
├── backend/     Spring Boot API
└── frontend/    React app
```

## Run Locally

### 1. Start the database
Install PostgreSQL and create a database named `codereview_db`.

### 2. Start the backend
Open the `backend` folder in IntelliJ and run `BackendApplication`. Set these environment variables in the run configuration:

- **`DB_PASSWORD`**: your PostgreSQL password
- **`JWT_SECRET`**: a long random text
- **`TOKEN_ENCRYPTION_KEY`**: a 32-byte random value in base64
- **`MAIL_ENABLED`**: `true` to send real emails, `false` to turn email off
- **`MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM`**: Gmail address and app password (only needed if email is on)

The backend runs at `http://localhost:8080`.

### 3. Start the frontend
```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173`.

## Deployed Version
- Frontend: https://code-review-master.vercel.app
- Backend: https://code-review-master.onrender.com

The free backend sleeps after about 15 minutes without use, so the first load can take a minute or two. Open `/v3/api-docs` on the backend a few minutes before a demo to wake it up.

## API Documentation
- Local: http://localhost:8080/swagger-ui.html
- Live: https://code-review-master.onrender.com/swagger-ui.html

## Notes
- Never commit `.env` files or secret keys to GitHub.
- Database tables are created automatically on first start (Flyway migrations).
- Uploaded files are stored on the server. On the free hosting plan they are lost when the server restarts.