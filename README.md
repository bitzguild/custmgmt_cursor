# Customer Management API

Spring Boot REST API for managing customers with on-the-fly membership tier calculation based on `annualSpend` and `lastPurchaseDate`.

## Prerequisites

- Java 21+
- Maven 3.9+

## Build and Run

```bash
mvn clean package
mvn spring-boot:run
```

The API starts on `http://localhost:8080`.

## Run Tests

```bash
mvn test
```

## H2 Database Console

When the application is running locally:

1. Open `http://localhost:8080/h2-console`
2. Use JDBC URL: `jdbc:h2:mem:customers`
3. Username: `sa`
4. Password: *(leave blank)*

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/customers` | Create a customer (no `id` in request body) |
| `GET` | `/customers/{id}` | Get a customer by UUID |
| `GET` | `/customers?name={name}` | Get a customer by name |
| `GET` | `/customers?email={email}` | Get a customer by email |
| `PUT` | `/customers/{id}` | Update a customer |
| `DELETE` | `/customers/{id}` | Delete a customer |

Tier values (`SILVER`, `GOLD`, `PLATINUM`) are calculated when a customer is retrieved and are not stored in the database.

### Membership Tier Rules

- **Silver**: annual spend below $1,000
- **Gold**: annual spend from $1,000 up to (but not including) $10,000, with a purchase within the last 12 months
- **Platinum**: annual spend of $10,000 or more, with a purchase within the last 6 months

## Sample Requests

### Create a customer

```bash
curl -X POST http://localhost:8080/customers \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Jane Doe",
    "email": "jane.doe@example.com",
    "annualSpend": 2500.50,
    "lastPurchaseDate": "2026-01-15"
  }'
```

### Get customer by ID

```bash
curl http://localhost:8080/customers/{customer-id}
```

### Get customer by name

```bash
curl "http://localhost:8080/customers?name=Jane%20Doe"
```

### Get customer by email

```bash
curl "http://localhost:8080/customers?email=jane.doe@example.com"
```

### Update a customer

```bash
curl -X PUT http://localhost:8080/customers/{customer-id} \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Jane Updated",
    "email": "jane.updated@example.com",
    "annualSpend": 3000,
    "lastPurchaseDate": "2026-02-01"
  }'
```

### Delete a customer

```bash
curl -X DELETE http://localhost:8080/customers/{customer-id}
```

## OpenAPI Specification

The API contract is documented in `src/main/resources/openapi.yaml`.

## Assumptions

- `GET /customers?name=` returns the first customer with a matching name when multiple records share the same name.
- `GET /customers` requires exactly one query parameter: either `name` or `email`.
- Null `annualSpend` is treated as zero for tier calculation.
- Customers who meet spend thresholds but not the required purchase recency are classified as **Silver**.
- Email addresses are unique in the database.
- ISO 8601 dates are represented as `YYYY-MM-DD` (`LocalDate`) in JSON payloads.
