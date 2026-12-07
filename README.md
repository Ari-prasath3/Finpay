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
# FinPay – Cloud-Native Payment Platform

A microservices-based payment processing platform built with **Java 21, Spring Boot, and Spring Cloud**, designed to demonstrate enterprise-style financial transaction processing, security, service-to-service communication, and distributed system architecture.

---

## 📌 Overview

**FinPay** is a financial technology platform that provides core payment processing capabilities through a distributed microservices architecture.

The system separates major business responsibilities into independent services for:

* User authentication and authorization
* Customer management
* Bank account management
* Payment processing
* Payment settlement
* Notification delivery

The project follows a **database-per-service** architecture for services that require persistence and uses **JWT-based security** for authentication and role-based authorization.

The main objective of this project is to understand how a real-world financial application can be designed using **Spring Boot microservices and cloud-native patterns**.

---

## 🏗️ Architecture

```text
                         ┌─────────────────┐
                         │     Client      │
                         └────────┬────────┘
                                  │
                                  ▼
                    ┌─────────────────────────┐
                    │      API Gateway        │
                    │  Routing + JWT Security │
                    └────────────┬────────────┘
                                 │
             ┌───────────────────┼───────────────────┐
             │                   │                   │
             ▼                   ▼                   ▼
      ┌─────────────┐     ┌─────────────┐     ┌─────────────┐
      │ Auth Service│     │  Customer   │     │   Account   │
      │             │     │   Service   │     │   Service   │
      └──────┬──────┘     └─────────────┘     └──────┬──────┘
             │                                        │
             │                                        │
             │              ┌─────────────┐           │
             └─────────────►│   Payment   │◄──────────┘
                            │   Service   │
                            └──────┬──────┘
                                   │
                                   ▼
                            ┌─────────────┐
                            │ Settlement  │
                            │   Service   │
                            └──────┬──────┘
                                   │
                                   ▼
                            ┌─────────────┐
                            │ Notification│
                            │   Service   │
                            └─────────────┘

       ┌──────────────────────────────────────────────┐
       │              Infrastructure                  │
       │ Eureka │ Config Server │ API Gateway         │
       └──────────────────────────────────────────────┘
```

---

# 🧩 Microservices

## 1. Auth Service

Responsible for authentication and token management.

### Responsibilities

* User registration
* User login
* Password encryption using BCrypt
* JWT access-token generation
* JWT refresh-token generation
* Refresh-token persistence and revocation
* Authentication-related operations

### Database

```text
finpay_auth
```

### Main tables

```text
users
refresh_tokens
```

---

## 2. Customer Service

Responsible for customer profile management.

### Responsibilities

* Create customer
* Retrieve customer
* Retrieve all customers
* Update customer
* Delete customer
* Customer identification and profile management

### Database

```text
finpay_customer
```

### Main table

```text
customer
```

---

## 3. Account Service

Responsible for managing customer bank accounts and balances.

### Responsibilities

* Create account
* Retrieve account
* Retrieve customer accounts
* Update account
* Close account
* Debit account
* Credit account
* Balance validation
* Account status management

### Database

```text
finpay_account
```

### Main table

```text
account
```

---

## 4. Payment Service

Acts as the main payment orchestration service.

### Responsibilities

* Initiate payment
* Generate transaction IDs
* Store payment records
* Maintain payment status
* Communicate with Settlement Service
* Trigger notifications after successful settlement

### Payment lifecycle

```text
PENDING
   │
   ├── Settlement Successful ──► SUCCESS
   │
   └── Settlement Failed ──────► FAILED
```

### Database

```text
finpay_payment
```

### Main table

```text
payments
```

---

## 5. Settlement Service

Responsible for executing the financial movement between accounts.

### Responsibilities

* Process settlement requests
* Debit source account
* Credit destination account
* Validate settlement result
* Return settlement status

The service is currently **stateless** and does not maintain its own database.

---

## 6. Notification Service

Responsible for sending payment-related notifications.

### Responsibilities

* Receive notification requests
* Process notification messages
* Provide notification status

Currently, notification delivery is implemented as a **mock/console-based implementation**.

