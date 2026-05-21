# CodeCollab

Production-ready full-stack realtime collaborative coding interview platform (LeetCode + VS Code Live Share style).

## Tech Stack

| Layer | Technologies |
|-------|-------------|
| Backend | Java 17, Spring Boot 3.2, Spring Security JWT, WebSocket, JPA, PostgreSQL, Redis, Docker sandbox |
| Frontend | React 18, TypeScript, Vite, Monaco Editor, Tailwind CSS, Zustand |
| DevOps | Docker Compose (optional), Nginx, Maven |

## Architecture

```
┌─────────────┐     REST/WS      ┌──────────────────────────────────────┐
│   React     │◄────────────────►│         Spring Boot API              │
│   Frontend  │                  │  Auth │ Room │ Problem │ Execution  │
└─────────────┘                  │  Submission │ WebSocket Handlers     │
                                 └──────┬───────────────┬───────────────┘
                                        │               │
                                 ┌──────▼──────┐ ┌──────▼──────┐
                                 │ PostgreSQL  │ │    Redis    │
                                 └─────────────┘ └─────────────┘
                                        │
                                 ┌──────▼──────┐
                                 │ Docker      │
                                 │ Sandbox     │
                                 └─────────────┘
```

## Project Structure

```
codecollab/
├── backend/          # Spring Boot (clean architecture modules)
├── frontend/         # React + Monaco
├── nginx/            # Reverse proxy config
├── docs/             # ER diagram, design docs
└── docker-compose.yml
```

### Backend Modules

- `auth/` – Signup, login, JWT, refresh tokens
- `user/` – User profile
- `room/` – Create/join/leave rooms, participants
- `problem/` – Coding problems + admin CRUD
- `websocket/` – Realtime collaboration (code, cursor, console)
- `execution/` – Strategy pattern + Docker sandbox
- `submission/` – Producer-consumer queue judging
- `security/` – JWT filter, UserPrincipal
- `config/` – Security, async, Redis, rate limiting
- `common/` – DTOs, enums, ApiResponse wrapper

## Design Patterns Used

- **Strategy** – `LanguageExecutionStrategy` (Java/Python/C++)
- **Factory** – `ExecutionStrategyFactory`
- **Observer** – WebSocket event handlers (`WsEventHandler`)
- **Producer-Consumer** – `SubmissionQueue` + `SubmissionProcessor`
- **Builder** – Lombok builders on entities/DTOs
- **Singleton** – `RoomSessionRegistry` (ConcurrentHashMap)

## WebSocket Events

| Event | Description |
|-------|-------------|
| `ROOM_JOIN` | User connected to room |
| `ROOM_LEAVE` | User disconnected |
| `CODE_CHANGE` | Shared editor content update |
| `CURSOR_MOVE` | Cursor position sync |
| `RUN_CODE` | Execute code with stdin |
| `CONSOLE_OUTPUT` | stdout/stderr broadcast |
| `SUBMISSION_RESULT` | Judge verdict (extensible) |
| `USER_TYPING` | Typing indicator |

Connect: `ws://host/ws/collaborate?token=<JWT>&roomCode=<CODE>`

## Quick Start (No Docker)

The default **dev** profile runs without Docker, PostgreSQL, or Redis:

- **Database:** embedded H2 (file store at `backend/data/codecollab`)
- **Code execution:** local `javac`/`java`, `python`, and `g++` on your PATH
- **Redis:** disabled (not required for core features)

### Prerequisites

- Java 17+ and Maven 3.9+
- Node.js 20+
- For **Run Code** locally: JDK on PATH, Python 3, and g++ (MinGW/MSYS2 on Windows)

### 1. Backend

No global Maven install needed — use the included wrapper.

**Windows (PowerShell or cmd):**
```powershell
cd backend
.\run-dev.ps1
```
Or: `.\run-dev.cmd` / `.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev` (requires `JAVA_HOME` pointing at JDK 17+).

**macOS / Linux:**
```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

If you prefer a system Maven install: `mvn spring-boot:run -Dspring-boot.run.profiles=dev`

API: http://localhost:8080  
Swagger: http://localhost:8080/swagger-ui.html  
H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./data/codecollab`, user `sa`, empty password)

**Seeded accounts (dev profile):**
- Admin: `admin@codecollab.dev` / `Admin@123`
- Demo: `demo@codecollab.dev` / `Demo@1234`

### 2. Frontend

```bash
cd frontend
npm install
npm run dev
```

App: http://localhost:5173

---

## Optional: Docker / PostgreSQL

### Docker Compose (full stack)

Requires [Docker Desktop](https://docs.docker.com/desktop/). Starts Postgres, Redis, backend, and frontend:

```bash
docker compose up --build
```

Infrastructure only:

```bash
docker compose up -d postgres redis
```

Then run the backend with Postgres: `.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev,postgres` and set `DB_*` env vars from `.env.example`.

### Isolated code execution (Docker sandbox)

Set `DOCKER_ENABLED=true` when Docker is installed. The backend runs user code in disposable containers instead of on the host.

## API Overview

| Method | Endpoint | Auth |
|--------|----------|------|
| POST | `/api/v1/auth/signup` | No |
| POST | `/api/v1/auth/login` | No |
| POST | `/api/v1/auth/refresh` | No |
| GET | `/api/v1/users/me` | Yes |
| POST | `/api/v1/rooms` | Yes |
| POST | `/api/v1/rooms/{code}/join` | Yes |
| GET | `/api/v1/problems` | No |
| POST | `/api/v1/execution/run` | Yes |
| POST | `/api/v1/submissions` | Yes |
| CRUD | `/api/v1/admin/problems` | ADMIN |

All responses use `ApiResponse<T>` wrapper: `{ success, message, data, errorCode, timestamp }`.

## Testing

```bash
cd backend
./mvnw test          # or .\mvnw.cmd test on Windows
```

## Production Notes

- Set strong `JWT_SECRET` (256+ bits)
- Use `spring.profiles.active=prod` with `ddl-auto=validate`
- Dev runs without Docker by default; enable `DOCKER_ENABLED=true` only on hosts with Docker for isolated execution
- Mount Docker socket in backend container for isolated code execution
- Configure Nginx TLS termination in production

## Documentation

- [ER Diagram & Schema](docs/DATABASE.md)
- [High-Level Design](docs/ARCHITECTURE.md)

## License

MIT
