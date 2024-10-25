# 🍔 NearBite

[![CI](https://github.com/ruihanchen/NearBite/actions/workflows/ci.yml/badge.svg)](https://github.com/ruihanchen/NearBite/actions/workflows/ci.yml)

Full-stack food delivery app. Customers find nearby restaurants on a map, order food, and track status in real time. Owners manage menus and fulfill orders from a dashboard.

I built the first version in 2022 as a side project — a food delivery app centered around Berkeley restaurants I actually went to, with map-based discovery and real-time order tracking. It worked, but after two years of code reviews and production incidents at work, I came back and realized how much my standards had changed. This is the rewrite.

```mermaid
graph LR
    subgraph Frontend
        React["React 18 + Leaflet"]
    end
 
    subgraph Backend
        API["Spring Boot 3.2"]
        WS["WebSocket STOMP"]
    end
 
    PG[(PostgreSQL 14)]
    Redis[(Redis 6.2)]
 
    React -->|REST + JWT| API
    React <-->|STOMP| WS
    API --> PG
    API -->|cart, JWT blacklist| Redis
```

## Tech Stack

| Layer | Stack |
|---|---|
| Backend | Java 17, Spring Boot 3.2, Spring Security, jjwt 0.12 |
| Database | PostgreSQL 14, Flyway migrations, Redis 6.2 |
| Frontend | React 18, TypeScript 5, Vite 5, React Query, Tailwind CSS, Leaflet, react-hot-toast |
| Testing | JUnit 5, Testcontainers, Vitest, Testing Library |
| Infra | Docker, GitHub Actions CI |

## Quick Start

```bash
git clone https://github.com/ruihanchen/NearBite.git && cd NearBite
cp env.example .env
docker compose up --build -d --wait
docker compose exec -T postgres psql -U postgres -d nearbite < seed.sql
cd frontend && npm install && npm run dev
```

Backend on port 8080. Frontend on port 3000.

The app starts with 16 seed restaurants around Berkeley, pre-loaded menus, and two demo accounts (password: `password123`):

| Role | Email               |
|---|---------------------|
| Customer | ruihan@berkeley.edu |
| Owner | linda@ashatea.com   |

## Screenshots

![Home page with map and restaurant cards](screenshots/home.png)

![Cart with balance and top-up](screenshots/cart.png)

![Order history with real-time status updates](screenshots/orders.png)

![Owner dashboard with earnings and order management](screenshots/dashboard.png)

## V1 → V2: What Changed

**RuntimeException → custom exceptions.** V1 threw `RuntimeException` for everything. Business errors, auth failures, validation problems. The frontend couldn't tell "your balance is too low" from "the server crashed." My first PR at work got rejected for exactly this. V2 has `BadRequestException`, `ForbiddenException`, `ConflictException`, all caught by a single `@ControllerAdvice` that returns consistent JSON error responses.

**ddl-auto=update → Flyway.** V1 let Hibernate manage the schema. After using managed migrations at work for two years, `ddl-auto=update` on a personal project felt wrong. V2 has six versioned migrations (`V1__init_schema.sql` through `V6__fix_order_total_precision.sql`) and runs `ddl-auto=validate` so Hibernate only checks, never modifies.

**3 unit tests → 41 tests with Testcontainers.** V1 had basic unit tests for distance math and order status transitions, but nothing that hit real infrastructure. V2 has 34 backend tests and 7 frontend tests. The backend suite includes integration tests with Testcontainers hitting real Postgres and Redis. The backend suite includes integration tests with Testcontainers hitting real Postgres and Redis. One test throws 10 concurrent orders at the same user balance to prove the optimistic lock holds and the CHECK constraint prevents overdraft. Not chasing coverage numbers. Every test exists because it caught something.

**CRA + JavaScript → Vite + TypeScript.** Migrated off Create React App (EOL) to Vite 5. Converted the frontend to TypeScript with a typed API client, typed context providers, and typed WebSocket messages. `catch (err: any)` became `catch (err: unknown)` with `axios.isAxiosError` guards.

**alert() → toast notifications.** V1 had 13 `window.alert()` calls. It was 2022 and I didn't know better. V2 uses react-hot-toast with a centralized `getErrorMessage()` utility. `window.confirm()` stays for two destructive actions (cancel order, delete menu item) because a custom modal for two call sites is over-engineering.

**No CI → GitHub Actions.** Backend and frontend tests run in parallel on every push. Backend job uses `mvn verify` with Testcontainers. Frontend job runs `npm test` with Vitest.

## Engineering Decisions

**Server-driven order transitions.** V1 had the order state machine duplicated in the frontend (`TRANSITIONS` constant in TypeScript, copy-pasted from the Java enum). If the backend state machine changed, the frontend silently diverged. V2 puts `validTransitions` on every `OrderResponse`. The frontend dropdown reads from the server response. One source of truth, zero sync bugs.

**Haversine SQL instead of PostGIS.** The nearby restaurant search uses a native SQL Haversine formula. PostGIS would give proper spatial indexing and better performance at scale, but it adds a Postgres extension dependency and a more complex Docker setup. For 16 seed restaurants in a 5-mile radius, Haversine with a full scan works fine. I'd switch to PostGIS if the dataset grew past a few hundred.

**Redis cart is fire-and-forget.** Cart data lives in Redis. If Redis goes down after an order is placed, the cart clear fails and the user sees stale items on refresh. That's annoying but not harmful, because the order already committed to Postgres. Adding distributed transactions between Postgres and Redis would be the TicketFlow approach to this problem, but for ephemeral cart data it's not worth the complexity.

**Idempotent order placement.** Double-clicking "Place Order" shouldn't create two orders. The frontend generates a `crypto.randomUUID()` idempotency key, and the backend stores it with a unique constraint. The tricky part is the race condition: two requests with the same key both pass the early check, both enter the transaction, and the second one hits the constraint. Instead of returning a 409 (which breaks idempotency semantics), the loser catches `DataIntegrityViolationException` outside the `TransactionTemplate`, queries back the winner's order, and returns it. Same response either way.

**TransactionTemplate over @Transactional for order placement.** Placing an order touches the database (deduct balance, create order) and then kicks off side effects (clear the Redis cart, push a WebSocket update to the owner). If the whole method sits inside `@Transactional`, the DB connection stays checked out while those side effects run. Redis is fast until it isn't — one slow network call and you're holding a connection pool slot hostage. `TransactionTemplate` lets me scope the transaction to just the DB writes and release the connection before anything else happens. Side effects fire through `@TransactionalEventListener(AFTER_COMMIT)`, so they only run if the order actually committed, and by that point the connection is already back in the pool. This also made the idempotency logic cleaner — the `DataIntegrityViolationException` catch needs to happen outside the transaction boundary, and `TransactionTemplate` makes that boundary impossible to miss.

## What's Still Missing

**Rate limiting.** There's no rate limit on `/api/auth/login`. I thought about adding Bucket4j, but rate limiting without monitoring creates false confidence. You set a limit, have no metrics to know if it's the right limit, no alerts to know when someone's hitting it, and no dashboard to see attack patterns. Production would need rate limiting, request logging to a SIEM, and alerting as a package.

**WebSocket scaling.** Order status updates go through an in-memory STOMP broker. This works for a single instance. With multiple instances behind a load balancer, a status update on instance A won't reach a WebSocket connection on instance B. Production would use Redis pub/sub as the broker, or switch to a dedicated message broker.

**Spatial indexing.** The Haversine query does a full table scan with trig functions on every row. Acceptable for the current dataset, but anything past a few hundred restaurants needs PostGIS with a spatial index.

**Geolocation.** Restaurant discovery uses a hardcoded center point (Berkeley, CA) for distance calculations. A production app would use the browser Geolocation API and fall back to IP-based location. The Haversine query and distance sorting already work with any coordinates — only the default center needs to change.

**Token storage.** JWT tokens are stored in localStorage, which is readable by any JavaScript on the page. An XSS vulnerability in a third-party dependency could leak the token. The production answer is HttpOnly cookies with CSRF protection, but that complicates the dev setup for a project where the frontend and backend run on different ports. I went with localStorage and a 24-hour expiry as an acceptable tradeoff for a portfolio project.