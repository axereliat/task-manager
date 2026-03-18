# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Tech Stack

- **Java 17**, **Spring Boot 4.0.3**, Gradle (wrapper)
- **Spring MVC** — REST-only JAR (no Thymeleaf, no WebFlux)
- **Spring Security** + **JWT** (Nimbus JOSE) — stateless authentication
- **Spring Data JPA** + PostgreSQL
- **Lombok** for boilerplate reduction
- Packaged as executable **JAR** (`bootJar`); deployed via **Docker Compose**

## Commands

```bash
./gradlew bootRun              # Run with embedded Tomcat + DevTools hot reload
./gradlew test                 # Run all tests
./gradlew test --tests "com.softuni.homework.taskmanager.SomeTest"  # Single test class
./gradlew build                # Compile, test, package
./gradlew build -x test        # Build without tests
./gradlew bootJar              # Package as executable JAR
./gradlew clean build          # Full clean rebuild

docker compose up --build      # Build image and start postgres + app
docker compose down -v         # Stop and remove volumes
```

## Package Structure

Base package: `com.softuni.homework.taskmanager`

```
taskmanager/
  model/         ← JPA entities (User with Role enum)
  repository/    ← Spring Data repositories (JpaRepository)
  service/       ← Business logic (UserDetailsServiceImpl)
  security/      ← JwtUtil, JwtAuthenticationFilter
  web/           ← Spring MVC REST controllers
    dto/         ← Request/response DTOs
  config/        ← SecurityConfig
```

Templates and static assets are not used — this is a pure REST API.

## Architecture Notes

- All routes require `Authorization: Bearer <token>` except `/auth/**`
- JWT tokens are issued on `POST /auth/login` and validated by `JwtAuthenticationFilter`
- Sessions are STATELESS — no HttpSession, no cookies
- `application.properties` uses `${ENV_VAR:default}` — Docker env vars override; defaults work for local dev
- Local dev needs a PostgreSQL instance on `localhost:5432` (or use `docker compose up postgres`)
- `app.jwt.secret` must be a Base64-encoded string of at least 32 bytes for HS256
- Lombok is on the annotation processor — use `@Data`, `@Builder`, `@NoArgsConstructor`, etc. on entities and DTOs freely
