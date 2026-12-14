# approvaljwt — Approval Workflow API (HttpOnly cookie JWT + CSRF)

Spring Boot 4.2.0 · Java 17 · MongoDB · Spring Security · JJWT 0.13.0 · springdoc-openapi 3.2.1

`POST /api/auth/login` puts the JWT in an HttpOnly cookie `accessToken`. CSRF protection is on:
call `GET /api/auth/csrf`, then send the `XSRF-TOKEN` cookie value in the `X-XSRF-TOKEN` header
on every POST / PUT / PATCH / DELETE (Swagger UI does this automatically).

## Run
```bash
docker compose up -d      # or set MONGODB_URI for Atlas
mongoimport --uri="mongodb://localhost:27017/approval_flow_db" --collection=users    --jsonArray --file=sample-data/users.json
mongoimport --uri="mongodb://localhost:27017/approval_flow_db" --collection=requests --jsonArray --file=sample-data/requests.json
./mvnw spring-boot:run
```
Swagger UI: http://localhost:8080/swagger-ui/index.html
All seeded users use password `Password@123` (e.g. admin@approvalflow.test, asha@approvalflow.test).
`suresh@approvalflow.test` is inactive (login returns 401).
