# ecommerce_vignesh — Design Document

## 1. Goals

A simple e-commerce web application where:

- **Admin** can create, list, and update products.
- **Users** can browse products and place orders.
- **Online payment** is **out of scope for now** but the architecture must
  leave a clean seam to plug it in later.
- The UI must be **simple, easy to use, and visually consistent** across all
  current and future pages.

## 2. Tech stack

| Layer        | Choice                                  |
|--------------|-----------------------------------------|
| Backend      | Java 21, Spring Boot 3.3, Gradle        |
| Security     | Spring Security + JWT (stateless)       |
| Persistence  | Spring Data JPA + Flyway migrations     |
| Database     | PostgreSQL 16                           |
| Frontend     | Angular 18 + Angular Material 18        |
| Web server   | nginx (serves built Angular bundle)     |
| Container    | Docker + Docker Compose                 |
| Build (CI)   | Gradle wrapper inside Docker, npm in Docker |

> Note: The original request mentioned Bootstrap. We selected **Angular
> Material** as the agreed UI library because it gives Angular-native
> components, a consistent theme, and accessibility out of the box.

## 3. High-level architecture

```
                ┌──────────────────────────┐
                │ Browser (Angular 18 SPA) │
                └─────────────┬────────────┘
                              │ HTTPS / JSON
                              ▼
         ┌──────────────────────────────────────┐
         │  nginx  (serves SPA + reverse proxy  │
         │   /api -> backend:8080)              │
         └─────────────┬────────────────────────┘
                       │
                       ▼
         ┌──────────────────────────────────────┐
         │ Spring Boot 3 REST API (JWT secured) │
         │ Product / Order / User / Payment(*)  │
         └─────────────┬────────────────────────┘
                       │ JDBC
                       ▼
              ┌──────────────────┐
              │ PostgreSQL 16    │
              └──────────────────┘
       (*) Payment is a stub interface in v1.
```

## 4. Backend module layout

```
com.vignesh.ecommerce
├── EcommerceApplication
├── config/        # Security, CORS, OpenAPI, Jackson
├── common/        # Error handling, DTO base, pagination helpers
├── user/          # User entity, registration, roles (USER, ADMIN)
├── auth/          # Login, JWT issue/verify, filters
├── product/       # Product entity + admin CRUD + public read
├── order/         # Cart-less direct order in v1; OrderItem, Order, status
└── payment/       # PaymentGateway interface + NoopPaymentGateway impl
```

## 5. Data model (initial)

- **users**(id, email UNIQUE, password_hash, full_name, role, created_at)
- **products**(id, sku UNIQUE, name, description, price_cents, currency,
  stock_qty, image_url, active, created_at, updated_at)
- **orders**(id, user_id FK, status, total_cents, currency, placed_at,
  payment_ref NULL)
- **order_items**(id, order_id FK, product_id FK, qty, unit_price_cents)

Money is stored as integer **cents** to avoid floating-point issues.
Schema is managed via Flyway in `backend/src/main/resources/db/migration`.

## 6. REST API (v1)

Base path: `/api`

| Method | Path                       | Auth         | Purpose                       |
|--------|----------------------------|--------------|-------------------------------|
| POST   | `/api/auth/register`       | public       | Register a USER               |
| POST   | `/api/auth/login`          | public       | Returns JWT                   |
| GET    | `/api/products`            | public       | List active products (paged)  |
| GET    | `/api/products/{id}`       | public       | Get one product               |
| POST   | `/api/admin/products`      | ADMIN        | Create product                |
| PUT    | `/api/admin/products/{id}` | ADMIN        | Update product                |
| GET    | `/api/admin/products`      | ADMIN        | List all products (incl. inactive) |
| POST   | `/api/orders`              | USER         | Place an order (no payment)   |
| GET    | `/api/orders/me`           | USER         | List my orders                |
| GET    | `/api/admin/orders`        | ADMIN        | List all orders               |

All responses are JSON. Errors use a consistent envelope:
`{ "timestamp", "status", "error", "message", "path" }`.

## 7. Authentication & authorization

- Stateless **JWT** (HS256), 1-hour expiry by default (`JWT_EXPIRATION_MS`).
- Roles: `ROLE_USER`, `ROLE_ADMIN`. Method-level `@PreAuthorize` on admin
  endpoints. SPA stores the JWT in memory + `localStorage` and attaches it
  via an Angular HTTP interceptor.
- Initial ADMIN user is seeded via Flyway migration in dev/docker profile.

## 8. Payment — future-proofing plan

We deliberately add a thin abstraction now so the rest of the code never
needs to change when a real gateway is integrated.

```java
public interface PaymentGateway {
    PaymentResult charge(PaymentRequest req);
    PaymentResult refund(String paymentRef);
}
```

- v1 ships **`NoopPaymentGateway`** that immediately returns
  `PaymentResult.success("OFFLINE-" + UUID)` so orders can be placed.
- Order has a nullable `payment_ref` and a `status` enum:
  `PENDING_PAYMENT, PAID, FULFILLED, CANCELLED`.
- v2 will add a `StripePaymentGateway` (or similar) selected via Spring
  profile / config. Frontend will conditionally render a payment step
  based on a `/api/config` capability flag.

## 9. Frontend structure

```
frontend/src/app
├── app.component.*        # Shell: top toolbar + <router-outlet>
├── app.config.ts          # Providers: router, HTTP, Material theme
├── app.routes.ts
├── core/                  # Auth service, JWT interceptor, API base URL
├── shared/                # Shared Material components, pipes (currency)
└── features/
    ├── catalog/           # Public product list + product details
    ├── admin/             # Admin product list + create/edit dialogs
    ├── cart/              # Local cart state + checkout (no payment in v1)
    └── auth/              # Login + register pages
```

## 10. UI consistency rules

These rules apply to **every** page, current and future:

1. **Single Material theme** defined in `src/styles.scss`. No inline colors.
2. **Layout shell** = a `<mat-toolbar color="primary">` with app name +
   nav, then a centered `<main class="container">` (max-width 1100px,
   16px gutter). Every feature page renders inside this shell.
3. **Spacing scale**: 4 / 8 / 16 / 24 / 32 px only.
4. **Typography**: only Material typography classes (`mat-headline-*`,
   `mat-body-*`). No ad-hoc font sizes.
5. **Buttons**: primary action = `mat-flat-button color="primary"`;
   secondary = `mat-stroked-button`; destructive = `color="warn"`.
6. **Forms**: `mat-form-field appearance="outline"`, validation messages
   via `<mat-error>`. Submit buttons disabled until form is valid.
7. **Tables**: `mat-table` with `mat-paginator` + `mat-sort`.
8. **Feedback**: success/error via `MatSnackBar` (3s duration).
9. **Loading**: `<mat-progress-bar mode="indeterminate">` at top of page
   while data is loading; never block the whole screen.
10. **Money**: always rendered through a shared `MoneyPipe` that converts
    integer cents -> formatted currency.

## 11. Roadmap

1. **v0 (this commit)** — Repo scaffolding, Docker, design doc.
2. **v1** — Product CRUD (admin), public product list, JWT auth,
   order placement with `NoopPaymentGateway`.
3. **v2** — Cart UX polish, order history pages, image uploads.
4. **v3** — Real payment gateway integration, webhooks, refunds.
5. **v4** — Search/filtering, categories, inventory reservations.