Future implementations can integrate:

* Email
* SMS
* Push notifications

The service is currently stateless.

---

# ⚙️ Infrastructure Services

## Eureka Server

Provides service discovery for the microservices.

```text
Port: 8761
```

Instead of services depending on fixed host/port combinations:

```text
http://localhost:8084
```

services can communicate using service names:

```text
http://settlement-service
```

Eureka maintains information about available service instances.

---

## Config Server

Provides centralized configuration management.

```text
Port: 8888
```

Configuration is maintained using a Git-based repository.

This allows service configuration such as:

* Database configuration
* Service ports
* JWT configuration
* Eureka configuration
* Application-specific properties

to be managed centrally.

---

## API Gateway

Acts as the single entry point into the system.

### Responsibilities

* Request routing
* JWT validation
* Authentication enforcement
* Service discovery integration
* Hiding internal service endpoints from clients

Example:

```text
Client
   │
   ▼
API Gateway
   │
   ├──► Customer Service
   ├──► Account Service
   ├──► Payment Service
   ├──► Settlement Service
   ├──► Notification Service
   └──► Auth Service
```

---

# 🔐 Security Architecture

FinPay uses **Spring Security with JWT-based authentication**.

## Authentication Flow

```text
Client
   │
   │ Login
   ▼
Auth Service
   │
   │ Validate credentials
   ▼
User Authentication
   │
   │ Generate JWT
   ▼
Access Token + Refresh Token
```

The client sends the access token with subsequent requests:

```text
Authorization: Bearer <access-token>
```

The API Gateway validates the JWT before forwarding the request.

Protected services also validate the JWT when required.

---

## Authorization

FinPay uses **Role-Based Access Control (RBAC)**.

Supported roles:

```text
USER
ADMIN
OPERATIONS
```

Authorization can be applied using Spring Security annotations such as:

```java
@PreAuthorize("hasAnyRole('ADMIN', 'USER')")
```

The JWT contains the user's role, which is converted into a Spring Security authority.

For example:

```text
JWT role = USER

        ↓

Spring Security

        ↓

ROLE_USER
```

---

# 🔑 JWT Design

The project uses two token types.

### Access Token

Used to authenticate API requests.

```text
Client → API Gateway → Protected Service
```

### Refresh Token

Used to obtain a new access token after the access token expires.

Refresh tokens are persisted in the Auth Service database so they can be tracked and revoked.

---

# 💾 Database Architecture

FinPay follows the **database-per-service pattern**.

```text
Auth Service
     │
     ▼
finpay_auth

Customer Service
     │
     ▼
finpay_customer

Account Service
     │
     ▼
finpay_account

Payment Service
     │
     ▼
finpay_payment
```

This keeps service data isolated and prevents services from directly depending on another service's database.

---

# 🗄️ Database Migration

**Liquibase** is used for database schema versioning and migration management.

Instead of manually modifying production databases, database changes are maintained as version-controlled changesets.

Example:

```text
Database Change
      │
      ▼
Liquibase Changeset
      │
      ▼
Migration Execution
      │
      ▼
Updated Database Schema
```

---

# 🔄 Inter-Service Communication

FinPay currently uses **Spring WebClient** for synchronous service-to-service communication.

Example:

```text
Payment Service
      │
      │ HTTP request
      ▼
Settlement Service
      │
      │ HTTP request
      ▼
Account Service
```

The Authorization header is propagated when making protected service-to-service requests.

---

# 💳 Payment Processing Flow

A typical payment request follows this flow:

```text
1. Client
      │
      ▼
2. API Gateway
      │
      │ JWT validation
      ▼
3. Payment Service
      │
      │ Create payment
      │ Status = PENDING
      ▼
4. Settlement Service
      │
      ├──► Debit Source Account
      │
      └──► Credit Destination Account
      │
      ▼
5. Settlement SUCCESS
      │
      ▼
6. Payment Service
      │
      │ Status = SUCCESS
      ▼
7. Notification Service
      │
      ▼
8. Notification processed
```

If settlement fails:

