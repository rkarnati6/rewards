# Retailer Rewards Program

A Spring Boot REST API that calculates reward points for retail customers based on their purchase transactions.

## Reward Points Logic

Customers earn points on each transaction based on the purchase amount:

- **$50 - $100**: 1 point per dollar over $50
- **Over $100**: 2 points per dollar over $100 (plus the 50 points from the first tier)

**Example:** A $120 purchase earns `(2 x $20) + (1 x $50) = 90 points`

## Tech Stack

- Java 21
- Spring Boot 3.5
- Spring Data JPA
- H2 in-memory database
- JUnit 5 + Mockito
- SpringDoc OpenAPI (Swagger)

## Getting Started

```bash
# Build and run tests
mvn clean test

# Start the application
mvn spring-boot:run
```

The app starts on `http://localhost:8080` with sample data pre-loaded.

## API Endpoints

| Method | URL | Description |
|--------|-----|-------------|
| GET | `/api/rewards` | Get reward points for all customers |
| GET | `/api/rewards/{customerId}` | Get reward points for a specific customer |

### Sample Response

```json
{
  "customerId": 1,
  "customerName": "Alice Johnson",
  "monthlyRewards": [
    { "month": "2026-01", "points": 115 },
    { "month": "2026-02", "points": 250 },
    { "month": "2026-03", "points": 70 }
  ],
  "totalPoints": 435
}
```

## API Documentation

Swagger UI available at: `http://localhost:8080/swagger-ui.html`

## Project Structure

```
src/main/java/com/retailer/app/rewards/
├── RewardsApplication.java          # Application entry point
├── config/
│   └── DataLoader.java              # Seeds sample transaction data on startup
├── controller/
│   └── RewardsController.java       # REST endpoints
├── dto/
│   ├── CustomerRewardsResponse.java # Response DTO with monthly breakdown
│   └── MonthlyRewards.java          # Monthly points breakdown
├── entity/
│   ├── Customer.java                # Customer JPA entity
│   └── Transaction.java            # Transaction JPA entity
├── exception/
│   ├── CustomerNotFoundException.java
│   └── GlobalExceptionHandler.java  # Centralized error handling
├── repository/
│   ├── CustomerRepository.java
│   └── TransactionRepository.java
└── service/
    ├── PointsCalculator.java        # Points calculation logic (single responsibility)
    └── RewardsService.java          # Business logic orchestration
```

## Design Decisions

- **BigDecimal for monetary amounts** — avoids floating-point precision issues
- **Separate PointsCalculator** — isolates the points algorithm for easy testing and modification
- **GlobalExceptionHandler** — centralized error responses using RFC 7807 ProblemDetail
- **Repository query optimization** — dedicated query methods avoid loading unnecessary data
- **Records for DTOs** — immutable response objects with minimal boilerplate

## Running Tests

```bash
# All tests
mvn test

# Specific test class
mvn test -Dtest=RewardsServiceTest
mvn test -Dtest=RewardsControllerTest
mvn test -Dtest=PointsCalculatorTest
```
