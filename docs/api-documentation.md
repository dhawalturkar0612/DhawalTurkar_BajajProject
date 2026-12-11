# FinServe 360 — API Documentation (via Gateway `http://localhost:8080`)

| Service | Method & Path | Auth | Purpose |
|---|---|---|---|
| Customer | `POST /api/customers/auth/register` | Public | Register demo customer |
| Customer | `POST /api/customers/auth/login` | Public | Authenticate & receive JWT |
| Customer | `GET /api/customers/me` | Authenticated | Current user profile |
| Customer | `GET /api/customers/employees` | Agent/Supervisor/Admin | List active employees |
| Customer | `GET /api/customers/users` | Admin | List all users |
| Customer | `PATCH /api/customers/users/{id}/role` | Admin | Update user role |
| Product | `GET /api/products` | Authenticated | List financial products |
| Product | `GET /api/products/accounts/me` | Authenticated | Current customer's synthetic accounts |
| Product | `GET /api/products/accounts/{id}` | Authenticated | Account detail (ownership enforced) |
| Tickets | `POST /api/tickets` | Customer | Create service request (auto-assigns & sets SLA) |
| Tickets | `GET /api/tickets` | Authenticated | Role-scoped search/filter tickets |
| Tickets | `GET /api/tickets/{id}` | Authenticated | Ticket detail, comments, history, feedback |
| Tickets | `PATCH /api/tickets/{id}/assign` | Supervisor/Admin | Assign or reassign agent |
| Tickets | `PATCH /api/tickets/{id}/status` | Authenticated | Transition status (resolution note required for `RESOLVED`) |
| Tickets | `POST /api/tickets/{id}/comments` | Authenticated | Add `CUSTOMER_VISIBLE` or `INTERNAL` comment |
| Tickets | `POST /api/tickets/{id}/feedback` | Customer | Submit 1–5 CSAT rating on resolved/closed ticket |
| Tickets | `GET /api/tickets/escalations` | Supervisor/Admin | View SLA escalation queue |
| Tickets | `GET /api/tickets/dashboard/summary` | Authenticated | Role-scoped KPI metrics |
| Notifications | `GET /api/notifications/me` | Authenticated | Current user's notifications |
| Notifications | `PATCH /api/notifications/{id}/read` | Authenticated | Mark notification as read |
