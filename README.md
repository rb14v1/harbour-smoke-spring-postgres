Spring Boot 3.5 (Maven, Java 21) + spring-boot-starter-data-mongodb, no Dockerfile (Harbour generates it). Store: MongoDB via `MONGODB_URI` (wired to `spring.data.mongodb.uri`).
`GET /healthz` returns `ok`; `GET /smoke` inserts a document into `smoke_ping` and reads it back (500 with a message if `MONGODB_URI` is unset).
Listens on `PORT` (default 8080) via `server.port=${PORT:8080}`. The folder keeps its old name (`spring-postgres`) because the repo exists.
