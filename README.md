# order-outbox-kafka

A small Spring Boot service that shows the **transactional outbox** pattern with an
**idempotent Kafka consumer**.

Saving an order to a database and then sending a Kafka message can go wrong in between:
the order is stored but the event is lost. Here the event is stored in an outbox table in the
same transaction as the order, and a scheduled publisher sends it to Kafka afterwards.

```
POST /api/orders -> [order + outbox row, one transaction]
                          |
                   OutboxPublisher -> Kafka (orders.placed) -> ProductSalesListener -> sales total
```

- **At-least-once delivery:** an outbox row is marked as published only after the broker acknowledges it.
- **Idempotent consumer:** handled event ids are stored, so a redelivered event is counted once.
- **Ordering:** messages are keyed by product, so one partition owns each product's total.

## Stack

Java 17, Spring Boot 3, Spring Data JPA, Spring Kafka, H2, JUnit 5, Embedded Kafka, GitHub Actions

## Run

Needs Java 17, Maven and Docker.

```bash
docker compose up -d
mvn spring-boot:run

curl -X POST localhost:8080/api/orders \
  -H 'Content-Type: application/json' -d '{"product":"keyboard","quantity":2}'
curl localhost:8080/api/sales/keyboard
```

## Test

`mvn verify` runs the full flow against an embedded Kafka broker, so Docker is not needed.

## Limits

- H2 is in memory, so data is lost on restart.
- The publisher assumes one running instance. Several instances would need row locking
  (for example `SELECT ... FOR UPDATE SKIP LOCKED`).
