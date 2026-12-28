# BC0409 Gift Card Fraud Prevention (sample-data demo)

Java 21 / Spring Boot 3.3.5 / Spring Security / Spring Data JPA / PostgreSQL / Flyway / JUnit 5 / Maven.

## Run locally
1. Install Java 21, Maven 3.9+, and Docker Compose.
2. `docker compose up -d db`
3. Set `ADMIN_PASSWORD` to a strong local demo secret (and `ADMIN_USER` optionally).
4. `mvn clean test` then `mvn spring-boot:run`

Create (admin Basic Auth):
`curl -u admin:$ADMIN_PASSWORD -H 'Content-Type: application/json' -d '{"amount":100.00}' http://localhost:8080/api/cards/create`

The response contains a synthetic cardNumber and PIN **once**. Save them only for this local demo.

Balance:
`curl -H 'Content-Type: application/json' -d '{"cardNumber":"REPLACE","pin":"REPLACE"}' http://localhost:8080/api/cards/balance`

Redeem:
`curl -H 'Content-Type: application/json' -d '{"cardNumber":"REPLACE","pin":"REPLACE","amount":25.00}' http://localhost:8080/api/cards/redeem`

Alerts (admin):
`curl -u admin:$ADMIN_PASSWORD http://localhost:8080/api/admin/alerts`

## Security and testing notes
- Issuance is administrator-only. 128-bit random hex card tokens and independent 8-digit PINs are generated using SecureRandom; BCrypt stores PIN hashes.
- Five bad PIN attempts lock a card. Failed attempts return a status (rather than throwing a rollback-causing exception) so the lock persists.
- PostgreSQL pessimistic row locks serialize spending against the same card; check and debit happen in one transaction.
- Demo-only in-memory per-IP throttle: 60 requests/minute, single-instance only. For deployment use a distributed gateway limiter, TLS, managed secrets, stronger admin identity, monitored alert delivery, and abuse-resistant card recovery.
- Audit logs contain a non-secret fingerprint, not PIN or raw card number. The fingerprint is a demo correlation value, not a cryptographic anonymization scheme.
- `/api/admin/alerts` reads stored lock alerts. No email/SIEM notification is configured.
- JUnit tests cover PIN lock, overspend, and issuance. **Integration/concurrency tests, 50,000 guesses and latency benchmarks have NOT been run or proven.**
- Never use production/client data. This project is a training reference, not production-ready payment software.
