# 🩸 Blood Bank Management System

![Java](https://img.shields.io/badge/Java-17-orange?logo=java)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green?logo=springboot)
![MySQL](https://img.shields.io/badge/MySQL-8.0-blue?logo=mysql)
![CI](https://github.com/Shahtanishka/blood-bank/actions/workflows/maven.yml/badge.svg)
![License](https://img.shields.io/badge/license-MIT-blue)

A production-grade **REST API** for blood bank management built with **Spring Boot**, **Hibernate/JPA**, and **JWT authentication**. Supports three user roles — Admin, Donor, and Receiver — with role-based access control, automated inventory tracking, and Swagger UI documentation.

---

## ✨ Features

| Feature | Description |
|---|---|
| 🔐 JWT Auth | Stateless authentication with role-based access (ADMIN / DONOR / RECEIVER) |
| 🩸 Inventory Management | Admin can add/reduce blood units per blood type; auto-updated on approvals |
| 📅 Donor Appointments | Donors book appointments; Admin approves and stock auto-increments |
| 🏥 Blood Requests | Receivers submit requests; Admin approves and stock auto-decrements |
| 📖 Swagger UI | Full API docs at `/swagger-ui.html` |
| ✅ JUnit Tests | Unit tests with Mockito covering service layer logic |
| 🔄 GitHub Actions CI | Auto-builds and runs tests on every push |

---

## 🗃️ Database Schema

```
admin_login        → Admin credentials
donor_register     → Donor & Receiver accounts (role-based)
blood_inventory    → Blood type + available units
donor_appointment  → Donation appointments (PENDING / APPROVED / COMPLETED)
blood_requests     → Blood requests (PENDING / APPROVED / FULFILLED)
```

**Relationships:**
- `donor_appointment.donor_id` → `donor_register.donor_id`
- `blood_requests.receiver_id` → `donor_register.donor_id`
- Approving an appointment → `blood_inventory.units + 1`
- Approving a request → `blood_inventory.units - unitsRequired`

---

## 🚀 Setup — Step by Step

### Prerequisites
- Java 17+ → [Download](https://adoptium.net/)
- Maven 3.8+ → [Download](https://maven.apache.org/download.cgi)
- MySQL 8.0+ → [Download](https://dev.mysql.com/downloads/)
- Git → [Download](https://git-scm.com/)

---

### Step 1 — Clone the repository

```bash
git clone https://github.com/Shahtanishka/blood-bank.git
cd blood-bank
```

---

### Step 2 — Create the MySQL database

Open MySQL Workbench or your terminal:

```sql
CREATE DATABASE bloodbank;
```

> The tables are created automatically by Hibernate on first run (`spring.jpa.hibernate.ddl-auto=update`).

---

### Step 3 — Configure database credentials

Open `src/main/resources/application.properties` and update:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bloodbank?useSSL=false&serverTimezone=UTC
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

---

### Step 4 — Build the project

```bash
mvn clean install -DskipTests
```

---

### Step 5 — Run the application

```bash
mvn spring-boot:run
```

The server starts at **http://localhost:8080**

---

### Step 6 — Open Swagger UI

Navigate to:

```
http://localhost:8080/swagger-ui.html
```

All endpoints are documented and testable directly from the browser.

---

## 🔑 API Quick Reference

### Auth (public)
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register as DONOR / RECEIVER / ADMIN |
| POST | `/api/auth/login` | Login → returns JWT token |

### Donor (requires DONOR role)
| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/donor/appointments` | Book a donation appointment |
| GET | `/api/donor/appointments` | View my appointments |

### Receiver (requires RECEIVER role)
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/receiver/inventory` | Check available blood stock |
| POST | `/api/receiver/requests` | Submit a blood request |
| GET | `/api/receiver/requests` | View my requests |

### Admin (requires ADMIN role)
| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/admin/inventory` | View all blood stock |
| POST | `/api/admin/inventory/{bloodType}/add` | Add units to stock |
| GET | `/api/admin/appointments/pending` | View pending appointments |
| PUT | `/api/admin/appointments/{id}/approve` | Approve appointment + update stock |
| GET | `/api/admin/requests/pending` | View pending blood requests |
| PUT | `/api/admin/requests/{id}/approve` | Approve request + deduct stock |

---

### Using JWT in Swagger
1. Call `/api/auth/login` → copy the `token` from the response
2. Click **Authorize** (🔒) at the top of Swagger UI
3. Enter: `Bearer <your-token>`
4. All protected endpoints are now accessible

---

## 🧪 Running Tests

```bash
mvn test
```

Tests use an **H2 in-memory database** — no MySQL setup needed for CI.

```
✔ BloodInventoryServiceTest (5 tests)
✔ AuthServiceTest (4 tests)
```

---

## 🔄 CI/CD

GitHub Actions automatically runs on every push to `main`:

1. Compiles the project
2. Runs all JUnit tests
3. Packages the JAR
4. Uploads JAR as a build artifact

View the workflow: `.github/workflows/maven.yml`

---

## 🛠️ Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| ORM | Hibernate / JPA |
| Database | MySQL 8.0 |
| Auth | JWT (jjwt 0.11) |
| Testing | JUnit 5 + Mockito |
| CI/CD | GitHub Actions |
| API Docs | Swagger / OpenAPI 3 |
| Build | Maven |

---

## 📁 Project Structure

```
src/
├── main/java/com/bloodbank/
│   ├── BloodBankApplication.java
│   ├── config/          # JWT, Security, Exception Handler
│   ├── controller/      # Auth, Admin, Donor, Receiver
│   ├── dto/             # Request/Response objects
│   ├── entity/          # Hibernate entities
│   ├── repository/      # JPA repositories
│   └── service/         # Business logic
└── test/java/com/bloodbank/
    └── service/         # JUnit + Mockito tests
```

---

## 👩‍💻 Author

**Tanishka Ashish Shah**
B.Tech Computer Engineering — PES's College of Engineering, Phaltan
[LinkedIn](https://linkedin.com/in/tanishka-shah-6b88672a5) • [GitHub](https://github.com/Shahtanishka)
