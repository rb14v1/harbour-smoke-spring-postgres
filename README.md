Spring Boot 3.5 (Maven, Java 21), own multi-stage Dockerfile (non-root uid 10001). Store: PostgreSQL via `DATABASE_URL` (`postgresql://user:pass@host:port/db?opts`, converted to a `jdbc:` URL in code; `jdbc:` URLs also accepted).
`GET /healthz` returns `ok`; `GET /smoke` creates `smoke_ping` if needed, inserts a row and reads it back (500 if `DATABASE_URL` is unset).
Listens on `PORT` (default 8080) via `server.port=${PORT:8080}`.
