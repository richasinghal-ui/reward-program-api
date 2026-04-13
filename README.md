# Retailer Rewards Program API

A Spring Boot REST API that calculates customer reward points based on purchase transactions.
 
---

## Tech Stack

| Layer       | Technology                        |
|-------------|-----------------------------------|
| Language    | Java 17                           |
| Framework   | Spring Boot 3.5.x                 |
| Persistence | Spring Data JPA                   |
| Database    | SQLite (file-based, `rewards.db`) |
 
---

## Project Structure

```
src/
├── main/
│   ├── java/com/rewards/
│   │   ├── RewardApplication.java              # Spring Boot entry point
│   │   ├── controller/
│   │   │   └── RewardController.java           # REST endpoints
│   │   ├── service/
│   │   │   └── impl/
│   │   │       └── RewardService.java   # Business logic & point calculation
│   │   ├── entity/
│   │   │   └── TransactionEntity.java          # JPA entity mapped to DB
│   │   ├── dto/
│   │   │   ├── RewardResponse.java             # Response DTO
│   │   │   └── ErrorResponse.java              # Error response DTO
│   │   ├── repository/
│   │   │   └── TransactionRepository.java      # Spring Data JPA repository
│   │   └── exception/
│   │       ├── CustomerNotFoundException.java
│   │       └── GlobalExceptionHandler.java     # @RestControllerAdvice
│   └── resources/
│       └── application.yaml                    # Main datasource config (SQLite file)
└── test/
    ├── java/com/rewards/
    │   ├── RewardApplicationTest.java               # Context load smoke test
    │   ├── RewardIntegrationTest                    # Integration test
    │   ├── controller/
    │   │   ├── RewardControllerTest.java            #Controller test
    │   └── service/
    │       └── RewardServiceTest.java               # Unit tests (Mockito)
    └── resources/
        └── application-test.yaml                    # H2 in-memory DB for tests
```
 
---

## Reward Points Calculation

| Purchase Amount | Points Earned                                      |
|-----------------|----------------------------------------------------|
| ≤ $50           | 0 points                                           |
| $50.01 – $100   | 1 point per dollar above $50                       |
| > $100          | 1 pt/dollar ($50–$100) + 2 pts/dollar (above $100) |

**Examples:**

| Amount | Calculation                               | Points |
|--------|-------------------------------------------|--------|
| $50    | —                                         | 0      |
| $75    | (75 − 50) × 1                             | 25     |
| $100   | (100 − 50) × 1                            | 50     |
| $120   | (100 − 50) × 1 + (120 − 100) × 2         | 90     |
| $200   | (100 − 50) × 1 + (200 − 100) × 2         | 250    |
 
---

## REST API Endpoints

### GET `/api/rewards`

Returns reward summaries for **all customers**, including monthly breakdown for the last 3 months.

**Response:**

```json
[
  {
    "customerId": 1,
    "customerName": "Richa",
    "last3MonthPoints": {
      "2026-02": 25,
      "2026-03": 250,
      "2026-04": 90
    },
    "last3MonthTotalRewardPoints": 365
  },
  {
    "customerId": 2,
    "customerName": "Gopal",
    "last3MonthPoints": {
      "2026-02": 195,
      "2026-03": 150,
      "2026-04": 350
    },
    "last3MonthTotalRewardPoints": 695
  },
  {
    "customerId": 3,
    "customerName": "Kabir",
    "last3MonthPoints": {
      "2026-02": 850,
      "2026-03": 1850,
      "2026-04": 860
    },
    "last3MonthTotalRewardPoints": 3560
  }
]
```
 
---

### GET `/api/rewards/{customerId}`

Returns reward summary for a **specific customer**.

**Path variable:** `customerId` (positive integer)

**Response:** Same structure as above, for a single customer.

**Error (404):** Returned when the customer ID is not found.

---

## Error Response Structure

```json
{
  "status": 404,
  "error": "Customer Not Found",
  "message": "Customer with ID 5 not found.",
  "timestamp": "2026-04-13T20:41:57.6179614"
}
```
 
---

## Curl Examples

```bash
# All customers
curl -X GET http://localhost:8080/api/rewards
 
# Specific customer
curl -X GET http://localhost:8080/api/rewards/1
```

A Postman collection is also included: `Reward-Program.postman_collection.json`.
 
---

### Test Configuration

The test profile uses SQLite in-memory mode to keep tests fast and side-effect-free:
