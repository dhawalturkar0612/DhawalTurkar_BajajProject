# FinServe 360

**Unified Financial Customer Service & Grievance Management Platform**

> Independent full-stack enterprise training prototype built with **Java 21, Spring Boot 4.2, Spring Cloud (Eureka, Gateway, OpenFeign), Angular 21, and MySQL 8**. Uses **100% synthetic demo data**.

---

## 1. Problem Statement & Solution

Financial-services organizations handle high volumes of customer requests across **Loans**, **EMI Network Cards**, and **Fixed Deposits** (such as duplicate EMI deductions, foreclosure statements, card blocks, and interest certificates). Without a unified system, requests suffer from delayed resolution, misrouting, SLA breaches, and poor visibility.

**FinServe 360** centralizes the entire ticket lifecycle—from self-service submission and workload-aware agent assignment to SLA monitoring, automated escalation, resolution, and customer satisfaction (CSAT) feedback.

---

## 2. System Architecture & Exact Request Flow

```mermaid
flowchart LR
    UI["Angular 21 UI (:4200)"] -->|HTTPS/REST + JWT| GW["API Gateway (:8080)"]
    GW <-->|Service Discovery| EUR["Eureka Server (:8761)"]
    GW --> CS["Customer Service (:8081)"]
    GW --> PS["Product Service (:8082)"]
    GW --> CMS["Case Management Service (:8083)"]
    GW --> NS["Notification Service (:8084)"]

    CMS -->|OpenFeign: Validate Ownership| PS
    CMS -->|OpenFeign: Fetch Dept Agents| CS
    CMS -->|OpenFeign: Best-Effort Notify| NS

    CS --> DB1[("customer_db")]
    PS --> DB2[("product_db")]
    CMS --> DB3[("case_db")]
    NS --> DB4[("notification_db")]
```

### End-to-End Request Flow
1. **Authentication**: User logs in or registers via Angular UI (`:4200`) → `api-gateway` (`:8080`) → `customer-service` (`:8081`). Password is verified with **BCrypt**, and a signed **JWT** containing `userId`, `customerId`/`employeeId`, `role`, and `fullName` is returned.
2. **Account Viewing**: Customer opens **My Products & Accounts** → Gateway routes to `product-service` (`:8082`), which derives `customerId` from the JWT principal and returns only that customer's accounts.
3. **Ticket Creation & Auto-Assignment**:
   - Customer submits a request → `case-management-service` (`:8083`) calls `product-service` via **OpenFeign** to verify account ownership.
   - Resolves the **SLA policy** (`dueAt`) based on category + priority.
   - Queries `customer-service` via **OpenFeign** for active agents in the mapped department and auto-assigns the agent with the **lowest open ticket count**.
   - Sends a non-blocking notification to `notification-service` (`:8084`).
4. **Investigation, Resolution & Escalation**:
   - Agent adds `CUSTOMER_VISIBLE` replies or `INTERNAL` notes and transitions status (`ASSIGNED → IN_PROGRESS → WAITING_FOR_CUSTOMER → RESOLVED` with a mandatory resolution note).
   - A background `@Scheduled` job (`SlaEscalationScheduler`) runs every 60 seconds, detects overdue tickets, creates an idempotent `Escalation` record, and alerts the Supervisor.
5. **Feedback & Analytics**: Customer submits a 1–5 CSAT rating on resolved/closed tickets; Supervisors and Admins monitor KPIs on the Dashboard.

---

## 3. Microservices Overview (6 Services)

| Service | Port | Type | Responsibility | Owned Database |
|---|---|---|---|---|
| `eureka-server` | `8761` | Infrastructure | Service registration & discovery | — |
| `api-gateway` | `8080` | Infrastructure | Single entry point, routing (`lb://`), CORS | — |
| `customer-service` | `8081` | Business | Auth, JWT issuance, RBAC, profiles, departments, agents | `customer_db` |
| `product-service` | `8082` | Business | Financial products, synthetic accounts, ownership check | `product_db` |
| `case-management-service` | `8083` | Business | Tickets, auto-assignment, SLA, escalations, CSAT, KPIs | `case_db` |
| `notification-service` | `8084` | Business | In-app notifications & read/unread tracking | `notification_db` |

### Synchronous vs. Asynchronous Communication
- **Synchronous**: Angular `HttpClient` → API Gateway → Microservices; OpenFeign calls between `case-management-service` and `product-service`, `customer-service`, and `notification-service` (with `3s` connect / `5s` read timeouts and graceful fallback on notifications).
- **Asynchronous / Background**: `@Scheduled(fixedRate = 60000)` SLA breach monitor (`SlaEscalationScheduler`), Eureka `DiscoveryClient` background heartbeats, and Angular RxJS `Observable` streams.

---

## 4. Project Folder Structure

```text
FinServe360/
├── README.md
├── .gitignore
├── .env.example
├── docker-compose.yml
├── Backend/
│   ├── eureka-server/
│   ├── api-gateway/
│   ├── customer-service/
│   ├── product-service/
│   ├── case-management-service/
│   └── notification-service/
│       └── src/main/java/com/FinServe/<service>/
│           ├── config/        # SecurityConfig, DataSeeder
│           ├── controller/    # REST Controllers
│           ├── service/       # Business Logic
│           ├── repository/    # Spring Data JPA Repositories
│           ├── entity/        # JPA Entities
│           ├── dto/           # Request/Response DTOs
│           ├── security/      # JwtAuthFilter, JwtService, UserPrincipal
│           ├── client/        # OpenFeign Clients (case-management)
│           ├── scheduler/     # SlaEscalationScheduler (case-management)
│           ├── enums/         # TicketStatus, TicketPriority, CommentVisibility
│           └── exception/     # GlobalExceptionHandler
├── Frontend/
│   └── finserve360-ui/
│       └── src/
│           ├── environments/  # environment.ts (API Gateway URL)
│           └── app/
│               ├── core/      # guards/, interceptors/, models/, services/
│               └── features/  # auth/, layout/, dashboard/, products/, tickets/,
│                              # escalations/, notifications/, admin/
├── database/
│   ├── init-databases.sql
│   ├── schema.sql
│   └── sample-data.sql
└── docs/
    ├── architecture.md
    ├── api-documentation.md
    ├── docker-guide.md
    ├── execution-guide.md
    └── test-cases.md
```

