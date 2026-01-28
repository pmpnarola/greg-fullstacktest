# FullStackTest - Product Intake Demo

This is a Spring Boot + Kotlin demo that mirrors the stack described in the prompt:

- Spring Boot 4.x, Kotlin 2.1
- Postgres + Flyway migrations
- JdbcClient for DB access
- HTMX + Thymeleaf for server-rendered UI
- Web Awesome components + design tokens
- Scheduled product sync from `https://famme.no/products.json` (limited to 50)

## Quick start

1. Start Postgres:
   - `docker-compose up -d`
2. Run the app:
   - `./gradlew bootRun`
3. Open:
   - `http://localhost:8080`

Defaults are configurable via env vars:

```
DB_URL=jdbc:postgresql://localhost:5432/fullstacktest
DB_USER=postgres
DB_PASSWORD=postgres
```

## Key screens

- `/` — load products, add manual products, inline delete + featured toggle
- `/products/search` — live search by title (HTMX)
- `/products/{id}/edit` — update product details

## Scheduled sync

`ProductService` runs immediately at startup (`initialDelay=0`) and every 6 hours by default.
You can override it via:

```
app.sync.fixed-delay=PT6H
```

## IntelliJ workflow (per test requirements)

- Use IntelliJ Ultimate (EAP is free) for:
  - DB client: connect to `jdbc:postgresql://localhost:5432/fullstacktest`
  - Git client: commit changes
  - HTTP client: run `http/products.http`

## JVM + tooling

Gradle uses a Java 21 toolchain while compiling Kotlin bytecode to Java 17 (`jvmTarget=17`).
This keeps runtime compatibility while showcasing a newer JVM toolchain.

## Notes for the test checklist

- Web Awesome components: used for buttons + tokens in `app.css`.
- HTMX: load table, add product, delete, and toggle featured without full reload.
- Flyway: schema in `src/main/resources/db/migration/V1__init.sql`.
- JdbcClient: all DB access in `ProductRepository`.

## Extra feature (AI-generated)

Featured toggle:
From the product table, click "Toggle featured" to flip `featured=true/false`.
The table updates instantly with HTMX and shows a badge.

## Loom + public repo

I can’t create Loom recordings or push to GitHub from here, but the code is ready for you to:

1. Record a Loom walkthrough in IntelliJ.
2. Create a public GitHub repo and push the project.
