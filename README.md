# Wallet Service

A backend application for managing digital wallets. It is built with Java 21 and Spring Boot 4.

This project is still in progress. The main flow works: register, login, wallet creation, balance, and top-up with an idempotency key. Some parts are not finished yet. They are listed in the Current Status section below.

## Current Status

Working:
- Register and login with JWT
- Automatic wallet creation after registration
- Wallet info and balance
- Wallet top-up with `Idempotency-Key`, row locking, and a request hash

Not finished yet:
- Error handling is incomplete. Sending the same `Idempotency-Key` with a different amount returns 500 (it should be 409). A zero amount returns 409 (it should be 400).
- The refresh token table exists, but the refresh flow is not implemented.
- Tests are minimal. I tested the locking and idempotency manually, but I have not written automated concurrency tests yet.
- A few dependencies on `internal` classes between modules are still there and need cleanup.
- Redis is in `docker-compose.yml`, but the application does not use it yet. I added it for possible future use, like rate limiting.
- Top-up has no payment gateway. It adds the amount directly to the wallet.

## Architecture

I chose a Modular Monolith. The project is small, the business areas are clear, and I am working on it alone, so microservices would add extra complexity for now.

The main modules are:

- **Identity:** registration, login, and JWT authentication
- **Wallet:** automatic wallet creation, wallet info, and balance
- **Payment:** top-up logic and transaction records
- **Shared:** common configuration and security

Modules talk to each other through public API interfaces, not through each other's internal classes. Registration and wallet creation are connected with an application event. The event runs in the same transaction, so if creating the wallet fails, the registration is rolled back too.

## Database

PostgreSQL stores users, wallets, and transactions. Flyway manages the schema changes. I used foreign keys, unique constraints, check constraints, and indexes to keep the data consistent. Money values are `BigDecimal` in the code and `NUMERIC(19,2)` in the database.

I added foreign keys between tables of different modules on purpose. It keeps the data consistent while everything is in one database. If the modules are split later, these would need to change to ID references.

## Locking and Idempotency

Top-up uses pessimistic locking. It locks the wallet row while the balance is updated, so two requests cannot change the same wallet at the same time. I chose it over optimistic locking because optimistic locking can cause conflicts and retries when many requests come together. The downside is that requests for the same wallet have to wait for each other. I have not measured the effect on performance yet.

The top-up endpoint uses the `Idempotency-Key` header. Each request is saved with its key, its wallet, and a `request_hash`. There is also a unique constraint on the wallet and the key.

- Same key and same data: the first transaction is returned and the balance does not change again.
- Same key and different data: the request should be rejected with 409 (right now it returns 500).

## Technologies

Java 21, Spring Boot 4, Spring Security and JWT, Spring Data JPA, PostgreSQL 17, Flyway, Maven, Docker Compose, Swagger / OpenAPI, JUnit 5 and Mockito.

## Requirements

- JDK 21
- Docker Desktop
- Git

Maven is included through the Maven Wrapper.

## Configuration

| Variable | Default / Requirement |
| --- | --- |
| `DB_URL` | `jdbc:postgresql://127.0.0.1:5433/wallet_db` |
| `DB_USERNAME` | `wallet_user` |
| `DB_PASSWORD` | `wallet_password` |
| `JWT_SECRET` | Required |

`JWT_SECRET` must be a Base64-encoded secret. Keep it private and never commit it to Git.

## Running the Application

1. Clone the repository:

```bash
git clone https://github.com/baharmonfared/wallet-service.git
cd wallet-service
```

2. Start the services and check them:

```bash
docker compose up -d
docker compose ps
```

PostgreSQL runs on port 5433.

3. Generate a secret and set it as an environment variable:

```bash
openssl rand -base64 32
```

Windows PowerShell:

```powershell
$env:JWT_SECRET = "<generated-secret>"
```

Linux or macOS:

```bash
export JWT_SECRET="<generated-secret>"
```

If you run the app from an IDE, add `JWT_SECRET` to the run configuration.

4. Run the application:

```bash
./mvnw spring-boot:run
```

On Windows, use `.\mvnw.cmd spring-boot:run`. Flyway migrations run automatically when the app starts.

## API Endpoints

All endpoints are under `/api/v1`.

| Method | Endpoint | Description | Auth |
| --- | --- | --- | --- |
| POST | `/auth/register` | Register a new user | No |
| POST | `/auth/login` | Login and get an access token | No |
| GET | `/wallet` | Get the current user's wallet | Yes |
| GET | `/wallet/balance` | Get the wallet balance | Yes |
| POST | `/wallet/top-up` | Add funds to the wallet | Yes |

Top-up example:

```http
POST /api/v1/wallet/top-up
Authorization: Bearer <access-token>
Idempotency-Key: topup-001
Content-Type: application/json

{
  "amount": 100000
}
```

## API Documentation

Swagger UI: http://localhost:8080/swagger-ui/index.html

OpenAPI: http://localhost:8080/v3/api-docs

Use the Authorize button in Swagger UI to add your JWT token.

## Running Tests

PostgreSQL must be running first.

```bash
./mvnw clean verify
```

On Windows, use `.\mvnw.cmd clean verify`. The test suite is small for now.

## Future Improvements

- Fix the error handling and status codes
- Add concurrency and integration tests with Testcontainers
- Finish the refresh token flow
- Clean up the remaining `internal` dependencies between modules
- Add a double-entry ledger, then transfers between wallets
- Add a Dockerfile and a CI pipeline with GitHub Actions
- Use Redis only when there is a real need, like rate limiting
