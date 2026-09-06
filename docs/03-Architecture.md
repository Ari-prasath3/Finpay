# FinPay Architecture

                   Client
                     │
              API Gateway
                     │
    ┌───────────────────────────────────┐
    │                                   │
Auth Service                    Customer Service
│                                   │
├──────────────┐                    │
▼              ▼                    ▼
Account Service   Payment Service   Transaction Service
│
Risk Service
│
Settlement Service
├─────────────┐
▼             ▼
Notification Service  Audit Service

Future
-------
FX Service
Reporting Service
