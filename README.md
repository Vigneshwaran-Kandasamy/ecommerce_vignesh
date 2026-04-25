# ecommerce_vignesh

A simple, dockerized e-commerce web app.

- **Backend:** Java 21, Spring Boot 3, Gradle, Spring Security + JWT
- **Frontend:** Angular 18 + Angular Material
- **Database:** PostgreSQL 16
- **Runtime:** Docker Compose (3 services: `db`, `backend`, `frontend`)

For the full architecture, module layout, REST API, data model, auth, future
payment plan, and UI consistency rules, see [`docs/DESIGN.md`](docs/DESIGN.md).

## Quick start

```bash
cp .env.example .env
docker compose up --build
```

Then open:

- User storefront: <http://localhost:4200>
- Backend API:    <http://localhost:8080/api>
- Postgres:       `localhost:5432` (see `.env`)

## Project layout

```
ecommerce_vignesh/
├── backend/        # Spring Boot 3 + Gradle
├── frontend/       # Angular 18 + Angular Material
├── docker-compose.yml
├── docs/
│   └── DESIGN.md
└── README.md
```

## Iteration plan

This repository currently contains **scaffolding only** (per agreed scope).
The next iterations will add: Product CRUD (admin), Product browse (user),
Cart + Order placement, JWT auth, then a pluggable Payment module.
See `docs/DESIGN.md` for the full roadmap.
