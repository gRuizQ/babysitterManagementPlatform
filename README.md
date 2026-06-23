# Babysitter Management Platform

Full-stack portfolio project that connects families with registered babysitters.

## Stack
- Backend: Java 21, Spring Boot 3, Spring Security, JWT, MongoDB, WebSockets, Swagger, JUnit 5, Testcontainers
- Frontend: Vue 3, Vue Router, Pinia, Axios, Vuetify, STOMP WebSockets
- DevOps: Docker Compose, MongoDB, local file uploads

## Structure
- `backend/`: REST API, security, MongoDB domain model, WebSocket chat, seed data, tests
- `frontend/`: Vue single-page application with role-based dashboards
- `docs/`: architecture notes
- `docker-compose.yml`: local multi-service environment

## Seed Accounts
- Admin: `admin@babysitter.com` / `Password123!`
- Family: `family@babysitter.com` / `Password123!`
- Babysitter: `babysitter@babysitter.com` / `Password123!`

## Run Frontend Locally
```bash
cd frontend
npm install
npm run dev
```

## Run Backend Locally
Requirements:
- Java 21
- Maven 3.9+
- MongoDB running on `mongodb://localhost:27021/babysitter_platform`

```bash
cd backend
mvn spring-boot:run
```

## Docker Compose
```bash
docker compose up --build
```

MongoDB will be exposed on the host at `localhost:27021`, avoiding conflicts with existing services that might already use `27017`.

## Implemented Features
- JWT authentication with refresh tokens
- Role-based authorization for admin, family, and babysitter flows
- Babysitter search with pagination and dynamic filters
- Family and babysitter profile management
- Booking workflow with accept, reject, complete, and cancel actions
- Reviews with automatic babysitter average rating updates
- REST and WebSocket messaging support
- Local file uploads with future cloud-storage swap capability
- Admin dashboard analytics and babysitter approvals
- Seed data and representative test scaffolding
