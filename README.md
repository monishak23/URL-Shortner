# Shortly: URL Shortener with Click Analytics

A URL shortener built with Spring Boot, PostgreSQL, Redis and an Angular dashboard.

## Features

- Short links with an auto-generated 7-char Base62 code or a custom code
- `302` redirects served through a Redis cache-aside layer (TTL, negative caching, invalidation on delete)
- Async click recording (timestamp, referrer, user-agent) to Postgres
- Per-link stats: total clicks and top referrers
- Redis sliding-window rate limiter on link creation (`429` + `Retry-After`)
- Angular dashboard with live-polling stats

## Tech stack

Java 21, Spring Boot 4, PostgreSQL 16, Redis 8, Angular 22, Docker Compose, k6

## Run locally

```bash
docker compose up -d                 # Postgres + Redis
./mvnw spring-boot:run               # backend on :8080 (Windows: .\mvnw.cmd)
cd frontend && npm install && npm start   # dashboard on :4200
```

## API

| Method | Path | Description |
|---|---|---|
| `POST` | `/api/links` | Create a link (`201`, or `429` if rate limited) |
| `GET` | `/{shortCode}` | Redirect (`302`) or `404` |
| `DELETE` | `/api/links/{shortCode}` | Delete link and evict cache |
| `GET` | `/api/links/{shortCode}/stats` | Total clicks and top referrers |
