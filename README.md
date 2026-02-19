# Körber Java Microservices Assignment — Solution

This repository contains two Spring Boot microservices:

- **inventory-service** (port **8081**)  
- **order-service** (port **8080**)

They communicate via REST. Data is stored in **H2 in-memory DB** and loaded at startup via **Liquibase** (`<loadData>` from CSV).

## Prerequisites
- Java **17**
- Maven **3.9+**

## Run

### 1) Start Inventory Service
```bash
cd inventory-service
mvn spring-boot:run
```

### 2) Start Order Service (in another terminal)
```bash
cd order-service
mvn spring-boot:run
```

Order Service calls Inventory Service using `inventory.base-url` (default `http://localhost:8081`).
Override if needed:
```bash
mvn spring-boot:run -Dspring-boot.run.arguments=--inventory.base-url=http://localhost:8081
```

## API

### Inventory Service
- `GET /inventory/{productId}`  
  Returns batches sorted by `expiryDate` ascending.
- `POST /inventory/update`  
  Decrements stock from batches after an order is placed.

Example:
```bash
curl -s http://localhost:8081/inventory/1005 | jq
```

### Order Service
- `POST /order`  
  Places an order by:
  1. Fetching batches from Inventory Service
  2. Reserving from earliest-expiring batches first (FIFO by expiry)
  3. Posting the reservation back to Inventory Service
  4. Persisting the order in its H2 DB

Example:
```bash
curl -s -X POST http://localhost:8080/order \
  -H 'Content-Type: application/json' \
  -d '{"productId":1002,"quantity":3}' | jq
```

## Swagger (optional but included)
- Inventory: `http://localhost:8081/swagger-ui.html`
- Order: `http://localhost:8080/swagger-ui.html`

## Tests
Run all tests from repo root:
```bash
mvn test
```

Each service includes:
- **Unit tests**: JUnit 5 + Mockito
- **Integration tests**: `@SpringBootTest` + H2 + MockMvc

## Notes / Design
- Inventory service uses a **Factory Pattern** (`InventoryHandlerFactory`) to choose an `InventoryHandler`.  
  Today it returns the default handler, but it’s structured to allow future logic additions without changing controllers.
- Reservation is done from earliest-expiring batches first. If total available quantity is insufficient, Order Service returns **409 CONFLICT**.

