# FinServe 360 — Docker & Deployment Guide

This guide covers building the backend JARs, creating Docker images, and running or stopping the complete **FinServe 360** stack using **Docker Compose** or **Docker Desktop**.

---

## 1. Container Architecture & Ports

| Service / Container | Purpose | Host Port | Container Port |
|---|---|---|---|
| `finserve360-mysql` | MySQL 8.0 (4 service-owned DBs) | `3307` *(avoids local MySQL `3306` conflict)* | `3306` |
| `finserve360-eureka` | Eureka Service Registry | `8761` | `8761` |
| `finserve360-customer` | Customer & Auth Service | `8081` | `8081` |
| `finserve360-product` | Product & Account Service | `8082` | `8082` |
| `finserve360-case-management` | Tickets, SLA & Escalations | `8083` | `8083` |
| `finserve360-notification` | In-App Notifications | `8084` | `8084` |
| `finserve360-gateway` | Spring Cloud API Gateway | `8080` | `8080` |
| `finserve360-ui` | Angular 21 UI (Nginx) | `4200` | `80` |

---

## 2. Step 1 — Build Backend JAR Files

Each microservice needs its own executable `.jar` file (created with `clean package`, **not** `clean compile`).

Run from `d:\BAJAJ TRAINING\Bajaj_Project` in PowerShell:

```powershell
foreach ($s in "eureka-server","api-gateway","customer-service","product-service","notification-service","case-management-service") {
  cd "Backend\$s"
  .\mvnw.cmd clean package -DskipTests
  cd ..\..
}
```

> **Note on `target/` files:** Maven generates both `*.jar` (the executable Spring Boot fat JAR) and `*.jar.original` (thin JAR without dependencies). The `Dockerfile`s automatically copy only `*.jar`.

---

## 3. Step 2 — Build & Run with Docker Compose (Recommended)

Ensure `.env` exists at the project root (copied from `.env.example` with your local `MYSQL_ROOT_PASSWORD`, `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET`).

### Build images and start all 8 containers
*(Skip Step 1 if your `.jar` files are already built and Java code hasn't changed.)*

```powershell
docker compose up --build -d
```

### Start existing images (without rebuilding)
```powershell
docker compose up -d
```

### Check status & logs
```powershell
docker compose ps
docker compose logs -f
```

### Verify in Browser
- **Eureka Dashboard**: `http://localhost:8761` (all 5 services should show **UP**)
- **FinServe 360 UI**: `http://localhost:4200`

### Demo Login Credentials (Password: `Demo@1234`)
- **Customer**: `customer.demo@example.test`
- **Agent**: `agent.demo@example.test`
- **Supervisor**: `supervisor.demo@example.test`
- **Admin**: `admin.demo@example.test`

*(Note: Docker's MySQL uses the `mysql_data` volume, which is separate from your local Windows MySQL on port `3306`. Users registered in Docker persist across `docker compose down` / `up`.)*

---

## 4. Stopping & Cleaning Up

- **Stop and remove containers (keeps database data):**
  ```powershell
  docker compose down
  ```
- **Pause containers without removing them:**
  ```powershell
  docker compose stop
  ```
- **Stop containers AND delete the Docker MySQL volume (fresh database reset):**
  ```powershell
  docker compose down -v
  ```
- **Stop and delete locally built images:**
  ```powershell
  docker compose down --rmi local
  ```

---

## 5. Rebuilding After Deleting Images

If you deleted the Docker images and want to recreate and run them:
1. *(Only if backend Java code changed)* Re-run the Maven `clean package` loop from **Section 2**.
2. Rebuild and start everything:
   ```powershell
   docker compose up --build -d
   ```

---

## 6. Alternative: Individual Images in Docker Desktop (Using Local Windows MySQL)

If you prefer building and running each backend image individually in Docker Desktop against your local Windows MySQL (`localhost:3306`):

```powershell
docker build -t finserve360-eureka-server:1.0 ./Backend/eureka-server
docker build -t finserve360-customer-service:1.0 ./Backend/customer-service
docker build -t finserve360-product-service:1.0 ./Backend/product-service
docker build -t finserve360-notification-service:1.0 ./Backend/notification-service
docker build -t finserve360-case-management-service:1.0 ./Backend/case-management-service
docker build -t finserve360-api-gateway:1.0 ./Backend/api-gateway
```

Start in **Docker Desktop → Images → Run → Optional settings** in this order:
1. `finserve360-eureka-server:1.0` → Port `8761`
2. `finserve360-customer-service:1.0` (`8081`), `finserve360-product-service:1.0` (`8082`), `finserve360-notification-service:1.0` (`8084`) → Env vars: `DB_HOST=host.docker.internal`, `EUREKA_URI=http://host.docker.internal:8761/eureka/`
3. `finserve360-case-management-service:1.0` (`8083`) → Env vars: `DB_HOST=host.docker.internal`, `EUREKA_URI=http://host.docker.internal:8761/eureka/`
4. `finserve360-api-gateway:1.0` (`8080`) → Env var: `EUREKA_URI=http://host.docker.internal:8761/eureka/`
