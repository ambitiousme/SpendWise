# Notification-Service

A Kafka **consumer** — it never receives direct traffic for the events it reacts to. It listens
for things that happen in Auth-Service and Expense-Service and turns them into notifications,
persisting a history that users can query.

## Events consumed

| Topic                     | Published by      | Payload                                                        |
|----------------------------|--------------------|-----------------------------------------------------------------|
| `password-reset-topic`     | Auth-Service       | `userId`, `email`, `username`, `resetLink`                       |
| `email-verification-topic` | Auth-Service       | `userId`, `email`, `username`, `verificationLink`                 |
| `expense-created-topic`    | Expense-Service    | `expenseId`, `userId`, `amount`, `currency`, `category`, `expenseDate` |

## The cross-service contract: type aliases, not shared classes

Auth-Service and Expense-Service each publish JSON with a Kafka message header naming the
payload's type. Rather than making Notification-Service depend on those services' exact Java
packages (`com.auth.Auth.Service...`, `com.expense.Expense.Service...` — a real coupling
smell in a microservices setup), each producer's `application.yaml` maps its event class to a
short **alias** (`spring.kafka.producer.properties.spring.json.type.mapping`), e.g.:

```yaml
spring.json.type.mapping: passwordResetEvent:com.auth.Auth.Service.Kafka.Events.PasswordResetEvent
```

This service's `application.yaml` maps the *same* alias to its own local copy of the event
shape under `Kafka/Events/`. The alias is the actual contract; either side's package structure
can change freely without breaking the other.

## Reliability

- **Dedup**: `Notification` has a unique constraint on `(type, sourceReference)`. Kafka only
  guarantees at-least-once delivery, so a redelivered record (after a consumer restart mid-batch,
  for example) is detected and skipped rather than sending the same email twice.
- **Retry + DLT**: `KafkaConsumerConfig` wires a `DefaultErrorHandler` with a fixed backoff
  (3 retries, 2s apart). If a record still fails, it's published to `<topic>.DLT` instead of
  blocking that partition indefinitely or being silently dropped.
- **Delivery never blocks the producing service**: both Auth-Service and Expense-Service publish
  fire-and-forget — a Kafka hiccup logs a warning on the producer side but never fails the user's
  original request (signup, password reset, adding an expense).

## Delivery channel

`NotificationSender` is a one-method interface; the only implementation right now
(`ConsoleNotificationSender`) logs instead of sending real email/SMS, so the whole system runs
without needing SMTP/Twilio credentials. Swap in a real provider by implementing the interface
and marking it `@Primary` — nothing in the service or listener layer needs to change.

Expense alerts are `IN_APP` only, deliberately: this service only learns a user's `userId` from
`ExpenseCreatedEvent`, never their email — that's Auth-Service's data, not this service's to know.

## Endpoint

| Method | Path             | Description                                    |
|--------|------------------|-------------------------------------------------|
| GET    | `/notifications` | The current user's notification history, paginated, newest first |

Routed through the Gateway at `/notifications/**`; identity comes from the `X-User-Id` header
the Gateway already injects, same pattern as Expense-Service.

## Running locally

1. MySQL on `localhost:3309` with a database named `NotificationService` (or override via
   `DB_URL`/`DB_USERNAME`/`DB_PASSWORD`).
2. Eureka (ServiceDiscovery) on `localhost:8761`.
3. Kafka on `localhost:9092`.
4. `mvn spring-boot:run`

Watch the console log for `[NOTIFICATION]` lines to see deliveries as they happen.