```text
Payment
   │
   ▼
Settlement
   │
   ▼
FAILURE
   │
   ▼
Payment Status = FAILED
```

---

# 🌐 API Endpoints

## Authentication

| Method | Endpoint                     | Description               |
| ------ | ---------------------------- | ------------------------- |
| POST   | `/api/v1/auth/register`      | Register user             |
| POST   | `/api/v1/auth/login`         | Login and obtain tokens   |
| POST   | `/api/v1/auth/refresh-token` | Generate new access token |

## Customer

| Method | Endpoint                                     | Description                 |
| ------ | -------------------------------------------- | --------------------------- |
| POST   | `/api/v1/customers`                          | Create customer             |
| GET    | `/api/v1/customers/{id}`                     | Get customer                |
| GET    | `/api/v1/customers`                          | Get all customers           |
| GET    | `/api/v1/customers/customer-id/{customerId}` | Get customer by business ID |
| PUT    | `/api/v1/customers/{id}`                     | Update customer             |
| DELETE | `/api/v1/customers/{id}`                     | Delete customer             |

## Account

| Method | Endpoint                                 | Description           |
| ------ | ---------------------------------------- | --------------------- |
| POST   | `/api/v1/accounts`                       | Create account        |
| GET    | `/api/v1/accounts/{id}`                  | Get account           |
| GET    | `/api/v1/accounts`                       | Get all accounts      |
| GET    | `/api/v1/accounts/customer/{customerId}` | Get customer accounts |
| PUT    | `/api/v1/accounts/{id}`                  | Update account        |
| DELETE | `/api/v1/accounts/{id}`                  | Close account         |
| POST   | `/api/v1/accounts/debit`                 | Debit account         |
| POST   | `/api/v1/accounts/credit`                | Credit account        |

## Payment

| Method | Endpoint           | Description      |
| ------ | ------------------ | ---------------- |
| POST   | `/api/v1/payments` | Initiate payment |

## Settlement

| Method | Endpoint              | Description        |
| ------ | --------------------- | ------------------ |
| POST   | `/api/v1/settlements` | Process settlement |

## Notification

| Method | Endpoint                | Description       |
| ------ | ----------------------- | ----------------- |
| POST   | `/api/v1/notifications` | Send notification |

---

# 🧪 Testing

The project uses:

* JUnit 5
* Mockito
* Spring Boot testing support

Current unit-test coverage includes:

```text
AccountServiceImplTest
CustomerServiceImplTest
```

Example testing approach:

```text
Service
  │
  ├── Mock Repository
  ├── Mock Dependencies
  │
  ▼
Unit Test
  │
  ▼
Verify Business Logic
```

---

# 📁 Project Structure

```text
finpay/
│
├── pom.xml
│
├── common-library/
│   └── Shared JWT & Security Components
│
├── infrastructure/
│   │
│   ├── eureka-server/
│   │
│   ├── config-server/
│   │
│   └── api-gateway/
│
└── services/
    │
    ├── auth-service/
    │
    ├── customer-service/
    │
    ├── account-service/
    │
    ├── payment-service/
    │
    ├── settlement-service/
    │
    └── notification-service/
```

---

# 🛠️ Technology Stack

| Technology           | Purpose                          |
| -------------------- | -------------------------------- |
| Java 21              | Application development          |
| Spring Boot          | Microservice development         |
| Spring Cloud         | Cloud-native infrastructure      |
| Spring Security      | Authentication & authorization   |
| JWT                  | Stateless authentication         |
| PostgreSQL           | Persistent storage               |
| Liquibase            | Database migration               |
| Netflix Eureka       | Service discovery                |
| Spring Cloud Config  | Centralized configuration        |
| Spring Cloud Gateway | API gateway                      |
| WebClient            | Service-to-service communication |
| Maven                | Build & dependency management    |
| JUnit 5              | Unit testing                     |
| Mockito              | Mocking & unit testing           |
| JJWT                 | JWT processing                   |

---

# 🚀 Running the Project

## Prerequisites

Install:

* Java 21
* Maven 3.x
* PostgreSQL
* Git

---

