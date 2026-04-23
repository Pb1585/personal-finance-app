# 💰 Personal Finance App

A production-grade **Spring Boot** backend for personal finance management — covering authentication, accounts, transactions, budgets, goals, notifications, and settings.

---

## 🧱 Tech Stack

| Layer | Technology |
|-------|-----------|
| Framework | Spring Boot 3.2 |
| Language | Java 17 |
| Database | MySQL 8 + Liquibase |
| Cache | Redis 7 |
| Messaging | Apache Kafka |
| Auth | JWT (jjwt 0.12) |
| Docs | SpringDoc OpenAPI / Swagger |
| Build | Maven |
| Container | Docker + Docker Compose |

---

## 📦 Modules & APIs

| Module | Endpoints |
|--------|-----------|
| Auth | Register, Login, Refresh Token, Change Password |
| Accounts | CRUD — Checking, Savings, Credit Card, etc. |
| Transactions | CRUD with pagination, balance auto-update |
| Budgets | Create/track budgets by category & period |
| Goals | Create goals, contribute, track progress |
| Notifications | List, mark read, unread count |
| Settings | Get/update user preferences |

---

## 🚀 Getting Started

### Prerequisites
- Java 17+
- Maven 3.9+
- Docker & Docker Compose

### Run with Docker Compose

```bash
docker-compose up -d
```

This starts: MySQL · Redis · Zookeeper · Kafka · Kafka UI · Spring Boot App

### Run locally

```bash
# Start infra only
docker-compose up -d mysql redis zookeeper kafka

# Run the app
./mvnw spring-boot:run
```

---

## 📖 API Documentation

Once running, open:

```
http://localhost:8080/api/swagger-ui.html
```

---

## 🔐 Auth Flow

1. `POST /api/auth/register` — create account
2. `POST /api/auth/login` — get `accessToken` + `refreshToken`
3. Add `Authorization: Bearer <accessToken>` to all subsequent requests
4. `POST /api/auth/refresh-token` — get a new access token

---

## 🗄️ Database Migrations

Liquibase runs automatically on startup. Migration files are in:

```
src/main/resources/db/changelog/v1/
```

---

## 📊 Kafka Topics

| Topic | Trigger |
|-------|---------|
| `transaction.created` | Every new transaction |
| `budget.alert` | Budget threshold exceeded |
| `goal.achieved` | Goal target reached |
| `notification.send` | General notification dispatch |

Kafka UI: `http://localhost:8090`

---

## 📁 Project Structure

```
src/main/java/com/finance/app/
├── auth/           # JWT auth, user model, security filter
├── account/        # Account CRUD
├── transaction/    # Transaction CRUD + Kafka events
├── budget/         # Budget management
├── goal/           # Financial goals
├── notification/   # In-app notifications
├── settings/       # User preferences
├── kafka/          # Producer, consumer, events, topic config
└── common/         # Security config, exception handler, response wrapper
```
