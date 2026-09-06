# Software Design Document (SDD)

## Project Name

FinPay

---

## Overview

FinPay is a cloud-native enterprise fintech payment platform built using a microservices architecture.

The system is designed to be scalable, secure, fault tolerant, and easy to maintain.

---

## Technology Stack

Backend
- Java 21
- Spring Boot
- Spring Cloud

Database
- PostgreSQL
- Liquibase

Infrastructure
- Config Server
- Eureka Server
- API Gateway

Messaging
- Kafka

Cache
- Redis

Security
- Spring Security
- JWT

Deployment
- Docker
- Docker Compose

Monitoring
- Spring Boot Actuator
- Prometheus
- Grafana

---

## Architecture Style

Microservices Architecture

Each service:
- Owns its own database
- Has independent deployment
- Communicates using REST and Kafka

---

## Design Principles

- Single Responsibility Principle
- Database Per Service
- Stateless APIs
- Event Driven Communication
- Secure by Design
- High Availability