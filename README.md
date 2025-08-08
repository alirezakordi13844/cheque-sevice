# Spring Boot Cheque Processing Service

A Spring Boot application for processing cheques with SAYAD integration, JWT security, and comprehensive business rules.

## Features

- **Cheque Issuance**: Issue cheques with fund validation
- **Cheque Presentation**: Present cheques for payment with bounce handling
- **SAYAD Integration**: Mandatory registration and presentation calls
- **Security**: JWT-based authentication with TELLER role
- **Business Rules**: 6-month presentation window, 3-bounce account blocking
- **Testing**: Unit and integration tests with H2 database

## Technology Stack

- **Spring Boot 3.5.4** with Java 17
- **H2 In-Memory Database**
- **Spring Security** with JWT
- **Spring Data JPA**
- **Maven** for build management
- **JUnit 5** for testing

## Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.6+

### Build and Run

```bash
# Clone the repository
git clone <repository-url>
cd cheque-processing-service

# Build the project
./mvnw clean install

# Run the application
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

### Database Console
Access H2 console at: `http://localhost:8080/h2`
- JDBC URL: `jdbc:h2:mem:chequedb`
- Username: `sa`
- Password: (empty)

## API Documentation

### Authentication

Get JWT token for testing:
```bash
curl -X GET http://localhost:8080/token
```

### Issue Cheque

```bash
curl -X POST http://localhost:8080/api/cheques \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "drawerId": 1,
    "number": "YT-2025-0001",
    "amount": 150000.00
  }'
```

**Response (201 Created):**
```json
{
  "id": 1,
  "number": "YT-2025-0001",
  "amount": 150000.00,
  "issueDate": "2024-01-15",
  "status": "ISSUED"
}
```

### Present Cheque

```bash
curl -X POST http://localhost:8080/api/cheques/1/present \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Success Response (200 OK):**
```json
{
  "message": "Cheque paid",
  "status": "PAID"
}
```

**Bounce Response (409 Conflict):**
```json
{
  "error": "CONFLICT",
  "message": "Cheque bounced – insufficient funds"
}
```

## Business Rules

1. **Fund Validation**: Cheques can only be issued if drawer has sufficient balance
2. **Presentation Window**: Cheques must be presented within 6 months of issue date
3. **Bounce Handling**: Insufficient funds result in bounce with record creation
4. **Account Blocking**: Accounts are blocked after 3 bounces in 12 months
5. **SAYAD Integration**: All cheques are registered and presented through SAYAD

## Testing

### Run All Tests
```bash
./mvnw test
```

### Run Integration Tests
```bash
./mvnw test -Dtest=ChequeIntegrationTest
```

### Run Unit Tests
```bash
./mvnw test -Dtest=ChequeValidatorTest,SayadClientTest
```

## Security

- **JWT Authentication**: Required for all API endpoints
- **Role**: TELLER role required for cheque operations
- **In-Memory User**: `teller1` with password `password`

## Configuration

Key configuration in `application.yml`:
- H2 database settings
- JWT secret and expiration
- SAYAD integration URLs

## Project Structure

```
src/
├── main/java/com/example/cheque_processing_service/
│   ├── controller/          # REST controllers
│   ├── service/            # Business logic
│   ├── repository/         # Data access
│   ├── model/entity/       # Domain entities
│   ├── dto/               # Data transfer objects
│   ├── security/          # JWT and security config
│   ├── client/            # SAYAD integration
│   ├── validator/         # Business rule validation
│   └── exception/         # Exception handling
└── test/                  # Unit and integration tests
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Add tests for new functionality
5. Submit a pull request

## License

This project is licensed under the MIT License. 