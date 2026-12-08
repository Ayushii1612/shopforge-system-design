# ShopForge E-Commerce Platform

A production-minded, domain-first e-commerce platform designed around a modular monolith architecture. The project focuses on low-level design, concurrency safety, pricing correctness, and testable business logic rather than shipping a superficial feature set.

## Overview

This repository demonstrates how to build an e-commerce system that is correct under real-world constraints:

- Prevents overselling under concurrent inventory requests.
- Preserves purchase-time pricing snapshots for orders.
- Supports idempotent payment flows and event-driven confirmation.
- Keeps domain logic clean and framework-independent.
- Enforces architectural rules through automated tests.

The implementation is intentionally structured to be extendable from a modular monolith into a distributed, event-driven system without rewriting the core domain model.

## Project Goals

The project aims to showcase the following engineering principles:

- Clear domain boundaries and package structure.
- Shared value-object design for money, IDs, and SKUs.
- Use-case separation between domain, application, and infrastructure.
- Resilience under concurrency and payment retries.
- Explainable pricing and order lifecycles.
- Maintainable design documentation alongside code.

## Tech Stack

- Java 17
- Spring Boot 3.3.5
- Maven
- JUnit 5
- AssertJ
- ArchUnit
- PostgreSQL (target system of record)
- Redis (used as optional cache/data store layer in the target architecture)
- React + Vite (planned for the frontend layer in the broader architecture)

## Architecture Approach

This project follows a modular monolith design based on a clean domain model:

- `shared` contains framework-free domain primitives such as IDs, `Money`, and SKU types.
- Each business area has its own `domain`, `application`, and `infrastructure` package layout.
- All business rules live in plain Java domain classes.
- Spring/JPA imports are restricted to infrastructure or application layers.
- Cross-module coupling is intentionally minimized.

### Core Business Modules

- `catalog` — Product and variant management.
- `cart` — Cart composition and item selection logic.
- `pricing` — Decorator-based pricing and discount calculations.
- `inventory` — Stock management and reservation semantics.
- `order` — Order creation and lifecycle transitions.
- `payment` — Payment authorization and result handling.
- `shipping` — Shipping quotes and shipment tracking.
- `user` — Customer/account identity and role model.
- `notification` — Event and communication messaging model.

## System Qualities Emphasized

### 1. Oversell Prevention

The inventory model reserves stock atomically and validates quantity availability before creating a reservation.

### 2. Pricing Correctness

Order totals are based on purchase-time snapshots, while pricing calculations remain explicit and testable using decorators.

### 3. Payment Resilience

The target flow isolates payment network calls from database transactions and relies on idempotency and confirmation patterns such as webhooks and reconciliation.

### 4. Architecture Enforcement

ArchUnit tests enforce that domain code does not depend on Spring or JPA types, preserving the separation of business logic from infrastructure.

## Project Structure

```text
.
├── docs/
│   ├── ARCHITECTURE.md
│   ├── DECISIONS.md
│   ├── EVOLUTION.md
│   └── REQUIREMENTS.md
├── src/
│   ├── main/java/com/shop/
│   │   ├── catalog/
│   │   ├── cart/
│   │   ├── pricing/
│   │   ├── inventory/
│   │   ├── order/
│   │   ├── payment/
│   │   ├── shipping/
│   │   ├── user/
│   │   ├── notification/
│   │   └── shared/
│   └── test/java/com/shop/
├── pom.xml
├── .gitignore
├── README.md
└── target/
```

## Domain Model Highlights

### Shared Value Objects

The project uses value objects for common identifiers and monetary values:

- `Money`
- `Sku`
- `UserId`
- `OrderId`
- `PaymentId`
- `ReservationId`

These types centralize validation and reduce invalid state at the edge of the domain.

### Pricing Design

The pricing layer uses a decorator-style composition model to combine:

- Base price
- Discounts
- Coupon logic
- Taxes
- Delivery fees

This keeps price calculation modular and explainable rather than embedding a long chain of conditionals.

### Inventory Design

The inventory flow includes:

- Stock availability checks
- Reservation creation
- Reservation expiration/release semantics
- Commit logic for confirmed purchase

This is the essential mechanism for avoiding duplicate stock allocation in concurrent checkout scenarios.

## Running the Project

### Prerequisites

- Java 17+
- Maven 3.9+
- Docker (optional, for local infrastructure if used later)

### Build and Test

```bash
mvn clean test
```

### Run the Application

```bash
mvn spring-boot:run
```

## Current Status

The repository now includes the complete core domain model, an architecture test suite, and the first application-level checkout orchestration slice.

Implemented behavior includes:

- cart loading and validation
- ordered SKU reservation
- automatic reservation rollback on checkout failure
- purchase-time order item snapshots
- shipping quote lookup
- idempotency-key-aware payment authorization
- checkout result composition
- JPA inventory and reservation persistence with H2 integration coverage
- JPA cart and order aggregate persistence with purchase-time price snapshots
- JPA payment persistence with idempotency-key lookup
- REST `POST /api/v1/checkout` endpoint with validation DTOs
- fixed shipping quote adapter
- JWT signup/login endpoints with BCrypt password hashing
- stateless Spring Security with customer, seller, and admin role rules
- public catalog search REST endpoints
- authenticated cart get/add/update/remove REST endpoints
- HMAC-signed payment webhook reconciliation endpoint
- idempotent processed-event storage for repeated deliveries
- scheduled reservation TTL cleanup
- idempotent expired-reservation stock restoration
- admin inventory reconciliation endpoint
- PostgreSQL runtime configuration with environment-based credentials

## Frontend

The React storefront is available in `frontend/`.

```bash
cd frontend
npm install
npm run dev
```

The Vite development server runs at `http://localhost:5173` and proxies `/api` requests to Spring Boot on port `8080`.

## Docker Compose

Run the full stack with PostgreSQL, Spring Boot, and the frontend:

```bash
docker compose up --build
```

Services:

- Frontend: `http://localhost:5173`
- Backend: `http://localhost:8080`
- PostgreSQL: `localhost:5432`

## Documentation

Detailed design notes and architectural decisions are captured in the `docs` folder:

- [Requirements](docs/REQUIREMENTS.md) — Scope and product goals.
- [Architecture](docs/ARCHITECTURE.md) — Package structure and service flow.
- [Decisions](docs/DECISIONS.md) — Trade-offs and rationale.
- [Evolution](docs/EVOLUTION.md) — Design evolution and lessons learned.

## Testing Strategy

The test suite focuses on real behavior and domain correctness:

- Unit tests for entities and value objects.
- Architecture tests via ArchUnit.
- Regression checks for domain invariants.
- Validation for payment, pricing, and stock logic.

The project intentionally prefers correctness and explicit design over a large but shallow feature set.

## License

This project is intended for learning, design exploration, and system architecture practice.

## Summary

ShopForge is a practical example of how to design an e-commerce platform with a solid architectural foundation: modular boundaries, domain purity, safe inventory handling, explainable pricing, and resilient payment workflows.