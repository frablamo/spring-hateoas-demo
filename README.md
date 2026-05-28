# hateoas-demo

A Spring HATEOAS REST API demo built with Kotlin and Spring Boot. Manages simple `Order` resources with hypermedia links (`self`, `orders`, `cancel`, `complete`) that change dynamically based on the order's state — a practical example of HATEOAS (Hypermedia as the Engine of Application State).

## Tech Stack

| | |
|---|---|
| **Language** | Kotlin 2.2.x (JVM) |
| **Framework** | Spring Boot 4.0.x |
| **Build** | Gradle (wrapper) |
| **Persistence** | Spring Data JPA / H2 in-memory |
| **HATEOAS** | Spring HATEOAS |
| **API docs** | SpringDoc OpenAPI (Swagger UI) |
| **Validation** | Jakarta Bean Validation |
| **Testing** | JUnit 5, MockMvc, Testcontainers |

## Prerequisites

- Java 21 JDK

## Quick Start

```bash
chmod +x ./gradlew
./gradlew bootRun
```

The app starts on `http://localhost:8080`.

## Running Tests

```bash
./gradlew test
```

## Useful URLs

| URL | Description |
|---|---|
| `http://localhost:8080/orders` | API base |
| `http://localhost:8080/swagger-ui.html` | Swagger UI |
| `http://localhost:8080/v3/api-docs` | OpenAPI spec (JSON) |
| `http://localhost:8080/h2-console` | H2 Console (`jdbc:h2:mem:ordersdb`) |

## API Reference

All endpoints are under `/orders`.

### `GET /orders` — List all orders

```bash
curl http://localhost:8080/orders
```

```json
{
  "_embedded": {
    "orderList": [
      {
        "id": 1,
        "description": "My order",
        "status": "IN_PROGRESS",
        "createdAt": "2026-05-28T12:00:00Z",
        "_links": {
          "self": { "href": "/orders/1" },
          "orders": { "href": "/orders" },
          "cancel": { "href": "/orders/1/cancel" },
          "complete": { "href": "/orders/1/complete" }
        }
      }
    ]
  },
  "_links": {
    "self": { "href": "/orders" }
  }
}
```

### `POST /orders` — Create an order

```bash
curl -X POST http://localhost:8080/orders \
  -H "Content-Type: application/json" \
  -d '{"description": "My first order"}'
```

Returns `201 Created` with the `Location` header pointing to the new resource.

### `GET /orders/{id}` — Get a single order

```bash
curl http://localhost:8080/orders/1
```

Returns `200` with the HAL resource, or `404` if not found.

### `POST /orders/{id}/cancel` — Cancel an order

```bash
curl -X POST http://localhost:8080/orders/1/cancel
```

- `200` — Order is now `CANCELLED`; `cancel`/`complete` links are removed.
- `409` — Order is not `IN_PROGRESS`.

### `POST /orders/{id}/complete` — Complete an order

```bash
curl -X POST http://localhost:8080/orders/1/complete
```

- `200` — Order is now `COMPLETED`; `cancel`/`complete` links are removed.
- `409` — Order is not `IN_PROGRESS`.

### Error format

```json
{ "message": "Order 99999 not found" }
```

| Status | Condition |
|---|---|
| `404 Not Found` | Order ID does not exist |
| `409 Conflict` | Invalid state transition (cancel/complete a non-`IN_PROGRESS` order) |

## HATEOAS Design

The `OrderModelAssembler` conditionally adds action links based on the order's status:

- **Always present:** `self` (link to this order), `orders` (link to collection)
- **Only when `IN_PROGRESS`:** `cancel`, `complete`
- **Terminal states** (`COMPLETED`, `CANCELLED`): no action links

This tells the client exactly what actions are available at any moment, eliminating the need to hardcode URLs or guess valid transitions.

## State Machine

```
IN_PROGRESS  ──►  COMPLETED
     │
     └──►  CANCELLED
```

Both `COMPLETED` and `CANCELLED` are terminal — no further transitions allowed.

## Bruno Collection

A [Bruno](https://www.usebruno.com/) API collection is available in the `bruno/` directory. Import it into Bruno to explore the API interactively.

## VS Code Setup

See `.vscode/extensions.json` for recommended extensions. The Gradle wrapper handles the build — no IDE plugin required.
