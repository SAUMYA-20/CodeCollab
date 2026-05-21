# CodeCollab Architecture

## High-Level Design

CodeCollab follows **clean architecture** with layered modules:

```
Presentation  → Controllers, WebSocket Handlers
Application   → Services, Event Handlers, Processors
Domain        → Entities, Enums, Interfaces (Strategies)
Infrastructure→ Repositories, Docker Executor, Redis
```

## Request Flow (REST)

1. `RateLimitFilter` (Bucket4j per IP)
2. `JwtAuthenticationFilter` validates Bearer token
3. Controller validates DTO (`@Valid`)
4. Service executes business logic
5. `GlobalExceptionHandler` maps errors to `ApiResponse`

## Realtime Flow (WebSocket)

```
Client connect → JWT query param validation
              → RoomSessionRegistry.register()
              → ROOM_JOIN broadcast

Client message → CollaborationWebSocketHandler
              → WsEventHandler chain (Strategy-like)
              → RoomBroadcastService → all room sessions
```

### Conflict Handling

- Last-write-wins for code changes with DB persistence on each `CODE_CHANGE`
- Cursor updates are ephemeral (not persisted)
- Synchronized block on `WebSocketSession.sendMessage()` prevents concurrent write issues

## Code Execution Pipeline

```
RUN_CODE (WS) or POST /execution/run
    → CodeExecutionService.runAsync() [CompletableFuture]
    → ExecutionStrategyFactory.getStrategy(language)
    → DockerSandboxExecutor (network=none, memory/cpu limits)
    → ExecutionLog persisted
    → CONSOLE_OUTPUT broadcast
```

## Submission Judging Pipeline

```
POST /submissions
    → Submission saved (PENDING)
    → SubmissionQueue.enqueue() [BlockingQueue]
    → SubmissionProcessor consumers (4 threads)
    → Run each TestCase via CodeExecutionService
    → Update verdict (ACCEPTED, WA, TLE, etc.)
```

## Multithreading

| Component | Mechanism |
|-----------|-----------|
| Room sessions | `ConcurrentHashMap` |
| Code execution | `ThreadPoolTaskExecutor` (4-16 threads) |
| Submissions | Fixed thread pool + `LinkedBlockingQueue` |
| Async runs | `@Async` + `CompletableFuture` |
| WebSocket send | `synchronized(session)` |

## Security

- BCrypt password hashing (strength 12)
- JWT access (15 min) + refresh tokens (7 days) with revocation
- Role-based access (`@PreAuthorize` ready, ADMIN routes)
- Docker: `--network none`, memory/CPU/pids limits
- SQL injection: JPA parameterized queries
- XSS: JSON API (no HTML rendering)
- CSRF: Disabled for stateless JWT API
- Rate limiting: 120 req/min per IP

## Scalability Path (Microservice-Ready)

Modules map to potential services:

- `auth-service`, `room-service`, `problem-service`
- `execution-worker` (horizontal scale with queue)
- `websocket-gateway` (Redis pub/sub for multi-instance broadcast)

Redis pub/sub stub is configured via `RedisTemplate` for future cross-node WebSocket fan-out.

## Optional Extensions

- WebRTC voice/video (separate signaling server)
- AI hints (OpenAI integration in `hint-service`)
- Leaderboard (Redis sorted sets)
- Session replay (record `CODE_CHANGE` events to event store)
