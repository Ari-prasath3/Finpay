# FinPay

A microservices-based payment processing system built with Java 21, Spring Boot 3.5.4, and Spring Cloud 2025.0.0.

## Overview

FinPay is a financial technology platform that provides core payment processing capabilities through a distributed microservices architecture. The system handles user authentication, customer management, account management, payment processing, settlement, and notifications.

## Technology Stack

- **Java**: 21
- **Spring Boot**: 3.5.4
- **Spring Cloud**: 2025.0.0
- **Spring Security**: JWT-based authentication
- **Database**: PostgreSQL (database-per-service pattern)
- **Migration**: Liquibase
- **Service Discovery**: Netflix Eureka
- **Configuration**: Spring Cloud Config Server (Git backend)
- **API Gateway**: Spring Cloud Gateway
- **Inter-service Communication**: Spring WebClient (Reactive)
- **Build Tool**: Maven
- **Testing**: JUnit 5, Mockito
- **JWT Library**: jjwt 0.12.7

## Architecture

### Microservices

#### Business Services
1. **auth-service** (Port: Configured via Config Server)
   - User registration and login
   - JWT token generation (access + refresh tokens)
   - BCrypt password encryption
   - Database: finpay_auth

2. **customer-service** (Port: Configured via Config Server)
   - Customer profile management
   - CRUD operations for customers
   - Database: finpay_customer

3. **account-service** (Port: Configured via Config Server)
   - Bank account management
   - Account creation, retrieval, update, deletion
   - Debit and credit operations
   - Balance validation
   - Database: finpay_account

4. **payment-service** (Port: Configured via Config Server)
   - Payment initiation and orchestration
   - Transaction ID generation
   - Payment status tracking
   - Database: finpay_payment

5. **settlement-service** (Port: Configured via Config Server)
   - Settlement processing
   - Debit/credit operations via Account Service
   - Stateless (no database)

6. **notification-service** (Port: Configured via Config Server)
   - Notification delivery
   - Currently logs to console (mock implementation)
   - Stateless (no database)

#### Infrastructure Services
7. **eureka-server** (Port: 8761)
   - Service discovery
   - Service registration

8. **config-server** (Port: 8888)
   - Centralized configuration
   - Git backend: https://github.com/Ari-prasath3/finpay-config-repo

9. **api-gateway** (Port: Configured via Config Server)
   - API routing
   - JWT validation
   - Single entry point for all services

#### Shared Library
- **common-library**
  - Shared JWT service
  - Shared JWT authentication filter
  - Security constants

## Database Schema

### Auth Service (finpay_auth)
- **users**: id, customer_id, email, password, role, enabled, account_locked, failed_attempts, created_at, updated_at
- **refresh_tokens**: id, customer_id, token, expiry_date, revoked, created_at

### Customer Service (finpay_customer)
- **customer**: id, customer_id, first_name, last_name, email, created_at

### Account Service (finpay_account)
- **account**: id, account_number, customer_id, account_type, balance, currency, status, created_at, updated_at

### Payment Service (finpay_payment)
- **payments**: id, transaction_id, from_account, to_account, amount, currency, status, description, created_at

## API Endpoints

### Auth Service
- `POST /api/v1/auth/register` - Register a new user
- `POST /api/v1/auth/login` - Login and get JWT tokens
- `POST /api/v1/auth/refresh-token` - Refresh access token

### Customer Service
- `POST /api/v1/customers` - Create customer (ADMIN role)
- `GET /api/v1/customers/{id}` - Get customer by ID
- `GET /api/v1/customers` - Get all customers
- `GET /api/v1/customers/customer-id/{customerId}` - Get customer by customer ID
- `PUT /api/v1/customers/{id}` - Update customer
- `DELETE /api/v1/customers/{id}` - Delete customer

### Account Service
- `POST /api/v1/accounts` - Create account (ADMIN role)
- `GET /api/v1/accounts/{id}` - Get account by ID
- `GET /api/v1/accounts` - Get all accounts
- `GET /api/v1/accounts/customer/{customerId}` - Get accounts by customer
- `PUT /api/v1/accounts/{id}` - Update account
- `DELETE /api/v1/accounts/{id}` - Close account
- `POST /api/v1/accounts/debit` - Debit amount from account
- `POST /api/v1/accounts/credit` - Credit amount to account

### Payment Service
- `POST /api/v1/payments` - Create payment

### Settlement Service
- `POST /api/v1/settlements` - Process settlement

### Notification Service
- `POST /api/v1/notifications` - Send notification

## Security

