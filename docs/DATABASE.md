# CodeCollab Database Design

## ER Diagram

```mermaid
erDiagram
    USERS ||--o{ REFRESH_TOKENS : has
    USERS ||--o{ ROOMS : hosts
    USERS ||--o{ ROOM_PARTICIPANTS : joins
    USERS ||--o{ SUBMISSIONS : submits
    USERS ||--o{ EXECUTION_LOGS : runs
    USERS ||--o{ WEBSOCKET_SESSIONS : connects

    ROOMS ||--o{ ROOM_PARTICIPANTS : contains
    ROOMS }o--|| PROBLEMS : assigns
    ROOMS ||--o{ WEBSOCKET_SESSIONS : tracks

    PROBLEMS ||--o{ TEST_CASES : has
    PROBLEMS ||--o{ SUBMISSIONS : judged_on

    USERS {
        uuid id PK
        string username UK
        string email UK
        string password_hash
        string display_name
        enum role
        boolean enabled
        timestamp created_at
    }

    ROOMS {
        uuid id PK
        string room_code UK
        string name
        uuid host_id FK
        uuid problem_id FK
        enum status
        text shared_code
        enum language
        int max_participants
    }

    ROOM_PARTICIPANTS {
        uuid id PK
        uuid room_id FK
        uuid user_id FK
        boolean is_host
        timestamp joined_at
    }

    PROBLEMS {
        uuid id PK
        string title
        text description
        enum difficulty
        text constraints
        text examples
        int time_limit_ms
        int memory_limit_mb
    }

    TEST_CASES {
        uuid id PK
        uuid problem_id FK
        text input
        text expected_output
        boolean hidden
        int order_index
    }

    SUBMISSIONS {
        uuid id PK
        uuid user_id FK
        uuid problem_id FK
        text code
        enum language
        enum verdict
        int passed_tests
        int total_tests
    }

    EXECUTION_LOGS {
        uuid id PK
        uuid user_id
        enum language
        text stdout
        text stderr
        enum verdict
    }

    REFRESH_TOKENS {
        uuid id PK
        string token UK
        uuid user_id FK
        timestamp expires_at
        boolean revoked
    }

    WEBSOCKET_SESSIONS {
        uuid id PK
        string session_id UK
        uuid room_id FK
        uuid user_id FK
        boolean active
    }
```

## Indexes

- `users.email`, `users.username` (unique)
- `rooms.room_code` (unique)
- `submissions.user_id`, `submissions.problem_id`
- `refresh_tokens.token` (unique)
