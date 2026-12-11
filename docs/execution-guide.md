# FinServe 360 — Execution Guide

## 1. Prerequisites
- Java 21 (`java -version`)
- MySQL 8.0 (`mysql --version`)
- Node.js & npm (`node -v`, `npm -v`)
- Angular CLI (`ng version`)

## 2. Configure Credentials
Set the following environment variables in PowerShell before starting backend services (replace dummy values with your local MySQL credentials):

```powershell
$env:DB_USERNAME="your_mysql_user"
$env:DB_PASSWORD="your_mysql_password"
$env:JWT_SECRET="your_32_plus_char_jwt_signing_secret_key"
```

## 3. Initialize Databases
Each service has `createDatabaseIfNotExist=true` and `ddl-auto=update`, or you can run the SQL scripts manually:
```powershell
mysql -u root -p < database/schema.sql
mysql -u root -p < database/sample-data.sql
```

## 4. Start Backend Services (in order)
Run each in its own terminal from `Backend/<service>`:
1. `cd Backend/eureka-server; .\mvnw.cmd spring-boot:run` (verify `http://localhost:8761`)
2. `cd Backend/customer-service; .\mvnw.cmd spring-boot:run` (`:8081`)
3. `cd Backend/product-service; .\mvnw.cmd spring-boot:run` (`:8082`)
4. `cd Backend/notification-service; .\mvnw.cmd spring-boot:run` (`:8084`)
5. `cd Backend/case-management-service; .\mvnw.cmd spring-boot:run` (`:8083`)
6. `cd Backend/api-gateway; .\mvnw.cmd spring-boot:run` (`:8080`)

## 5. Start Angular UI
```powershell
cd Frontend/finserve360-ui
npm install
npm start
```
Open `http://localhost:4200`.

## 6. Stop Application
Press `Ctrl+C` in each service terminal, or if using Docker Compose:
```powershell
docker compose down
```