---

## 5. Security & JWT Architecture

- **Password Storage**: Hashed with `BCryptPasswordEncoder` (never stored or logged in plaintext).
- **Stateless JWT Verification**: `customer-service` signs HS256 JWTs (`jjwt 0.12.6`); **every** business microservice independently validates the token via its `JwtAuthFilter` and populates `SecurityContextHolder` with `UserPrincipal`.
- **Ownership & RBAC Enforcement**:
  - `customerId` and `userId` are always derived from the verified JWT principal—never trusted from request bodies.
  - Method-level `@PreAuthorize` guards enforce role access (`ROLE_CUSTOMER`, `ROLE_AGENT`, `ROLE_SUPERVISOR`, `ROLE_ADMIN`).
  - `INTERNAL` agent notes are stripped from customer API responses.
- **Angular Security**: `jwtInterceptor` attaches `Authorization: Bearer <token>` to outgoing requests; `authGuard` protects authenticated routes.

---

## 6. Database Design (4 Databases, 17 Tables)

Each business service owns its MySQL 8 schema—no cross-database foreign keys or cross-service table queries:

| Database | Tables (Count) | Key Entities |
|---|---|---|
| `customer_db` | **5** | `roles`, `departments`, `users`, `customers`, `employees` |
| `product_db` | **3** | `product_types`, `financial_products`, `customer_accounts` |
| `case_db` | **8** | `service_categories`, `sla_policies`, `service_requests`, `ticket_assignments`, `ticket_comments`, `ticket_history`, `escalations`, `customer_feedback` |
| `notification_db` | **1** | `notifications` |

SQL scripts are provided in [`database/init-databases.sql`](database/init-databases.sql), [`database/schema.sql`](database/schema.sql), and [`database/sample-data.sql`](database/sample-data.sql).

---

## 7. Quick Start (Docker Compose or Local)

### Option A: Docker Compose (Recommended)
1. Copy `.env.example` to `.env` and set `MYSQL_ROOT_PASSWORD`, `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET` (32+ characters).
2. Build backend JARs (if not already built):
   ```powershell
   foreach ($s in "eureka-server","api-gateway","customer-service","product-service","notification-service","case-management-service") {
     cd "Backend\$s"; .\mvnw.cmd clean package -DskipTests; cd ..\..
   }
   ```
3. Build and start all 8 containers:
   ```powershell
   docker compose up --build -d
   ```
   See [`docs/docker-guide.md`](docs/docker-guide.md) for full Docker Desktop and cleanup instructions.

### Option B: Local Development
See [`docs/execution-guide.md`](docs/execution-guide.md) for exact startup order (`eureka-server` → business services → `api-gateway` → `ng serve`).

### URLs & Synthetic Demo Accounts (Password: `Demo@1234`)
- **Angular UI**: `http://localhost:4200`
- **Eureka Dashboard**: `http://localhost:8761`
- **API Gateway**: `http://localhost:8080`
- **Demo Accounts**: `customer.demo@example.test` | `agent.demo@example.test` | `supervisor.demo@example.test` | `admin.demo@example.test`

---

## 8. Application Screenshots

### Authentication
| Sign In (with Demo Role Quick-Fill) | Customer Registration |
|---|---|
| ![Login](ScreenShots/Login/Login.png) | ![Register](ScreenShots/Login/Register.png) |

### Customer Portal
| My Products & Synthetic Accounts | Raise a Service Request |
|---|---|
| ![Customer Products](ScreenShots/CustomerProfile/CustomerProducts.png) | ![Raise Request](ScreenShots/CustomerProfile/CustomerRaiseRequest.png) |

| My Requests & Status Tracking |
|---|
| ![Customer My Requests](ScreenShots/CustomerProfile/CustomerMyRequest.png) |

### Agent, Supervisor & Admin Portals
| Agent Assigned Ticket Queue | Supervisor Operations Dashboard |
|---|---|
| ![Agent Assigned Tickets](ScreenShots/AgentProfile/AgentTicketsAssinged.png) | ![Supervisor Dashboard](ScreenShots/SupervisorProfile/Dashboard.png) |

| Supervisor SLA Escalation Queue | Admin Console (Roles & SLA Policies) |
|---|---|
| ![SLA Escalations](ScreenShots/SupervisorProfile/SLAEscalations.png) | ![Admin Console](ScreenShots/AdminProfile/AdminConsole.png) |

---

## 9. Testing & Documentation
- **Backend Unit Tests**: `CustomerAuthServiceTest` (`customer-service`) & `TicketWorkflowServiceTest` (`case-management-service`).
- **Docs**: [`docs/architecture.md`](docs/architecture.md) • [`docs/api-documentation.md`](docs/api-documentation.md) • [`docs/execution-guide.md`](docs/execution-guide.md) • [`docs/docker-guide.md`](docs/docker-guide.md) • [`docs/test-cases.md`](docs/test-cases.md)

---

**Developed by DhawalTurkar**