### Authentication
- JWT-based stateless authentication
- Access tokens with configurable expiration
- Refresh tokens stored in database
- BCrypt password encryption

### Authorization
- Role-based access control using @PreAuthorize
- Roles: USER, ADMIN, OPERATIONS
- API Gateway validates JWT before routing

### Public Endpoints
- `/api/v1/auth/register`
- `/api/v1/auth/login`
- `/api/v1/auth/refresh-token`

All other endpoints require valid JWT authentication.

## Payment Flow

1. Client initiates payment via API Gateway
2. Gateway validates JWT token
3. Payment service creates payment record (PENDING status)
4. Payment service calls settlement service
5. Settlement service debits from source account via Account Service
6. Settlement service credits to destination account via Account Service
7. Payment service updates status to SUCCESS
8. Payment service calls notification service
9. Notification service logs notification (mock)

## Project Structure

```
finpay/
├── common-library/              # Shared security components
├── infrastructure/
│   ├── eureka-server/          # Service discovery
│   ├── config-server/          # Configuration management
│   └── api-gateway/           # API Gateway with JWT validation
└── services/
    ├── auth-service/          # Authentication & JWT
    ├── customer-service/     # Customer management
    ├── account-service/       # Account management
    ├── payment-service/       # Payment processing
    ├── settlement-service/    # Settlement (stateless)
    └── notification-service/  # Notifications (stateless)
```

## Prerequisites

- Java 21
- Maven 3.x
- PostgreSQL (for auth, customer, account, payment services)
- Git repository for Config Server

## Setup Instructions

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd finpay
   ```

2. **Set up Config Server**
   - Ensure Git repository at https://github.com/Ari-prasath3/finpay-config-repo contains configuration files
   - Configuration should include database URLs, ports, JWT secrets

3. **Create PostgreSQL databases**
   ```sql
   CREATE DATABASE finpay_auth;
   CREATE DATABASE finpay_customer;
   CREATE DATABASE finpay_account;
   CREATE DATABASE finpay_payment;
   ```

4. **Start infrastructure services** (in order)
   ```bash
   # Start Eureka Server
   cd infrastructure/eureka-server
   mvn spring-boot:run

   # Start Config Server
   cd ../config-server
   mvn spring-boot:run

   # Start API Gateway
   cd ../api-gateway
   mvn spring-boot:run
   ```

5. **Start business services**
   ```bash
   # Start Auth Service
   cd services/auth-service
   mvn spring-boot:run

   # Start Customer Service
   cd ../customer-service
   mvn spring-boot:run

   # Start Account Service
   cd ../account-service
   mvn spring-boot:run

   # Start Payment Service
   cd ../payment-service
   mvn spring-boot:run

   # Start Settlement Service
   cd ../settlement-service
   mvn spring-boot:run

   # Start Notification Service
   cd ../notification-service
   mvn spring-boot:run
   ```

## Testing

Run unit tests:
```bash
mvn test
```

Test files:
- `account-service/src/test/java/com/finpay/account/service/impl/AccountServiceImplTest.java`
- `customer-service/src/test/java/com/finpay/customer/service/impl/CustomerServiceImplTest.java`

## Current Status

### Implemented
- 6 business microservices with basic CRUD operations
- JWT authentication with access and refresh tokens
- BCrypt password encryption
- Spring Security configuration
- Database-per-service pattern (4 services)
- Liquibase database migrations
- Inter-service communication via WebClient
- Eureka Server for service discovery
- Config Server with Git backend
- API Gateway with JWT validation filter
- Role-based authorization
- Unit tests for account and customer services
- Common library with shared JWT components

### Partially Implemented
- Settlement service (no database, no persistence)
- Notification service (only logs to console, no actual email/SMS/Push)
- API Gateway routing (configuration from Config Server)
- Load balancing (dependency present but not configured)

### Not Implemented
- Docker containerization
- Kubernetes deployment
- CI/CD pipelines
- Integration tests
- Global exception handling
- Actual email notification delivery
- SMS notification delivery
- Push notification delivery
- Message brokers (Kafka, RabbitMQ)
- Cross-border payment logic
- Multi-currency conversion
- Transaction audit trail beyond basic timestamps

## Future Enhancements

- Docker and Kubernetes deployment
- CI/CD pipeline setup
- Integration tests
- Actual notification delivery (email, SMS, push)
- Message broker integration (Kafka/RabbitMQ)
- Enhanced error handling and global exception handler
- Transaction history API
- Account freeze/unfreeze operations
- Cross-border payment support
- Multi-currency conversion
- Comprehensive audit trail

## License

[Add your license here] 
