# Database Design

Each Microservice owns its own database.

Customer Service
---------------
customer

Account Service
---------------
account

Payment Service
---------------
payment

Transaction Service
-------------------
transaction

Settlement Service
------------------
settlement

Notification Service
--------------------
notification

Audit Service
-------------
audit

Risk Service
------------
risk

FX Service
----------
exchange_rate

Reporting Service
-----------------
reports

Important Rules

- No shared database
- No cross-service joins
- Communicate only through APIs or Kafka