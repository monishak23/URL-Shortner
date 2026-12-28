# Shortly: URL Shortener with Click Analytics

A URL shortener built with Spring Boot, PostgreSQL, Redis and an Angular dashboard.

## Frontend repo link

[Frontend Repo](https://github.com/monishak23/url-shortner-frontend)

## Screenshots

<img width="1901" height="910" alt="{67D6F1C0-A207-4795-84F3-A0B02746B288}" src="https://github.com/user-attachments/assets/1cfe84b9-7023-4884-b0f8-c19925eb17cc" />

<img width="857" height="495" alt="{7B88328E-569A-4E19-AF54-13A0EB85D81A}" src="https://github.com/user-attachments/assets/59f4c63b-ff7d-4122-a45c-a6186754c196" />

<img width="1044" height="611" alt="{2B856274-7489-479D-BDB5-4471E455E13E}" src="https://github.com/user-attachments/assets/b516121d-62ef-4563-b75c-d08d1da83d6f" />

<img width="1090" height="556" alt="{7B934415-7A92-4238-8584-C4E0A30C562D}" src="https://github.com/user-attachments/assets/d1fd43f1-945f-48f9-aff7-73a48cc0b0c7" />

<img width="1069" height="562" alt="{1C481BE1-1227-4A35-930B-94A7553C6575}" src="https://github.com/user-attachments/assets/552b9dec-f299-4350-99aa-1ffbfab6f3bc" />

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
