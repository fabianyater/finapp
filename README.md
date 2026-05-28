# FinApp API

A RESTful API for personal finance management — income, expense tracking, budgeting, and shared accounts. Built with Spring Boot following hexagonal (ports & adapters) architecture.

## Table of Contents

- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Local Development](#local-development)
  - [Docker](#docker)
- [Environment Variables](#environment-variables)
- [API Reference](#api-reference)
- [Database](#database)
- [Testing](#testing)
- [Roadmap](#roadmap)

---

## Features

- **Authentication** — JWT-based auth with access and refresh tokens, rate limiting
- **Accounts** — Multiple account types (cash, bank, credit card), shared accounts via invitations
- **Transactions** — Expenses, income, and transfers between accounts with tagging and soft delete
- **Recurring Transactions** — Automated periodic transactions (daily / weekly / biweekly / monthly / yearly)
- **Categories** — Customizable categories with icon and color, pre-built templates
- **Budgets** — Per-category spending limits
- **Notifications** — In-app notifications with JSONB metadata for flexible payloads
- **CSV Export** — Export transactions with filtering
- **OpenAPI docs** — Swagger UI available at `/swagger-ui.html`

---

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 17 |
| Framework | Spring Boot 4.0.2 |
| Build | Gradle 9.3.0 |
| Database | PostgreSQL |
| Migrations | Flyway |
| ORM | Spring Data JPA / Hibernate |
| Mapping | MapStruct |
| Security | Spring Security + JJWT 0.12.6 |
| Rate Limiting | Bucket4j 8.10.1 |
| Docs | SpringDoc OpenAPI 3.0 |
| AI Integration | Anthropic Claude API (claude-haiku-4-5) |
| Testing | JUnit 5 + JaCoCo |

---

## Architecture

The project follows **Hexagonal Architecture** (Ports & Adapters):

```
src/main/java/com/fyr/finapp/
├── domain/
│   ├── api/          # Use case interfaces (inbound ports)
│   ├── model/        # Domain entities (User, Account, Transaction, …)
│   ├── spi/          # Repository interfaces (outbound ports)
│   ├── shared/       # Value objects (Money, Currency, Icon, Color, …)
│   └── exception/    # Domain exceptions
├── application/
│   └── usecase/      # Use case implementations
│       ├── account/
│       ├── auth/
│       ├── budget/
│       ├── category/
│       ├── recurring/
│       ├── transaction/
│       └── user/
└── adapters/
    ├── driving/
    │   └── http/     # REST controllers (inbound adapters)
    └── driven/
        ├── persistence/jpa/   # JPA entities, repositories, adapters
        └── security/          # JWT, encryption adapters
```

**Key design decisions:**
- Domain layer has zero framework dependencies
- Soft deletes via `deleted_at` timestamp (no hard deletes)
- Optimistic locking via `version` column on accounts and transactions
- JSONB column for flexible notification metadata
- Money values stored in cents (integer) to avoid floating-point issues

---

## Getting Started

### Prerequisites

- Java 17+
- PostgreSQL 14+
- Gradle 9+ (or use the wrapper `./gradlew`)

### Local Development

1. **Clone the repository**

```bash
git clone <repository-url>
cd finapp
```

2. **Start a local PostgreSQL instance** (example with Docker):

```bash
docker run -d \
  --name finapp-db \
  -e POSTGRES_DB=finapp \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  postgres:16-alpine
```

3. **Configure environment variables** — create a `.env` file or export:

```bash
export JWT_SECRET=your-very-long-secret-key-at-least-256-bits
export ANTHROPIC_API_KEY=your-anthropic-key   # optional, for AI features
```

4. **Run the application**

```bash
./gradlew bootRun --args='--spring.profiles.active=local'
```

The API will be available at `http://localhost:8080/api/v1`.  
Swagger UI: `http://localhost:8080/swagger-ui.html`

5. **Build a JAR**

```bash
./gradlew clean build
java -jar build/libs/finapp-0.0.1-SNAPSHOT.jar --spring.profiles.active=local
```

### Docker

**Build the image:**

```bash
docker build -t finapp:latest .
```

**Run the container:**

```bash
docker run -p 8081:8081 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e PGHOST=<db-host> \
  -e PGPORT=5432 \
  -e PGDATABASE=finapp \
  -e PGUSER=postgres \
  -e PGPASSWORD=postgres \
  -e JWT_SECRET=your-secret \
  -e ANTHROPIC_API_KEY=your-key \
  finapp:latest
```

The production image uses a multi-stage build (JDK 17 build → JRE 17 runtime) on Alpine, with JVM tuned to 64 MB min / 320 MB max heap and G1GC.

---

## Environment Variables

The internal admin dashboard is optional. Configure `DASHBOARD_TOKEN` on the API service to enable its metrics endpoint.

| Variable | Required | Default | Description |
|----------|----------|---------|-------------|
| `SPRING_PROFILES_ACTIVE` | Yes | — | `local` or `prod` |
| `JWT_SECRET` | Yes | — | JWT signing secret (min 256-bit) |
| `ANTHROPIC_API_KEY` | No | — | Claude API key for AI features |
| `PGHOST` | Yes | `localhost` | PostgreSQL host |
| `PGPORT` | No | `5432` | PostgreSQL port |
| `PGDATABASE` | Yes | `finapp` | Database name |
| `PGUSER` | Yes | `postgres` | Database user |
| `PGPASSWORD` | Yes | — | Database password |
| `PORT` | No | `8081` (prod) / `8080` (local) | Server port |

**JWT settings** (overridable via env/config):

| Variable | Default | Description |
|----------|---------|-------------|
| `jwt.expiration` | `3600` (1 hour) | Access token TTL in seconds |
| `jwt.refresh-expiration` | `2592000` (30 days) | Refresh token TTL in seconds |

---

## Admin Dashboard

Set `DASHBOARD_TOKEN` on the API service, then open `/admin/dashboard` on the deployed API domain and enter that token. If the token is not configured, the metrics endpoint stays disabled.

The first version shows global counts for users, verified users, active transactions, transactions created in the last 24 hours and 30 days, non-archived accounts, active recurring transactions, active subscriptions, and 14 days of signup and transaction activity. The page is served by this API and reads the same PostgreSQL database configured for Railway.

---

## API Reference

Base path: `/api/v1`

### Authentication

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/auth/login` | Login with email/password → returns access + refresh tokens |
| `POST` | `/auth/refresh` | Exchange refresh token → new access token |

### Users

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/users` | Register a new user |
| `GET` | `/users/me` | Get current user profile |
| `PUT` | `/users/me` | Update profile |
| `PUT` | `/users/me/preferences` | Update preferences (locale, currency, timezone, theme) |
| `DELETE` | `/users/me` | Delete account |

### Accounts

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/accounts` | Create account |
| `GET` | `/accounts` | List accounts (paginated, filterable) |
| `GET` | `/accounts/{id}` | Get account details |
| `PUT` | `/accounts/{id}` | Update account |
| `DELETE` | `/accounts/{id}` | Delete account |
| `POST` | `/accounts/{id}/archive` | Archive account |
| `POST` | `/accounts/{id}/unarchive` | Unarchive account |
| `GET` | `/accounts/{id}/members` | List account members |
| `POST` | `/accounts/{id}/members` | Invite a member |
| `DELETE` | `/accounts/{id}/members/{userId}` | Remove a member |

### Transactions

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/accounts/{accountId}/transactions` | Create transaction |
| `GET` | `/accounts/{accountId}/transactions` | List transactions (paginated) |
| `GET` | `/accounts/{accountId}/transactions/{id}` | Get transaction |
| `PUT` | `/accounts/{accountId}/transactions/{id}` | Update transaction |
| `DELETE` | `/accounts/{accountId}/transactions/{id}` | Soft delete |
| `POST` | `/accounts/{accountId}/transactions/{id}/restore` | Restore deleted transaction |
| `GET` | `/accounts/{accountId}/transactions/deleted` | List deleted transactions |
| `DELETE` | `/accounts/{accountId}/transactions/{id}/transfer` | Delete paired transfer |
| `GET` | `/accounts/{accountId}/transactions/export` | Export as CSV |
| `GET` | `/accounts/{accountId}/transactions/tags` | List tags |
| `PUT` | `/accounts/{accountId}/transactions/tags/{tag}` | Rename tag |
| `DELETE` | `/accounts/{accountId}/transactions/tags/{tag}` | Delete tag |

### Transfers

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/transfers` | Create transfer between accounts |

### Categories

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/categories/templates` | Get category templates |
| `POST` | `/categories/setup` | Initialize categories from templates |
| `GET` | `/categories/summary` | Spending summary by category |
| `POST` | `/categories` | Create category |
| `GET` | `/categories` | List categories |
| `GET` | `/categories/deleted` | List soft-deleted categories |
| `PUT` | `/categories/{id}` | Update category |
| `DELETE` | `/categories/{id}` | Soft delete |
| `POST` | `/categories/{id}/restore` | Restore category |

### Budgets

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/budgets` | List budgets |
| `POST` | `/budgets` | Create budget |
| `PUT` | `/budgets/{id}` | Update budget |
| `DELETE` | `/budgets/{id}` | Delete budget |

### Recurring Transactions

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/recurring-transactions` | List recurring transactions |
| `POST` | `/recurring-transactions` | Create recurring transaction |
| `PUT` | `/recurring-transactions/{id}` | Update |
| `DELETE` | `/recurring-transactions/{id}` | Delete |
| `POST` | `/recurring-transactions/{id}/toggle` | Toggle active/inactive |

### Invitations

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/invitations/pending` | List pending invitations |
| `POST` | `/invitations/{id}/accept` | Accept invitation |
| `POST` | `/invitations/{id}/decline` | Decline invitation |

### Notifications

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/notifications` | List notifications |
| `GET` | `/notifications/unread-count` | Get unread count |
| `POST` | `/notifications/read-all` | Mark all as read |

---

## Database

Migrations are managed by **Flyway** and run automatically on startup.

| Migration | Description |
|-----------|-------------|
| `V1__init_schema.sql` | Full initial schema — users, accounts, transactions, categories, budgets, recurring transactions, notifications, invitations |
| `V2__add_transfer_pair_id.sql` | Adds `transfer_pair_id` to transactions for paired transfer tracking |

**Notable schema features:**
- `pgcrypto` extension for secure ID generation
- `version` column for optimistic locking on accounts and transactions
- `deleted_at` for soft deletes on transactions, categories, and recurring transactions
- JSONB `metadata` column on notifications
- Composite indexes for common query patterns

---

## Testing

Run the test suite:

```bash
./gradlew test
```

Generate coverage report:

```bash
./gradlew jacocoTestReport
```

Enforce coverage thresholds:

```bash
./gradlew checkCoverage
```

**Coverage minimums:**

| Layer | Minimum |
|-------|---------|
| Overall | 60% |
| Domain | 70% |
| Application | 65% |
| Adapters | 55% |

Generated code (MapStruct mappers, DTOs, JPA entities, configs) is excluded from coverage.

---

## CORS

Allowed origins (configured in `SecurityConfig`):

- `http://localhost:3000` — local frontend
- `https://finapp-web-nine.vercel.app` — production frontend

---

## Roadmap

Planned features tracked in `TODO.md`:

- **Subscriptions** — Recurring transactions with pre-renewal alerts and trial tracking
- **Historical Balance** — Account balance as of a specific date
- **Month-to-Month Comparison** — Variance analysis vs. previous month
- **Multi-month Trends** — 6–12 month trend charts
- **Savings Goals** — Goal tracking with progress milestones
- **Advanced Notifications** — Unusual expense detection, monthly summaries, budget alerts
- **Activity Audit Log** — Full action history with diffs for shared accounts

---

## License

Private project — all rights reserved.
