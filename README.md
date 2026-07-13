# E-Commerce Order Management System

A production-style **Spring Boot REST API** for managing products, categories, and customer orders, built with the same layered architecture and practices used in real industry codebases.

> Built to be a strong, talking-point-ready portfolio project — clean architecture, security, tests, and docs included.

## Features

- **JWT Authentication & Authorization** — stateless login/register with role-based access control (`ROLE_CUSTOMER`, `ROLE_ADMIN`)
- **Layered architecture** — Controller → Service → Repository, with DTOs at every boundary (entities are never exposed directly)
- **Business rules enforced server-side** — stock validation, atomic inventory decrement/restock, order ownership checks, price calculated from the database (never trusted from the client)
- **Centralized exception handling** via `@RestControllerAdvice` with a consistent JSON error envelope
- **Bean validation** on every request DTO with field-level error messages
- **Pagination & filtering** on product and order listings
- **OpenAPI/Swagger UI** for interactive API documentation
- **Unit tests** for the service layer using JUnit 5, Mockito, and AssertJ
- **Dockerized** — `Dockerfile` + `docker-compose.yml` (Postgres included)
- Runs instantly out of the box on an in-memory **H2** database — zero setup required

## Tech Stack

| Layer          | Technology                                   |
|----------------|-----------------------------------------------|
| Language       | Java 17                                       |
| Framework      | Spring Boot 3.2 (Web, Data JPA, Security, Validation) |
| Auth           | JWT (jjwt)                                    |
| Database       | H2 (dev) / PostgreSQL (prod profile)          |
| Docs           | springdoc-openapi (Swagger UI)                |
| Build tool     | Maven                                         |
| Testing        | JUnit 5, Mockito, AssertJ                     |
| Containerization | Docker, Docker Compose                      |

## Architecture

```
com.example.ecommerce
├── config          # Security config, OpenAPI config, startup data seeder
├── security         # JWT util, filter, UserDetailsService
├── entity           # JPA entities (User, Product, Category, Order, OrderItem)
├── repository        # Spring Data JPA repositories
├── dto
│   ├── request       # Request payloads with bean validation
│   └── response       # Response payloads (API never returns entities directly)
├── service           # Interfaces
│   └── impl           # Business logic implementations
├── controller         # REST endpoints
└── exception          # Custom exceptions + global handler
```

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+ (or use the included wrapper once generated: `./mvnw`)
- Docker (optional, for containerized run)

### Run locally (H2, zero config)

```bash
mvn clean install
mvn spring-boot:run
```

The API starts on `http://localhost:8080`.

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- H2 console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:ecommercedb`)

A default admin account is seeded automatically on first run:
```
email:    admin@example.com
password: Admin@12345
```

### Run with Docker (Postgres)

```bash
docker-compose up --build
```

### Run tests

```bash
mvn test
```

## API Overview

| Method | Endpoint                        | Auth          | Description                       |
|--------|----------------------------------|---------------|------------------------------------|
| POST   | `/api/auth/register`             | Public        | Register a new customer account   |
| POST   | `/api/auth/login`                | Public        | Login, returns JWT                |
| GET    | `/api/categories`                 | Public        | List all categories               |
| POST   | `/api/categories`                 | Admin         | Create a category                 |
| PUT    | `/api/categories/{id}`            | Admin         | Update a category                 |
| DELETE | `/api/categories/{id}`            | Admin         | Delete a category                 |
| GET    | `/api/products`                   | Public        | List products (paged, filterable) |
| GET    | `/api/products/{id}`              | Public        | Get product details               |
| POST   | `/api/products`                   | Admin         | Create a product                  |
| PUT    | `/api/products/{id}`              | Admin         | Update a product                  |
| DELETE | `/api/products/{id}`              | Admin         | Delete a product                  |
| POST   | `/api/orders`                     | Authenticated | Place an order                    |
| GET    | `/api/orders/my`                  | Authenticated | Get my orders                     |
| GET    | `/api/orders/{id}`                | Owner/Admin   | Get order details                 |
| GET    | `/api/orders`                     | Admin         | List all orders                   |
| PATCH  | `/api/orders/{id}/status`         | Admin         | Update order status                |
| POST   | `/api/orders/{id}/cancel`         | Owner/Admin   | Cancel an order (restocks items)  |

## Sample Requests

**Register**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"fullName":"Jane Doe","email":"jane@example.com","password":"SecurePass123"}'
```

**Login**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"jane@example.com","password":"SecurePass123"}'
```

**Create a category (admin token required)**
```bash
curl -X POST http://localhost:8080/api/categories \
  -H "Authorization: Bearer <ADMIN_JWT>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Electronics","description":"Gadgets and devices"}'
```

**Place an order**
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Authorization: Bearer <JWT>" \
  -H "Content-Type: application/json" \
  -d '{"shippingAddress":"221B Baker Street","items":[{"productId":1,"quantity":2}]}'
```

## Design Decisions Worth Highlighting (for interviews)

- **Server-computed pricing**: order totals are calculated from the product's current DB price, never from client input, to prevent price-tampering.
- **Atomic stock handling**: stock checks, decrements, and order creation happen inside a single `@Transactional` method so a failure rolls everything back consistently.
- **Ownership authorization**: order retrieval/cancellation checks that the requester is either the order's owner or an admin, implemented at the service layer (not just the controller) so the rule holds regardless of entry point.
- **DTOs everywhere**: entities are never serialized directly, decoupling the persistence model from the API contract.
- **Profiles**: `h2` profile for instant local development, `postgres` profile for a production-like setup — same codebase, different `application.yml` sections.

## Possible Extensions

- Add refresh tokens and token blacklisting on logout
- Add Kafka events for order lifecycle (placed, shipped, delivered)
- Add Redis caching for product catalog reads
- Add integration tests with Testcontainers
- Add rate limiting on auth endpoints

## License

MIT — free to use as a portfolio/learning project.
