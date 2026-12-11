# FinServe 360
**Unified Financial Customer Service & Grievance Management Platform**

> Independent training prototype built with **Java 21, Spring Boot 4.2, Spring Cloud (Eureka, Gateway, OpenFeign), Angular 21, and MySQL 8**. Uses **synthetic demo data only**.

## Key Features
- **Authentication & RBAC**: JWT-based authentication (`ROLE_CUSTOMER`, `ROLE_AGENT`, `ROLE_SUPERVISOR`, `ROLE_ADMIN`) with BCrypt password hashing.
- **Microservices Architecture**:
  - `eureka-server` (`:8761`) — Service Registry
  - `api-gateway` (`:8080`) — Single entry point & CORS
  - `customer-service` (`:8081`) — Auth, users, roles, customers, employees, departments (`customer_db`)
  - `product-service` (`:8082`) — Product catalogue & synthetic Loans / EMI Cards / FDs (`product_db`)
  - `case-management-service` (`:8083`) — Tickets, auto-assignment, SLA policies, escalations, comments, audit history, CSAT feedback (`case_db`)
  - `notification-service` (`:8084`) — In-app notifications (`notification_db`)
- **Automated SLA & Escalation**: Configurable per-category/priority SLA targets, scheduled breach monitor, and idempotent escalations.
- **Role-Based Angular UI** (`:4200`): Tailored portals for Customers, Service Agents, Supervisors, and Administrators.

## Configuration (Dummy Values Notice)
All database credentials and JWT secrets use dummy placeholders (`CHANGE_ME_*`). Before running locally:
1. Copy `.env.example` to `.env` (or set environment variables in your terminal/IDE).
2. Update `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET` (at least 32 characters).

## Startup Order (Local)
1. Start **MySQL 8** and optionally run `database/schema.sql`.
2. Start `Backend/eureka-server`: `./mvnw.cmd spring-boot:run`
3. Start `Backend/customer-service`, `Backend/product-service`, `Backend/notification-service`
4. Start `Backend/case-management-service`
5. Start `Backend/api-gateway`
6. Start `Frontend/finserve360-ui`: `npm install && npm start` (open `http://localhost:4200`)

## Synthetic Demo Accounts (Password: `Demo@1234`)
- Customer: `customer.demo@example.test`
- Agent: `agent.demo@example.test`
- Supervisor: `supervisor.demo@example.test`
- Admin: `admin.demo@example.test`