## 1. Clone the Repository

```bash
git clone <repository-url>
cd finpay
```

---

## 2. Create PostgreSQL Databases

```sql
CREATE DATABASE finpay_auth;
CREATE DATABASE finpay_customer;
CREATE DATABASE finpay_account;
CREATE DATABASE finpay_payment;
```

---

## 3. Start Infrastructure

Start services in the following order:

```text
Eureka Server
      ↓
Config Server
      ↓
API Gateway
```

Example:

```bash
cd infrastructure/eureka-server
mvn spring-boot:run
```

```bash
cd infrastructure/config-server
mvn spring-boot:run
```

```bash
cd infrastructure/api-gateway
mvn spring-boot:run
```

---

## 4. Start Business Services

```text
Auth Service
Customer Service
Account Service
Payment Service
Settlement Service
Notification Service
```

Each service can be started using:

```bash
mvn spring-boot:run
```

---

# 📊 Current Implementation Status

## ✅ Implemented

* Microservices architecture
* Multi-module Maven project
* Java 21
* Spring Boot
* Spring Cloud
* Eureka service discovery
* Spring Cloud Config Server
* Git-based configuration
* API Gateway
* JWT authentication
* Access and refresh tokens
* BCrypt password encryption
* Role-based authorization
* PostgreSQL
* Database-per-service architecture
* Liquibase migrations
* Customer management
* Account management
* Payment processing
* Settlement processing
* Service-to-service communication using WebClient
* Shared JWT security library
* Unit tests using JUnit and Mockito

---

## 🟡 Partially Implemented

* Settlement service – currently stateless
* Notification service – console/mock implementation
* API Gateway routing – configured through Config Server
* Load balancing – dependency available and being integrated
* Service-to-service security – being strengthened across internal services

---

## 🚧 Planned Enhancements

### Event-Driven Architecture

Introduce:

* Apache Kafka
* Event-driven payment processing
* Asynchronous notifications
* Audit events

Example:

```text
Payment Service
      │
      │ PaymentCompleted
      ▼
    Kafka
      │
      ├──────────────► Notification Service
      │
      └──────────────► Audit Service
```

### Resilience

Introduce:

* Resilience4j
* Circuit breakers
* Retry
* Timeout handling
* Fallback mechanisms

### Caching

Introduce:

* Redis
* Frequently accessed data caching
* Token/session-related use cases where appropriate

### Observability

Introduce:

* Centralized logging
* Distributed tracing
* Metrics
* Health monitoring

### Deployment

Introduce:

* Docker
* Docker Compose
* Kubernetes
* CI/CD pipelines

### Financial Features

Future financial capabilities include:

* Transaction history
* Account freeze/unfreeze
* Cross-border payments
* Multi-currency support
* FX conversion
* Comprehensive transaction audit trail

---

# 🎯 Project Objective

FinPay was built to gain practical experience in designing and implementing an **enterprise-style financial application using Java and Spring Boot microservices**.

The project focuses on understanding real-world distributed-system concerns such as:

* Service discovery
* Centralized configuration
* API gateway architecture
* Authentication and authorization
* Database isolation
* Service-to-service communication
* Transaction processing
* Failure handling
* Scalability
* Observability
* Event-driven architecture

Rather than building a simple CRUD application, FinPay is designed to simulate the architectural challenges involved in building a distributed payment platform.

---

# 📚 Key Engineering Concepts Demonstrated

```text
Microservices
     │
     ├── Service Discovery
     ├── Centralized Configuration
     ├── API Gateway
     ├── JWT Security
     ├── RBAC
     ├── Database-per-Service
     ├── Service-to-Service Communication
     ├── Transaction Processing
     ├── Database Migration
     ├── Unit Testing
     └── Distributed-System Design
```

---

# 📌 Project Status

**FinPay is an ongoing engineering project.**

The core payment flow, authentication, account management, settlement, and notification architecture are implemented, while additional production-oriented capabilities such as event-driven processing, resilience, observability, containerization, and advanced financial functionality are planned for subsequent iterations.

---

## License

This project is currently intended for educational and portfolio purposes.
