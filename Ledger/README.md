# Ledger 🏦

A tiny personal ledger REST API — record deposits and withdrawals, view your balance, and browse your transaction history.

Built with **Spring Boot 3** and **Java 17**. Data is stored in-memory (a plain `ArrayList`) — no database required.

---

## Tech Stack

| Layer     | Technology                 |
|-----------|----------------------------|
| Framework | Spring Boot 3.2            |
| Language  | Java 17                    |
| Storage   | In-memory (`ArrayList`)    |
| Build     | Gradle                     |
| Testing   | JUnit 5 + Spring Boot Test |

---

## Project Structure

```
src/
├── main/java/com/ledger/
│   ├── LedgerApplication.java          # Entry point
│   ├── controller/LedgerController.java # REST endpoints (4 routes)
│   ├── model/
│   │   ├── Transaction.java            # Immutable record (id, type, amount, description, timestamp)
│   │   └── TransactionRequest.java     # Incoming request DTO
│   └── service/LedgerService.java      # Business logic + in-memory store
└── test/java/com/ledger/
    └── LedgerApplicationTests.java
```

---

## Getting Started

### Prerequisites
- Java 17+
- No other software required

### Run

```bash
./gradlew bootRun
```

API starts at **http://localhost:8080**

### Test

```bash
./gradlew test
```

### Build a standalone JAR

```bash
./gradlew bootJar
java -jar build/libs/ledger-0.0.1-SNAPSHOT.jar
```

---

## API Reference

Base URL: `http://localhost:8080/api/ledger/{accountId}`

The `accountId` is any unique string that identifies an account (e.g. `ACC-001`, `user-42`).
Each account has its own isolated balance and transaction history.

| Method | Endpoint                        | Description                        |
|--------|---------------------------------|------------------------------------|
| `POST` | `/{accountId}/deposit`          | Record a deposit                   |
| `POST` | `/{accountId}/withdraw`         | Record a withdrawal                |
| `GET`  | `/{accountId}/transactions`     | View account transaction history   |
| `GET`  | `/{accountId}/balance`          | View account balance               |

### Request body (deposit & withdraw)

```json
{
  "amount": 500.00,
  "description": "Optional note"
}
```

---

## Example Requests

### Deposit into account ACC-001
```bash
curl -X POST http://localhost:8080/api/ledger/ACC-001/deposit \
  -H "Content-Type: application/json" \
  -d '{"amount": 1000.00, "description": "Monthly salary"}'
```

### Withdraw from account ACC-001
```bash
curl -X POST http://localhost:8080/api/ledger/ACC-001/withdraw \
  -H "Content-Type: application/json" \
  -d '{"amount": 250.00, "description": "Groceries"}'
```

### View balance for account ACC-001
```bash
curl http://localhost:8080/api/ledger/ACC-001/balance
# {"balance": 750.00}
```

### View transaction history for account ACC-001
```bash
curl http://localhost:8080/api/ledger/ACC-001/transactions
```

---

## Error Responses

All errors return HTTP `400 Bad Request` with a JSON body:

```json
{ "error": "<reason>" }
```

| Scenario                        | Error message                         |
|---------------------------------|---------------------------------------|
| Amount ≤ 0 or missing           | `Amount must be a positive value`     |
| Withdrawal exceeds balance      | `Insufficient funds: balance is X`    |

---

## Assumptions

1. **Account ID is caller-supplied** — any non-blank string is accepted as an account identifier (e.g. `ACC-001`, `user-42`). There is no account registration step; an account implicitly exists the moment its first transaction is recorded.
2. **Accounts are fully isolated** — balance and transaction history are scoped per `accountId`. One account's funds are never visible to another.
3. **No negative balance** — a withdrawal that would take the account balance below zero is rejected with a `400`.
4. **Amount must be positive** — zero and negative amounts are rejected.
5. **Description is optional** — it can be `null` or omitted from the request body.
6. **Data is not persisted** — all transactions are stored in an `ArrayList` and are lost on restart.
7. **No authentication or authorisation** — as specified in the assignment.
8. **No atomic/transactional guarantees** — as specified; basic `synchronized` is used only to prevent list corruption under concurrent access.
