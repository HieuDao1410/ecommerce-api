# E-commerce Mini REST API

A backend REST API for a mini online store, built with **Spring Boot**. Supports role-based access (ADMIN/USER), product catalog with pagination & search, shopping cart, and **transactional checkout with stock management**.

> Second personal project, built after [task-management-api](https://github.com/HieuDao1410/task-management-api) to practice more advanced backend concepts: entity relationships, pagination, role-based authorization, and database transactions.

## Features

- **JWT authentication** with two roles:
  - `USER` — browse products, manage their cart, place orders
  - `ADMIN` — manage products & categories (seeded automatically: `admin/admin123`)
- **Product catalog** — categories & products (`@ManyToOne` relationship), public browsing
- **Pagination, search & sorting** — `?keyword=&categoryId=&page=&size=&sort=price,asc`
- **Shopping cart** — add/update/remove items, quantity merging, stock checks
- **Transactional checkout** (`@Transactional`) — deducts stock atomically: if any item has insufficient stock, the whole order is rolled back (no partial stock deduction)
- **Price snapshot** — order items store the product name & price at purchase time, so old orders stay correct when prices change
- **Validation & centralized error handling** — consistent JSON errors (400/401/404)
- **Unit tests** — checkout logic tested with JUnit 5 + Mockito (success, insufficient stock, empty cart)
- **Swagger UI** for interactive API docs
- **Responsive Web Storefront** — built-in HTML5/CSS3/JavaScript UI (`index.html`, `detail.html`, `login.html`) consuming the REST API

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 17 |
| Framework | Spring Boot 4.1.0 |
| Security | Spring Security + JWT (jjwt) |
| Data | Spring Data JPA (Hibernate) |
| Database | MySQL 8 |
| Frontend | HTML5, CSS3, Vanilla JavaScript |
| Docs | springdoc-openapi (Swagger UI) |
| Testing | JUnit 5, Mockito |
| Build | Maven |

## Domain Model

```
User (role: USER/ADMIN)
Category 1 ──< Product (price: BigDecimal, stock)
User     1 ──< CartItem >── 1 Product
User     1 ──< Order 1 ──< OrderItem (snapshot: productName, price at purchase)
```

## Getting Started

### Prerequisites
- Java 17+, MySQL 8 running locally

### Run
```bash
git clone https://github.com/HieuDao1410/ecommerce-api.git
cd ecommerce-api
./mvnw spring-boot:run
```
The database `ecommerce_db` and an `admin/admin123` account are created automatically on first run. Override credentials with env vars: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`.

### Web Storefront & API Docs
- Storefront UI: `http://localhost:8080/`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

## API Endpoints

### Auth (public)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register (role USER), returns JWT + role |
| POST | `/api/auth/login` | Log in, returns JWT + role |

### Catalog (GET public / writes ADMIN only)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/products?keyword=&categoryId=&page=&size=&sort=` | Search products (paginated) |
| GET | `/api/products/{id}` | Product detail |
| POST/PUT/DELETE | `/api/products...` | Manage products (ADMIN) |
| GET | `/api/categories` | List categories |
| POST/PUT/DELETE | `/api/categories...` | Manage categories (ADMIN) |

### Cart & Orders (require `Authorization: Bearer <token>`)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/cart` | My cart |
| POST | `/api/cart` | Add item `{productId, quantity}` |
| PUT | `/api/cart/{itemId}` | Update quantity `{quantity}` |
| DELETE | `/api/cart/{itemId}` | Remove item |
| POST | `/api/orders` | **Checkout** the cart (transactional) |
| GET | `/api/orders` | My order history |
| GET | `/api/orders/{id}` | Order detail (own orders only) |

### Example: checkout flow
```bash
# 1. Login
curl -X POST localhost:8080/api/auth/login -H "Content-Type: application/json" \
  -d '{"username":"khach1","password":"123456"}'

# 2. Add to cart
curl -X POST localhost:8080/api/cart -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" -d '{"productId":1,"quantity":2}'

# 3. Place the order (stock is deducted atomically)
curl -X POST localhost:8080/api/orders -H "Authorization: Bearer <token>"
```

## Running Tests
```bash
./mvnw test
```
Key test cases: successful checkout deducts stock & clears cart; insufficient stock throws and **nothing is persisted** (rollback); empty cart is rejected.

## Possible Future Improvements
- Order status management (admin updates PENDING → COMPLETED)
- Payment gateway integration (VNPay/Stripe sandbox)
- Docker Compose (app + MySQL)
- Pessimistic/optimistic locking for high-concurrency stock updates

## Author
Built by **Dao Van Hieu** — [github.com/HieuDao1410](https://github.com/HieuDao1410)
