# FinPay - Complete Project Documentation

## Table of Contents
1. [Project Overview](#project-overview)
2. [Technology Stack](#technology-stack)
3. [System Architecture](#system-architecture)
4. [Infrastructure Components](#infrastructure-components)
5. [Microservices](#microservices)
6. [API Endpoints](#api-endpoints)
7. [Database Design](#database-design)
8. [Security Implementation](#security-implementation)
9. [Data Flow](#data-flow)
10. [Service Communication](#service-communication)
11. [Configuration Management](#configuration-management)
12. [Port Mapping](#port-mapping)
13. [Common Library](#common-library)
14. [Project Structure](#project-structure)

---

## Project Overview

### Project Name
FinPay

### Project Type
Enterprise Cloud-Native FinTech Payment Platform

### Project Vision
FinPay is a cloud-native fintech platform that enables customers to securely manage accounts, perform domestic and cross-border payments, track transactions, and receive notifications using a scalable microservices architecture.

### Project Objectives
The platform allows users to:
- Register as a customer
- Open one or more bank accounts
- Transfer money securely
- View transaction history
- Receive payment notifications
- Support multiple currencies
- Detect suspicious transactions
- Maintain a complete audit trail

### Primary Users
- **Customer**: Register, Login, Open Account, Transfer Money, View Transactions
- **Operations Team**: Approve high-value payments, Freeze accounts, Review suspicious transactions
- **Administrator**: Manage customers, Configure limits, View reports, Monitor services

### Business Goals
- Secure payment platform
- High availability
- Scalable architecture
- Fast transaction processing
- Easy maintenance
- Regulatory compliance

---

## Technology Stack

### Core Technologies
- **Java Version**: 21
- **Spring Boot**: 3.5.4
- **Spring Cloud**: 2025.0.0
- **Build Tool**: Maven
- **Database**: PostgreSQL
- **Database Migration**: Liquibase

### Spring Cloud Components
- **Eureka Server**: Service Discovery
- **Config Server**: Centralized Configuration
- **API Gateway**: Spring Cloud Gateway

### Security
- **Authentication**: JWT (JSON Web Tokens)
- **Password Encryption**: BCrypt
- **Authorization**: Role-based Access Control (RBAC)

### Communication
- **Inter-service Communication**: WebClient (Reactive)
- **Service Discovery**: Netflix Eureka

### Additional Libraries
- **Lombok**: Reduce boilerplate code
- **Jakarta Validation**: Request validation

---

## System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                         Client                                │
└──────────────────────────┬──────────────────────────────────┘
                           │
                           ▼
┌─────────────────────────────────────────────────────────────┐
│                      API Gateway (8090)                       │
│              - JWT Validation                                 │
│              - Request Routing                                 │
│              - Load Balancing                                 │
└──────────────────────────┬──────────────────────────────────┘
                           │
        ┌──────────────────┼──────────────────┐
        │                  │                  │
        ▼                  ▼                  ▼
┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│ Auth Service │  │Customer Svc  │  │Account Svc   │
│   (8086)     │  │   (8081)     │  │   (8082)     │
└──────────────┘  └──────────────┘  └──────────────┘
        │                  │                  │
        └──────────────────┼──────────────────┘
                           │
        ┌──────────────────┼──────────────────┐
        ▼                  ▼                  ▼
┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│Payment Svc   │  │Settlement Svc│  │Notification  │
│   (8083)     │  │   (8084)     │  │   Svc (8085) │
└──────────────┘  └──────────────┘  └──────────────┘

Infrastructure Layer:
┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│Eureka Server │  │Config Server │  │Config Repo   │
│   (8761)     │  │   (8888)     │  │  (Git)       │
└──────────────┘  └──────────────┘  └──────────────┘
```

---

## Infrastructure Components

### 1. Eureka Server (Port: 8761)
**Location**: `infrastructure/eureka-server`

**Purpose**: Service Discovery and Registration

**Responsibilities**:
- Register all microservices
- Enable service-to-service communication via service names
- Health checking of registered services
- Load balancing support

**Configuration**: `finpay-config-repo/eureka-server.properties`

### 2. Config Server (Port: 8888)
**Location**: `infrastructure/config-server`

**Purpose**: Centralized Configuration Management

**Responsibilities**:
- Serve configuration files from Git repository
- Environment-specific configurations
- Dynamic configuration updates
- Version control for configurations

**Configuration Repository**: `finpay-config-repo/`

### 3. API Gateway (Port: 8090)
**Location**: `infrastructure/api-gateway`

**Purpose**: Single Entry Point for All Client Requests

**Responsibilities**:
- JWT token validation
- Request routing to appropriate services
- Load balancing using Eureka
- Cross-Origin Resource Sharing (CORS)
- Request/response transformation

**Routes**:
- `/api/v1/auth/**` → auth-service
- `/api/v1/customers/**` → customer-service
- `/api/v1/accounts/**` → account-service
- `/api/v1/payments/**` → payment-service
- `/api/v1/settlements/**` → settlement-service
- `/api/v1/notifications/**` → notification-service

---

## Microservices

### 1. Auth Service (Port: 8086)
**Location**: `services/auth-service`

**Database**: `finpay_auth`

**Responsibilities**:
- User registration
- User login
- JWT token generation (Access & Refresh tokens)
- Token refresh
- Password management
- User authentication

**Key Components**:
- `AuthController`: REST endpoints for auth operations
- `AuthServiceImpl`: Business logic for authentication
- `JwtService`: JWT token generation and validation
- `CustomUserDetailsService`: Spring Security user details
- `RefreshTokenService`: Refresh token management
- `UserRepository`: User data persistence
- `RefreshTokenRepository`: Refresh token persistence

**Entities**:
- `User`: id, customerId, email, password, role, enabled, accountLocked, failedAttempts, createdAt, updatedAt
- `RefreshToken`: id, token, customerId, expiryDate, createdAt

**Security**: Public endpoints for login/register

---

### 2. Customer Service (Port: 8081)
**Location**: `services/customer-service`

**Database**: `finpay_customer`

**Responsibilities**:
- Customer registration
- Customer profile management
- Customer information retrieval
- Customer updates and deletion

**Key Components**:
- `CustomerController`: REST endpoints for customer operations
- `CustomerService`: Business logic for customer management
- `CustomerRepository`: Customer data persistence

**Entities**:
- `Customer`: id, customerId, firstName, lastName, email, phone, address, createdAt, updatedAt

**Security**: JWT authentication required for all endpoints

---

### 3. Account Service (Port: 8082)
**Location**: `services/account-service`

**Database**: `finpay_account`

**Responsibilities**:
- Account creation
- Account closure
- Balance inquiries
- Account freezing
- Credit operations
- Debit operations
- Account updates

**Key Components**:
- `AccountController`: REST endpoints for account operations
- `AccountService`: Business logic for account management
- `AccountRepository`: Account data persistence
- `CustomerClient`: WebClient for customer service communication
- `AccountNumberGenerator`: Utility for generating account numbers

**Entities**:
- `Account`: id, accountNumber, customerId, accountType, balance, currency, status, createdAt, updatedAt

**Enums**:
- `AccountType`: SAVINGS, CURRENT, FIXED_DEPOSIT
- `AccountStatus`: ACTIVE, FROZEN, CLOSED, PENDING

**Security**: JWT authentication required

---

### 4. Payment Service (Port: 8083)
**Location**: `services/payment-service`

**Database**: `finpay_payment`

**Responsibilities**:
- Payment initiation
- Payment request validation
- Payment status tracking

**Key Components**:
- `PaymentController`: REST endpoints for payment operations
- `PaymentService`: Business logic for payment processing
- `PaymentRepository`: Payment data persistence

**Entities**:
- `Payment`: id, paymentReference, fromAccount, toAccount, amount, currency, status, createdAt, updatedAt

**Security**: JWT authentication required

---

### 5. Settlement Service (Port: 8084)
**Location**: `services/settlement-service`

**Database**: `finpay_settlement`

**Responsibilities**:
- Account debiting
- Account crediting
- Settlement processing
- Transaction finalization

**Key Components**:
- `SettlementController`: REST endpoints for settlement operations
- `SettlementService`: Business logic for settlement processing

**Security**: JWT authentication required

---

### 6. Notification Service (Port: 8085)
**Location**: `services/notification-service`

**Database**: None (stateless service)

**Responsibilities**:
- Email notifications
- SMS notifications
- Push notifications
- Notification delivery tracking

**Key Components**:
- `NotificationController`: REST endpoints for notification operations
- `NotificationService`: Business logic for notification delivery

**Security**: JWT authentication required

---

## API Endpoints

### Base URL
All endpoints follow the pattern: `/api/v1/{resource}`

### Auth Service Endpoints

#### POST `/api/v1/auth/register`
**Description**: Register a new user

**Request Body**:
```json
{
  "customerId": "string",
  "password": "string"
}
```

**Response** (201):
```json
{
  "customerId": "string",
  "email": "string",
  "message": "User registered successfully."
}
```

#### POST `/api/v1/auth/login`
**Description**: User login

**Request Body**:
```json
{
  "customerId": "string",
  "password": "string"
}
```

**Response** (200):
```json
{
  "customerId": "string",
  "accessToken": "string",
  "refreshToken": "string",
  "tokenType": "Bearer"
}
```

#### POST `/api/v1/auth/refresh-token`
**Description**: Refresh access token

**Request Body**:
```json
{
  "refreshToken": "string"
}
```

**Response** (200):
```json
{
  "accessToken": "string",
  "tokenType": "Bearer"
}
```

---

### Customer Service Endpoints

#### POST `/api/v1/customers`
**Description**: Create a new customer

**Request Body**:
```json
{
  "customerId": "string",
  "firstName": "string",
  "lastName": "string",
  "email": "string",
  "phone": "string",
  "address": "string"
}
```

**Response** (200):
```json
{
  "id": 0,
  "customerId": "string",
  "firstName": "string",
  "lastName": "string",
  "email": "string",
  "phone": "string",
  "address": "string",
  "createdAt": "timestamp",
  "updatedAt": "timestamp"
}
```

#### GET `/api/v1/customers/{id}`
**Description**: Get customer by ID

**Response** (200): Customer object

#### GET `/api/v1/customers`
**Description**: Get all customers

**Response** (200): Array of Customer objects

#### GET `/api/v1/customers/customer-id/{customerId}`
**Description**: Get customer by customerId

**Response** (200): Customer object

#### PUT `/api/v1/customers/{id}`
**Description**: Update customer

**Request Body**: CustomerRequest object

**Response** (200): Updated Customer object

#### DELETE `/api/v1/customers/{id}`
**Description**: Delete customer

**Response** (204): No Content

---

### Account Service Endpoints

#### POST `/api/v1/accounts`
**Description**: Create a new account

**Request Body**:
```json
{
  "customerId": "string",
  "accountType": "SAVINGS",
  "currency": "USD",
  "initialBalance": 1000.00
}
```

**Response** (201): Account object

#### GET `/api/v1/accounts/{id}`
**Description**: Get account by ID

**Response** (200): Account object

#### GET `/api/v1/accounts`
**Description**: Get all accounts

**Response** (200): Array of Account objects

#### GET `/api/v1/accounts/customer/{customerId}`
**Description**: Get all accounts for a customer

**Response** (200): Array of AccountSummary objects

#### PUT `/api/v1/accounts/{id}`
**Description**: Update account

**Request Body**: UpdateAccountRequest object

**Response** (200): Updated Account object

#### DELETE `/api/v1/accounts/{id}`
**Description**: Close account

**Response** (200): "Account closed successfully"

#### POST `/api/v1/accounts/debit`
**Description**: Debit amount from account

**Request Body**:
```json
{
  "accountNumber": "string",
  "amount": 100.00,
  "currency": "USD"
}
```

**Response** (200): No Content

#### POST `/api/v1/accounts/credit`
**Description**: Credit amount to account

**Request Body**:
```json
{
  "accountNumber": "string",
  "amount": 100.00,
  "currency": "USD"
}
```

**Response** (200): No Content

---

### Payment Service Endpoints

#### POST `/api/v1/payments`
**Description**: Create a new payment

**Request Body**:
```json
{
  "fromAccount": "string",
  "toAccount": "string",
  "amount": 100.00,
  "currency": "USD"
}
```

**Response** (200): Payment object

---

### Settlement Service Endpoints

#### POST `/api/v1/settlements`
**Description**: Process settlement

**Request Body**:
```json
{
  "paymentReference": "string",
  "fromAccount": "string",
  "toAccount": "string",
  "amount": 100.00,
  "currency": "USD"
}
```

**Response** (200): SettlementResponse object

---

### Notification Service Endpoints

#### POST `/api/v1/notifications`
**Description**: Send notification

**Request Body**:
```json
{
  "recipient": "string",
  "type": "EMAIL",
  "subject": "string",
  "message": "string"
}
```

**Response** (200): NotificationResponse object

---

## Database Design

### Database-per-Service Pattern
Each microservice owns its dedicated database to ensure loose coupling and independent scalability.

### Auth Service Database: `finpay_auth`

#### Tables:
- **user**: Stores user authentication credentials
  - Columns: id, customer_id, email, password, role, enabled, account_locked, failed_attempts, created_at, updated_at
  
- **refresh_token**: Stores refresh tokens
  - Columns: id, token, customer_id, expiry_date, created_at

### Customer Service Database: `finpay_customer`

#### Tables:
- **customer**: Stores customer profile information
  - Columns: id, customer_id, first_name, last_name, email, phone, address, created_at, updated_at

### Account Service Database: `finpay_account`

#### Tables:
- **account**: Stores account information
  - Columns: id, account_number, customer_id, account_type, balance, currency, status, created_at, updated_at

### Payment Service Database: `finpay_payment`

#### Tables:
- **payment**: Stores payment transactions
  - Columns: id, payment_reference, from_account, to_account, amount, currency, status, created_at, updated_at

### Settlement Service Database: `finpay_settlement`

#### Tables:
- **settlement**: Stores settlement records
  - Columns: id, settlement_reference, payment_reference, from_account, to_account, amount, currency, status, created_at, updated_at

### Important Database Rules
- **No shared databases** between services
- **No cross-service joins** allowed
- **Communication only through APIs** or message brokers (future Kafka integration)
- **Each service manages its own data** independently

---

## Security Implementation

### Authentication Flow

#### 1. User Registration
```
Client → API Gateway → Auth Service → Customer Service (validation) → Auth DB
```

1. Client sends registration request with customerId and password
2. Auth Service validates customerId with Customer Service via WebClient
3. Auth Service encrypts password using BCrypt
4. User record created in auth database
5. Registration response sent to client

#### 2. User Login
```
Client → API Gateway → Auth Service → JWT Generation
```

1. Client sends login request with customerId and password
2. Auth Service authenticates using Spring Security AuthenticationManager
3. On success, generates JWT access token (15 minutes) and refresh token (7 days)
4. Returns tokens to client

#### 3. Token Refresh
```
Client → API Gateway → Auth Service → New Access Token
```

1. Client sends refresh token
2. Auth Service validates refresh token
3. Generates new access token
4. Returns new access token

### JWT Token Structure

#### Access Token
- **Expiration**: 15 minutes (900000 ms)
- **Claims**: customerId, role, expiration
- **Usage**: Authorization header for API requests

#### Refresh Token
- **Expiration**: 7 days (604800000 ms)
- **Storage**: Database table
- **Usage**: Obtain new access tokens

### Authorization

#### Roles
- **ROLE_USER**: Regular customer
- **ROLE_ADMIN**: Administrator
- **ROLE_OPERATIONS**: Operations team

#### Security Configuration
Each service (except auth) implements:
- `SecurityConfig`: Spring Security filter chain
- `JwtAuthenticationFilter`: Validates JWT tokens
- Stateless session management
- CSRF disabled

### Public Endpoints
- `/api/v1/auth/register`
- `/api/v1/auth/login`
- `/actuator/**` (for monitoring)

### Protected Endpoints
All other endpoints require valid JWT token in Authorization header:
```
Authorization: Bearer <access_token>
```

### Security Components

#### Common Library (`common-library`)
- **JwtService**: Token generation and validation
- **JwtAuthenticationFilter**: Filter for JWT validation
- **SecurityConstants**: Security-related constants

#### Service-Specific Security
- **Auth Service**: Custom authentication logic
- **Other Services**: JWT filter for request validation

---

## Data Flow

### Complete Payment Flow

#### Step 1: User Registration
```
1. Client → POST /api/v1/customers → Customer Service
2. Customer record created in finpay_customer DB
3. Client → POST /api/v1/auth/register → Auth Service
4. Auth Service validates with Customer Service
5. User record created in finpay_auth DB
```

#### Step 2: User Login
```
1. Client → POST /api/v1/auth/login → Auth Service
2. Authentication via Spring Security
3. JWT tokens generated
4. Tokens returned to client
```

#### Step 3: Account Creation
```
1. Client → POST /api/v1/accounts (with JWT) → API Gateway
2. API Gateway validates JWT
3. Request forwarded to Account Service
4. Account Service validates customer via Customer Client
5. Account record created in finpay_account DB
6. Account number generated
```

#### Step 4: Payment Initiation
```
1. Client → POST /api/v1/payments (with JWT) → API Gateway
2. API Gateway validates JWT
3. Request forwarded to Payment Service
4. Payment record created in finpay_payment DB
5. Payment reference generated
```

#### Step 5: Settlement Processing
```
1. Payment Service → POST /api/v1/settlements → Settlement Service
2. Settlement Service validates accounts
3. Debit from account (via Account Service)
4. Credit to account (via Account Service)
5. Settlement record created in finpay_settlement DB
6. Payment status updated
```

#### Step 6: Notification
```
1. Settlement Service → POST /api/v1/notifications → Notification Service
2. Notification delivered via Email/SMS/Push
3. Notification status tracked
```

---

## Service Communication

### Communication Patterns

#### 1. Synchronous Communication (WebClient)
Services communicate synchronously using Spring WebClient:

**Auth Service → Customer Service**:
- Validates customerId during registration
- Retrieves customer information

**Account Service → Customer Service**:
- Validates customer before account creation
- Retrieves customer details

**Payment Service → Account Service**:
- Validates source and destination accounts
- Checks account balances

**Settlement Service → Account Service**:
- Performs debit operations
- Performs credit operations

**Settlement Service → Notification Service**:
- Triggers notifications after settlement

#### 2. Service Discovery (Eureka)
All services register with Eureka Server and communicate using service names instead of hardcoded URLs:
- `customer-service` instead of `localhost:8081`
- `account-service` instead of `localhost:8082`
- etc.

#### 3. Load Balancing
API Gateway and WebClient use Eureka for client-side load balancing across multiple service instances.

### WebClient Configuration Example
```java
WebClient.builder()
    .baseUrl("http://customer-service")
    .build()
    .get()
    .uri("/api/v1/customers/customer-id/{customerId}", customerId)
    .retrieve()
    .bodyToMono(CustomerResponse.class)
    .block();
```

---

## Configuration Management

### Centralized Configuration
All service configurations are managed centrally through Config Server.

### Configuration Repository
**Location**: `finpay-config-repo/` (Git repository)

### Configuration Files
- `auth-service.properties`
- `customer-service.properties`
- `account-service.properties`
- `payment-service.properties`
- `settlement-service.properties`
- `notification-service.properties`
- `api-gateway.properties`
- `eureka-server.properties`

### Configuration Structure
Each service configuration includes:
- Server port
- Eureka client settings
- Database connection (PostgreSQL)
- JPA/Hibernate settings
- Liquibase changelog location
- JWT secret (for security)
- Management endpoints

### Service Bootstrap
Each service has:
```properties
spring.application.name=<service-name>
spring.config.import=optional:configserver:http://localhost:8888
```

### Dynamic Updates
Configuration can be updated without service restart using:
- `/actuator/refresh` endpoint
- Spring Cloud Config monitoring

---

## Port Mapping

### Infrastructure Services
- **Eureka Server**: 8761
- **Config Server**: 8888
- **API Gateway**: 8090

### Business Services
- **Customer Service**: 8081
- **Account Service**: 8082
- **Payment Service**: 8083
- **Settlement Service**: 8084
- **Notification Service**: 8085
- **Auth Service**: 8086

### Databases
- **PostgreSQL**: 5432 (default)
- **finpay_auth**: Auth service database
- **finpay_customer**: Customer service database
- **finpay_account**: Account service database
- **finpay_payment**: Payment service database
- **finpay_settlement**: Settlement service database

---

## Common Library

### Purpose
Shared components and utilities used across multiple microservices.

### Location
`common-library/`

### Components

#### 1. JwtService
**Package**: `com.finpay.common.security.JwtService`

**Responsibilities**:
- Generate JWT access tokens
- Validate JWT tokens
- Extract claims from tokens
- Check token expiration

**Key Methods**:
- `generateAccessToken(String customerId, String role)`
- `validateToken(String token)`
- `extractCustomerId(String token)`
- `extractRole(String token)`

#### 2. JwtAuthenticationFilter
**Package**: `com.finpay.common.security.JwtAuthenticationFilter`

**Responsibilities**:
- Intercept incoming requests
- Extract JWT from Authorization header
- Validate token using JwtService
- Set authentication in SecurityContext
- Handle token expiration

**Filter Chain**: Positioned before `UsernamePasswordAuthenticationFilter`

#### 3. SecurityConstants
**Package**: `com.finpay.common.security.SecurityConstants`

**Responsibilities**:
- Define security-related constants
- JWT header prefix
- Token type
- Secret key references

### Usage
Services that need JWT authentication include the common library as a Maven dependency:
```xml
<dependency>
    <groupId>com.finpay</groupId>
    <artifactId>common-library</artifactId>
    <version>1.0.0-SNAPSHOT</version>
</dependency>
```

---

## Project Structure

### Root Directory
```
finpay/
├── pom.xml                          # Parent Maven POM
├── .gitignore                       # Git ignore rules
├── docs/                            # Documentation
│   ├── 01-BRD.md
│   ├── 02-SDD.md
│   ├── 03-Architecture.md
│   ├── 04-Microservices.md
│   ├── 05-Database-Design.md
│   ├── 06-API-Standards.md
│   ├── 07-Security.md
│   ├── 08-Coding-Standards.md
│   ├── 09-Roadmap.md
│   └── 10-Decisions.md
├── infrastructure/                  # Infrastructure services
│   ├── eureka-server/
│   ├── config-server/
│   └── api-gateway/
├── services/                        # Business microservices
│   ├── auth-service/
│   ├── customer-service/
│   ├── account-service/
│   ├── payment-service/
│   ├── settlement-service/
│   └── notification-service/
├── common-library/                  # Shared components
│   ├── src/main/java/com/finpay/common/
│   │   └── security/
│   └── pom.xml
└── finpay-config-repo/             # Configuration repository
    ├── auth-service.properties
    ├── customer-service.properties
    ├── account-service.properties
    ├── payment-service.properties
    ├── settlement-service.properties
    ├── notification-service.properties
    ├── api-gateway.properties
    └── eureka-server.properties
```

### Service Structure (Standard Pattern)
Each service follows this structure:
```
service-name/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/com/finpay/service/
    │   │   ├── ServiceApplication.java      # Spring Boot main class
    │   │   ├── controller/                   # REST controllers
    │   │   ├── service/                      # Business logic
    │   │   │   └── impl/                     # Service implementations
    │   │   ├── repository/                   # Data access
    │   │   ├── entity/                       # JPA entities
    │   │   ├── dto/                          # Data transfer objects
    │   │   │   ├── request/
    │   │   │   └── response/
    │   │   ├── config/                       # Configuration classes
    │   │   ├── client/                       # Inter-service clients
    │   │   ├── exception/                    # Custom exceptions
    │   │   ├── enums/                        # Enumerations
    │   │   ├── mapper/                       # Object mapping
    │   │   └── util/                         # Utilities
    │   └── resources/
    │       ├── application.properties        # Local configuration
    │       └── db/changelog/                 # Liquibase changelogs
    └── test/
        └── java/com/finpay/service/
            └── service/                      # Unit tests
```

---

## Startup Sequence

### Prerequisites
1. PostgreSQL running on localhost:5432
2. All databases created:
   - finpay_auth
   - finpay_customer
   - finpay_account
   - finpay_payment
   - finpay_settlement

### Startup Order
1. **Eureka Server** (8761) - Service discovery must start first
2. **Config Server** (8888) - Configuration server
3. **API Gateway** (8090) - Entry point
4. **Auth Service** (8086) - Authentication
5. **Customer Service** (8081) - Customer management
6. **Account Service** (8082) - Account management
7. **Payment Service** (8083) - Payment processing
8. **Settlement Service** (8084) - Settlement processing
9. **Notification Service** (8085) - Notifications

### Verification
After startup, verify services are registered:
- Access Eureka Dashboard: `http://localhost:8761`
- Check registered services list

---

## API Standards

### RESTful Conventions
- **GET**: Retrieve resources
- **POST**: Create resources
- **PUT**: Update resources
- **DELETE**: Remove resources

### URL Patterns
- Plural nouns for resources: `/customers`, `/accounts`
- Resource identification: `/customers/{id}`
- Sub-resources: `/accounts/customer/{customerId}`

### HTTP Status Codes
- **200 OK**: Successful GET, PUT, DELETE
- **201 Created**: Successful POST
- **204 No Content**: Successful DELETE with no response body
- **400 Bad Request**: Invalid request data
- **401 Unauthorized**: Missing or invalid authentication
- **403 Forbidden**: Valid authentication but insufficient permissions
- **404 Not Found**: Resource not found
- **409 Conflict**: Resource already exists
- **500 Internal Server Error**: Server-side error

### Response Format
Standardized response structure:
```json
{
  "success": true,
  "message": "Operation successful",
  "data": {}
}
```

---

## Future Enhancements

### Planned Services
- **FX Service**: Currency conversion and foreign exchange
- **Reporting Service**: Dashboard and analytics
- **Risk Service**: Fraud detection and transaction limits
- **Audit Service**: Comprehensive audit trail
- **Transaction Service**: Transaction lifecycle management

### Planned Features
- **Kafka Integration**: Event-driven architecture
- **Docker Containerization**: Container orchestration
- **Kubernetes Deployment**: Orchestration and scaling
- **Distributed Tracing**: Zipkin/Jaeger integration
- **Circuit Breakers**: Resilience patterns
- **Rate Limiting**: API throttling
- **OAuth2/OIDC**: Enhanced authentication
- **Multi-tenancy**: Support for multiple organizations

---

## Development Guidelines

### Coding Standards
- Follow Java 21 best practices
- Use Lombok to reduce boilerplate
- Implement proper exception handling
- Write unit tests for business logic
- Use DTOs for API contracts
- Validate all input using Jakarta Validation

### Security Best Practices
- Never hardcode secrets
- Use environment variables for sensitive data
- Implement proper password hashing
- Validate all inputs
- Use HTTPS in production
- Implement rate limiting
- Regular security audits

### Database Best Practices
- Use database migrations (Liquibase)
- Never share databases between services
- Use connection pooling
- Implement proper indexing
- Regular backups

---

## Troubleshooting

### Common Issues

#### Service Not Registering with Eureka
- Verify Eureka Server is running
- Check `eureka.client.service-url.defaultZone` configuration
- Ensure service port is not already in use

#### Configuration Not Loading
- Verify Config Server is running
- Check `spring.config.import` property
- Ensure configuration file exists in config repo

#### Database Connection Failures
- Verify PostgreSQLis running
- Check database credentials
- Ensure database exists
- Verify connection URL format

#### JWT Validation Failures
- Check JWT secret consistency across services
- Verify token expiration
- Ensure Authorization header format: `Bearer <token>`

---

## Contact & Support

For questions or issues related to this project, refer to:
- Project documentation in `docs/` directory
- API documentation via Swagger (if implemented)
- Service logs via Actuator endpoints

---

**Document Version**: 1.0  
**Last Updated**: August 2026  
**Project Version**: 1.0.0-SNAPSHOT
