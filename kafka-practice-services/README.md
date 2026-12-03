# Kafka Practice – Starter Microservices (Kafka-free)

This repository contains three independent Spring Boot services. **Kafka is intentionally not included**:
- no Kafka dependency
- no Kafka configuration
- no producer or consumer
- no topics or broker

You will add Kafka yourself during the practical exercises.

## Architecture

- Order Service – `http://localhost:8081`
- Inventory Service – `http://localhost:8082`
- Notification Service – `http://localhost:8083`
- PostgreSQL – `localhost:5432`

Initially, Order Service communicates with Inventory and Notification using synchronous REST calls. This gives you a working baseline that you can later refactor to asynchronous Kafka events.

## Requirements

- Java 21
- Maven 3.9+
- Docker + Docker Compose

## 1. Start PostgreSQL

From the repository root:

```bash
docker compose up -d
```

The initialization script creates three databases:
- `order_db`
- `inventory_db`
- `notification_db`

If you already started the container before adding/changing `postgres/init.sql`, the init script will not run again. To reset the local database volume (this deletes its data):

```bash
docker compose down -v
docker compose up -d
```

## 2. Run the services

Open three terminals, from the repository root:

```bash
cd inventory-service
mvn spring-boot:run
```

```bash
cd notification-service
mvn spring-boot:run
```

```bash
cd order-service
mvn spring-boot:run
```

Run Inventory and Notification before Order Service because Order Service calls them over REST.

## 3. Test with Postman or curl

### Create an inventory product

```bash
curl -X POST http://localhost:8082/api/inventory/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Mechanical Keyboard","availableQuantity":20}'
```

The response includes the generated product `id`. Use that ID below.

### View inventory

```bash
curl http://localhost:8082/api/inventory/products
```

### Create an order

Replace `1` with the product ID returned by the previous request:

```bash
curl -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -d '{"productId":1,"quantity":2,"customerEmail":"customer@example.com"}'
```

Order Service:
1. asks Inventory Service to reserve stock through REST;
2. saves the order in `order_db`;
3. asks Notification Service to store a notification through REST.

### View orders

```bash
curl http://localhost:8081/api/orders
```

### View stored notifications

```bash
curl http://localhost:8083/api/notifications
```

## 4. Suggested Kafka learning exercises

Do these one at a time. Keep the original REST implementation initially so you can compare the two approaches.

1. Publish `OrderCreated` from Order Service.
2. Consume `OrderCreated` in Notification Service and remove the direct notification REST call.
3. Publish `StockReservationRequested` and consume it in Inventory Service.
4. Add a response event such as `StockReserved` / `StockReservationRejected`.
5. Add a topic with multiple partitions and inspect ordering.
6. Run two Notification Service instances in the same consumer group.
7. Explore offsets, acknowledgements, retries and a dead-letter topic.
8. Add idempotency so duplicate event delivery does not create duplicate notifications.

## Important design note

This is a learning starter, not a production-ready distributed transaction design. The current order flow makes synchronous REST calls and can encounter partial failure (for example, stock may be reserved before order persistence fails). Later, use this scenario to learn event-driven consistency, compensation, the transactional outbox pattern and idempotent consumers.

## Configuration

Each service has its own `application.yml`, port and database:
- Order: `order_db`, port 8081
- Inventory: `inventory_db`, port 8082
- Notification: `notification_db`, port 8083

Default local credentials are for development only. Change them before using this outside a local learning environment.
