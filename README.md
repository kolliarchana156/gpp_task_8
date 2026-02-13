
```markdown
# Spring Boot Locking Strategies Demo

This project demonstrates and compares **Pessimistic** and **Optimistic** locking strategies in Spring Boot using JPA. It simulates concurrent order processing to show how each strategy handles race conditions.

## Project Structure
* **src/**: Spring Boot application source code.
* **docker-compose.yml**: Orchestrates the app and PostgreSQL database.
* **Dockerfile**: Multi-stage build for the application.
* **concurrent-test.ps1**: PowerShell script for concurrency testing.
* **db/init.sql**: Database initialization script.

## Prerequisites
* Docker & Docker Compose
* Java 17+ (optional, for local development)

## Setup & Execution

1. **Start the Application**
   Run the following command to build and start the services:
   ```bash
   docker-compose up --build

```

Wait until you see the log: `Started LockingDemoApplication in ... seconds`.

2. **Run Concurrency Tests**
Open a PowerShell terminal and use the provided script.
**Test Pessimistic Locking (Expect 20 Successes, 0 Conflicts):**
```powershell
.\concurrent-test.ps1 -Mode pessimistic -Requests 20 -Quantity 1

```


**Test Optimistic Locking (Expect ~5 Successes, ~15 Conflicts):**
```powershell
.\concurrent-test.ps1 -Mode optimistic -Requests 20 -Quantity 1

```



## API Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| POST | `/api/orders/pessimistic` | Places an order using Pessimistic Write Lock. |
| POST | `/api/orders/optimistic` | Places an order using Optimistic Locking (@Version). |
| GET | `/api/products/{id}` | Gets current product state (stock & version). |
| POST | `/api/products/reset` | Resets product stock to 20 and version to 0. |
| GET | `/api/orders/stats` | View success/failure statistics. |

## Locking Strategies Explained

* **Pessimistic Locking**: Uses `select ... for update`. The database locks the row, forcing other transactions to wait. Guarantees success but reduces throughput.
* **Optimistic Locking**: Uses a `version` column. If the version changes between read and write, the transaction fails with `ObjectOptimisticLockingFailureException`. Higher throughput but requires client retries.

```
