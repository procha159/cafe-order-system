# Cafe Order System

A backend for taking coffee shop orders that stays responsive when the payment provider doesn't.

**Java 21 · Spring Boot 4.2 · PostgreSQL 18 · RabbitMQ 4 · Flyway · Testcontainers · Docker Compose**

> **Status: in progress.** The foundation is running: database, message broker, schema migrations and integration tests. The order endpoints are being built now. See the [roadmap](#roadmap) for what is done and what is planned.

## The problem

A customer orders a coffee, and the payment provider is slow or down. If the API waits for payment before replying, the customer waits too, and a failure can lose the order.

This project separates **accepting an order** from **taking payment**. The API saves the order and replies straight away. A background worker then handles payment, retries failures, and sets aside anything it can't process so that no order disappears silently.

## How the system connects

This is the target design. Solid lines work today; dotted lines are planned.

```mermaid
flowchart LR
    client([Customer or barista])
    api[Order API]
    db[(PostgreSQL)]
    queue[[RabbitMQ order queue]]
    worker[Payment worker]
    payment[Simulated payment service]
    dlq[[Dead-letter queue]]

    client -->|HTTP| api
    api -.->|save as PENDING| db
    api -.->|publish order| queue
    queue -.->|consume| worker
    worker -.->|charge, with timeout and retry| payment
    worker -.->|PAID or PAYMENT_FAILED| db
    queue -.->|repeated failures| dlq
```

The application already connects to both PostgreSQL and RabbitMQ, and integration tests cover each connection. The dotted lines are the order logic that will use them.

## Design decisions

| Decision | Why |
|---|---|
| Take payment in the background | A slow payment provider shouldn't slow down ordering |
| RabbitMQ rather than Kafka | This is a work queue, not an event stream; per-message retries and dead-lettering fit it well |
| Flyway owns the schema, Hibernate only validates it | Schema changes are versioned and reviewable |
| Separate request and response records | The API can change independently of the database entity |
| Integration tests use real PostgreSQL and RabbitMQ containers | They catch problems that mocks and in-memory databases hide |

## Roadmap

- [x] Project foundation: Docker Compose, schema migration, health checks, integration tests
- [ ] **Endpoints:** create and fetch orders (routes and validation done, service logic in progress)
- [ ] **Messaging:** publish orders, process them in a worker, handle duplicate messages safely
- [ ] **Resilience:** timeouts, retries with backoff, circuit breaker, dead-letter queue
- [ ] **Security:** JWT authentication; customers see their own orders, baristas see all

## Run it locally

You need Java 21 and Docker running.

```bash
./gradlew bootRun
```

This starts PostgreSQL and RabbitMQ from `compose.yaml`, applies the migrations, and starts the API on port 8080.

| What | Where |
|---|---|
| Health check | http://localhost:8080/actuator/health |
| RabbitMQ dashboard | http://localhost:15672 (`cafe` / `cafe-local`, local use only) |

Run the tests, which use their own temporary containers:

```bash
./gradlew test
```

## API

| Method | Path | Purpose | Status |
|---|---|---|---|
| `POST` | `/orders` | Create an order | Validation works; saving in progress |
| `GET` | `/orders/{id}` | Fetch an order | In progress |

```bash
curl -i -H 'Content-Type: application/json' \
  -d '{"customerName":"Sam","item":"Flat white","quantity":2}' \
  localhost:8080/orders
```

Invalid orders return `400` with a standard problem-details body. Valid ones return `501 Not Implemented` until the service logic is finished.

## Project structure

```
src/main/java/com/cafe/orders/order/
├── OrderController.java    HTTP routes
├── OrderService.java       business logic
├── OrderRepository.java    database access
├── Order.java              JPA entity
├── OrderStatus.java        PENDING, PAID, PAYMENT_FAILED
└── dto/                    request and response records
src/main/resources/db/migration/   Flyway SQL migrations
src/test/java/                     integration tests
```
