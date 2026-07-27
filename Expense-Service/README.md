# Expense-Service

The core business service for SpendWise: lets an authenticated user record, browse, and analyze
their expenses. Runs behind the API Gateway and registers with Eureka as `EXPENSE-SERVICE`
(already routed at `Path=/expenses/**` in the Gateway).

## How identity reaches this service

The Gateway validates the caller's JWT and forwards their identity as the `X-User-Id` header.
`UserContextFilter` requires that header on every request (except `/actuator/**` and the
Swagger routes) and rejects anything missing it with `401` — so this service fails closed if it
is ever reached directly instead of through the Gateway. Controllers get the id for free via the
`@CurrentUser String userId` parameter.

## Data model

`Expense`: `description`, `item`, `quantity`, optional `unitPrice`, `amount`, `currency`,
`category`, `paymentMethod`, `expenseDate` (when it happened), plus audit timestamps.

If `amount` isn't supplied, it's computed as `unitPrice * quantity`. One of the two is required.

## Endpoints

| Method | Path                | Description                                          |
|--------|---------------------|-------------------------------------------------------|
| POST   | `/expenses`         | Create an expense                                     |
| GET    | `/expenses/{id}`    | Get a single expense you own                          |
| GET    | `/expenses`         | List with filters (`from`, `to`, `category`, `paymentMethod`, `search`), sorting, pagination |
| PUT    | `/expenses/{id}`    | Update an expense you own                              |
| DELETE | `/expenses/{id}`    | Delete an expense you own                              |
| GET    | `/expenses/summary` | Total spend + category breakdown + top items for a `from`/`to` range |
| GET    | `/expenses/trend`   | Monthly totals for the last `months` (default 6)      |

Full interactive docs at `/swagger-ui.html` once running.

## Running locally

1. MySQL running on `localhost:3308` with a database named `ExpenseService` (or override via
   `DB_URL`/`DB_USERNAME`/`DB_PASSWORD`).
2. Eureka server (ServiceDiscovery) running on `localhost:8761`.
3. Kafka running on `localhost:9092` (optional — publishing failures are logged, not fatal).
4. `mvn spring-boot:run`

## Notable design choices

- **JPA Specifications** power `/expenses` filtering so query params combine freely without a
  combinatorial explosion of repository methods.
- **Ownership is enforced at the query level** (`findByExpenseIdAndUserId`, not
  `findById` + a manual check) so there's no code path where a fetched entity could belong to
  someone else.
- **`ExpenseCreatedEvent`** is published to Kafka on creation (fire-and-forget) — this is the
  hook for a future budget-alert or analytics service to subscribe to without this service
  needing to know about them.
- Every request needs `X-User-Id`, but a token-driven, per-request-header approach was chosen
  over Spring Security's full authentication machinery here (unlike Auth-Service) because this
  service never issues or validates JWTs itself — trusting the Gateway's already-verified header
  is the right amount of complexity for an internal service, not a shortcut around security.

## Suggested next steps for the wider project

- A `Budget-Service` consuming `ExpenseCreatedEvent` to warn users approaching a monthly limit.
- Bring service versions in line — this service uses Spring Boot 3.5.11 / Spring Cloud 2025.0.1
  to match Gateway/ServiceDiscovery; Authentication-Service is still on 3.4.5.
- Add Flyway/Liquibase migrations before this goes anywhere near production; `ddl-auto: update`
  is fine for local dev only.
