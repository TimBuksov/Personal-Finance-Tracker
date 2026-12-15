# Personal Finance Tracker

A local personal finance dashboard backed by a Java REST API. It records income and expenses, calculates financial totals and persists transactions, demonstrating CRUD operations, input validation and date-based reporting.

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring%20Boot](https://img.shields.io/badge/Spring%20Boot-3.5.6-6db33f)
![JavaScript](https://img.shields.io/badge/JavaScript-ES6-f7df1e)
![Database](https://img.shields.io/badge/Database-H2-336699)
![Build](https://img.shields.io/badge/Build-Maven-C71A36)


## Screenshots

### Financial Dashboard

Track income, expenses, and overall balance in a single dashboard.
View transactions organized by date, category, type, and amount.

![Financial Dashboard](docs/screenshots/dashboard.png)

### Add Transaction

Record income or expenses by entering a description, category,
amount, date, and transaction type.

![Add Transaction](docs/screenshots/add-transaction.png)



Screenshot gallery is being prepared. See the [capture checklist](docs/screenshots/README.md).

## Key features

- Add and delete income or expense transactions through the dashboard; list and update transactions through the REST API.
- Record a description, category, positive amount, date and transaction type.
- Display income, expenses and net balance in Canadian-dollar formatting.
- Retrieve expense totals by category and optionally filter summaries by calendar month through the API.
- Store monetary values with `BigDecimal`, validate inputs and sort transaction history by date and ID descending.
- Serve a responsive HTML, CSS and vanilla JavaScript interface directly from Spring Boot.

## Architecture

```mermaid
flowchart LR
    UI[HTML CSS JavaScript] -->|Fetch API| API[FinanceController]
    API --> R[TransactionRepository]
    R --> DB[(H2 database)]
```

`FinanceController` handles transaction operations and summary calculations. Spring Data JPA persists the `Transaction` entity. Static frontend files are served from `src/main/resources/static/`.

## Getting started

**Requirements:** JDK 21 and Maven 3.9+.

From the repository root:

```bash
mvn spring-boot:run
```

Open [http://localhost:8080](http://localhost:8080). Add a few fictional income and expense entries to populate the dashboard. No separate frontend server or login is required.

## Configuration

The application uses a file-backed H2 database under `data/`. Local data is ignored by Git. Optional environment variables: `PORT`, `DB_URL`, `DB_USER`, and `DB_PASSWORD`. The H2 web console is disabled.

## REST API

Base URL: `http://localhost:8080/api`

| Method | Endpoint | Description |
| --- | --- | --- |
| GET | `/transactions` | List transactions, newest first |
| POST | `/transactions` | Create a transaction (201) |
| PUT | `/transactions/{id}` | Replace transaction details |
| DELETE | `/transactions/{id}` | Delete a transaction (204) |
| GET | `/summary` | Income, expenses, balance and expense totals by category; optional `?month=2026-12` |

Example request (`POST /api/transactions`):

```json
{
  "description": "Groceries",
  "category": "Food",
  "amount": 42.50,
  "date": "2026-12-15",
  "kind": "EXPENSE"
}
```

`kind` accepts `INCOME` or `EXPENSE`. Amounts must be at least 0.01. Dates use `YYYY-MM-DD`; summary months use `YYYY-MM`. Invalid input returns 400; updating or deleting a missing transaction returns 404.

For example, open [the monthly summary endpoint](http://localhost:8080/api/summary?month=2026-12) while the application is running. Monthly filtering and full editing are API features, not dashboard controls.

## Development and testing

From the repository root:

```bash
mvn spotless:apply
mvn clean test
mvn spotless:check
```

GitHub Actions runs Java formatting checks and backend tests on pushes and pull requests. It also checks frontend formatting with Prettier 3.6.2.

### Test coverage

`FinanceApiTest` checks month-boundary filtering, invalid month input and deletion of missing transactions.

To format the static frontend (requires Node.js and npm):

```bash
npx --yes prettier@3.6.2 --write 'src/main/resources/static/**/*.{js,jsx,html,css}'
```

## Scope and future improvements

This is a single-user local demo without authentication. It is not financial advice and should not be used for sensitive financial data or public deployment.

Potential improvements include user accounts, transaction editing and monthly filters in the UI, charts, CSV export, PostgreSQL and broader integration coverage.
