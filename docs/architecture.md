# Babysitter Management Platform

## Backend
- Java 21 / Spring Boot 3 layered architecture
- MongoDB for persistence
- JWT access tokens with refresh token persistence
- WebSocket/STOMP chat transport
- Swagger/OpenAPI documentation

## Frontend
- Vue 3 + Vite
- Vue Router + Pinia
- Axios API client
- Vuetify UI components

## Deployment
- Docker Compose provisions MongoDB, backend, and frontend
- Local file storage uses the `uploads/` directory and can be swapped for cloud object storage later
