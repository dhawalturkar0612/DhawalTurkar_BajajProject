# FinServe 360 — Architecture & Database Ownership

## Component Architecture
- **Angular 21 UI** (`:4200`) → calls **API Gateway** (`:8080`) only.
- **Eureka Server** (`:8761`) → service registration and discovery.
- **Customer Service** (`:8081`) → `customer_db` (`users`, `roles`, `customers`, `employees`, `departments`).
- **Product Service** (`:8082`) → `product_db` (`product_types`, `financial_products`, `customer_accounts`).
- **Case Management Service** (`:8083`) → `case_db` (`service_requests`, `service_categories`, `sla_policies`, `ticket_assignments`, `ticket_comments`, `ticket_history`, `escalations`, `customer_feedback`).
- **Notification Service** (`:8084`) → `notification_db` (`notifications`).

## Inter-Service Communication
- `case-management-service` communicates with `product-service` (ownership check), `customer-service` (department agents for workload-aware assignment), and `notification-service` (best-effort notifications with non-blocking fallback) via **OpenFeign**.
- Every business service independently validates the **JWT** signature and enforces role + ownership checks.
