# Digital Wallet Service

This project is a backend application for managing digital wallets. It is developed using Java 21 and Spring Boot.

## Architecture

I chose the **Modular Monolith** architecture for this project.

The project is small, its main business areas are clear, and I am developing it alone. For these reasons, using a microservices architecture at this stage would add unnecessary complexity.

The Modular Monolith approach keeps different parts of the application separate while allowing them to run as one application. If the project grows, some modules can be moved to separate services when there is a real need.

The main modules are:

- **Identity:** User registration, login, and JWT authentication.
- **Wallet:** Automatic wallet creation, wallet information, and balance retrieval.
- **Payment:** Wallet top-up logic and transaction records.
- **Shared:** Common configuration, security, and exception handling.

Modules communicate through their public API interfaces instead of directly accessing each other's internal implementation. User registration and wallet creation are connected through an application event.

## Database and Data Consistency

PostgreSQL is used to store users, wallets, and transactions. Flyway manages database schema changes.

The database uses foreign keys, unique constraints, check constraints, and indexes to protect data integrity and improve query performance.

Foreign keys between tables from different modules are used intentionally. They help keep data consistent at the database level, while the application code still keeps module boundaries separate.

### Pessimistic Locking

Pessimistic locking is used during wallet top-up. It locks the wallet row while the balance is being updated, so another request cannot update the same wallet at the same time.

I chose this approach because wallet balance updates need to be handled carefully. Optimistic locking with `@Version` is another option, but it may cause update conflicts and retries when multiple requests happen at the same time.

Pessimistic locking helps avoid these conflicts, but it can reduce performance when many requests wait for the same wallet lock.

### Idempotency

The wallet top-up API uses the `Idempotency-Key` header.

Each request is stored with its key and the ID of the wallet owner. A `request_hash` is also stored to check the request data.

If the same key is used again with different request data, the request is rejected. This helps prevent duplicate top-up operations when a request is sent more than once.

## Technologies

- Java 21
- Spring Boot 4
- Spring Security and JWT
- Spring Data JPA
- PostgreSQL 17
- Flyway
- Maven
- Docker Compose
- Swagger / OpenAPI
- JUnit 5 and Mockito

## Requirements

- JDK 21
- Docker Desktop
- Git

Maven does not need to be installed separately because the project includes the Maven Wrapper.

## Configuration

The application uses environment variables for database configuration and JWT signing.

| Variable | Default / Requirement |
|---|---|
| `DB_URL` | `jdbc:postgresql://127.0.0.1:5433/wallet_db` |
| `DB_USERNAME` | `wallet_user` |
| `DB_PASSWORD` | `wallet_password` |
| `JWT_SECRET` | Required |

The database variables have local development defaults. For other environments, use your own database credentials.

`JWT_SECRET` must be a securely generated Base64-encoded secret. Keep the secret private and never commit it to Git.

## Running the Application

### 1. Clone the repository

```bash
git clone https://github.com/baharmonfared/wallet-service.git
cd wallet-service
```

### 2. Start PostgreSQL

```bash
docker compose up -d
```

Check the database status:

```bash
docker compose ps
```

PostgreSQL runs on port `5433` on the host machine.

### 3. Generate and set the JWT secret

Generate a Base64-encoded secret (32 bytes) with OpenSSL. This works on Linux, macOS, and Git Bash on Windows:

```bash
openssl rand -base64 32
```

Then set the generated value as an environment variable.

For Windows PowerShell:

```powershell
$env:JWT_SECRET = "<generated-secret>"
```

For Linux or macOS:

```bash
export JWT_SECRET="<generated-secret>"
```

The variable is only valid in the current terminal session. If you run the application from an IDE, add `JWT_SECRET` to the run configuration instead.

### 4. Run the application

For Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

For Linux or macOS:

```bash
./mvnw spring-boot:run
```

Flyway migrations run automatically when the application starts.

## API Endpoints

All endpoints are available under `/api/v1`.

| Method | Endpoint | Description | Authentication |
|---|---|---|---|
| POST | `/auth/register` | Register a new user | No |
| POST | `/auth/login` | Login and receive an access token | No |
| GET | `/wallet` | Get the current user's wallet | Yes |
| GET | `/wallet/balance` | Get the current wallet balance | Yes |
| POST | `/wallet/top-up` | Add funds to the wallet | Yes |

### Wallet Top-up Example

The top-up endpoint requires an `Idempotency-Key` header.

```http
POST /api/v1/wallet/top-up
Authorization: Bearer <access-token>
Idempotency-Key: topup-001
Content-Type: application/json
```

Request body:

```json
{
  "amount": 100000
}
```

## API Documentation

After starting the application, Swagger UI is available at:

http://localhost:8080/swagger-ui/index.html

The OpenAPI specification is available at:

http://localhost:8080/v3/api-docs

You can use the **Authorize** button in Swagger UI to provide your JWT access token.

## Running Tests

PostgreSQL must be running before executing the tests.

For Windows:

```powershell
.\mvnw.cmd clean verify
```

For Linux or macOS:

```bash
./mvnw clean verify
```

## Future Improvements

The current version focuses on the main wallet features and the top-up process. Some additional features can be added in the future:

- Complete the Refresh Token flow to renew access tokens.
- Add money transfers between wallets.
- Add more automated tests for different scenarios and concurrent requests.
- Add a Dockerfile to run the application in a container.
- Add a CI pipeline with GitHub Actions to automate build and test execution.