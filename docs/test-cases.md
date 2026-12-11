# FinServe 360 — Test Cases

| Test ID | Scenario | Expected Result | Status |
|---|---|---|---|
| TC-01 | Register new demo customer | User created with BCrypt hash & JWT returned | Automated (`CustomerAuthServiceTest`) |
| TC-02 | Register duplicate email | `409 Conflict` returned; no duplicate user | Automated (`CustomerAuthServiceTest`) |
| TC-03 | Login with invalid password | `401 Unauthorized`; no token issued | Automated (`CustomerAuthServiceTest`) |
| TC-04 | Resolve ticket with resolution note | Transition `IN_PROGRESS -> RESOLVED` succeeds | Automated (`TicketWorkflowServiceTest`) |
| TC-05 | Resolve ticket without resolution note | `400 Bad Request`; state unchanged | Automated (`TicketWorkflowServiceTest`) |
| TC-06 | Invalid transition `CLOSED -> OPEN` | `400 Bad Request`; state unchanged | Automated (`TicketWorkflowServiceTest`) |
| TC-07 | SLA fallback calculation | Default `CRITICAL` SLA resolves to 240 mins | Automated (`TicketWorkflowServiceTest`) |
| TC-08 | Angular production build | `ng build` completes with zero errors | Verified via `npm run build` |
