# AgriTech Microservices Platform

End-to-end **Spring Boot 3.4.5 / Spring Cloud 2024.0.1 / Java 17** AgriTech Microservices Platform featuring:

1. **`eureka-server` (`8761`)** – Netflix Eureka Service Discovery Registry.
2. **`api-gateway` (`8080`)** – Spring Cloud Gateway routing `/api/auth/**`, `/api/crops/**`, and `/api/irrigation/**` with centralized CORS and JWT authentication filtering.
3. **`auth-service` (`8081`)** – Farmer/Admin registration, 6-digit Email OTP verification (10-minute expiry), JWT login (`403 Forbidden` if unverified), and internal profile lookup (`agritech_auth` MySQL DB).
4. **`crop-monitoring-service` (`8082`)** – Crop management, telemetry ingestion, **Smart Pest & Disease Risk Engine** (`LOW` / `MEDIUM` / `HIGH` / `CRITICAL`), OpenFeign integration with `auth-service` and `irrigation-service`, and **Automated Farmer Email Advisory System** (`agritech_crop` MySQL DB).
5. **`irrigation-service` (`8083`)** – Smart irrigation scheduling, manual/auto-drought triggers via OpenFeign, water usage logs, and analytics (`agritech_irrigation` MySQL DB).

---

## 1. Prerequisites & MySQL Setup

- **Java 17** (JDK 17+)
- **Maven 3.9+**
- **MySQL 8.0+** running on `localhost:3306` with:
  - Username: `root`
  - Password: `satishu143`
- No manual SQL scripts needed! Each service JDBC URL uses `?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` (`agritech_auth`, `agritech_crop`, `agritech_irrigation`) with `ddl-auto=update` and a safe `CommandLineRunner` seeder that inserts sample data only when tables are empty.

---

## 2. Importing & Running in Spring Tool Suite (STS)

1. Open **Spring Tool Suite (STS)**.
2. Click **File -> Import -> Maven -> Existing Maven Projects**.
3. Browse to `agritech-platform/` (the root folder containing the parent `pom.xml`), select all 6 projects (parent + 5 microservices), and click **Finish**.
4. Wait for Maven dependency resolution to complete (or run `mvn clean compile` in Terminal).
5. **(Optional)** Configure Gmail SMTP environment variables in STS Run Configurations (`auth-service` and `crop-monitoring-service`) if you want real emails delivered (see Section 3).
6. **Start the microservices in this exact order** (right-click each `*Application.java` -> **Run As -> Spring Boot App**, or use the STS **Boot Dashboard**):
   1. `eureka-server` (`EurekaServerApplication`) -> wait until `http://localhost:8761` is up.
   2. `auth-service` (`AuthServiceApplication`) -> port `8081`.
   3. `irrigation-service` (`IrrigationServiceApplication`) -> port `8083`.
   4. `crop-monitoring-service` (`CropMonitoringServiceApplication`) -> port `8082`.
   5. `api-gateway` (`ApiGatewayApplication`) -> port `8080`.
7. Verify all 4 client services appear as **UP** on the Eureka Dashboard at `http://localhost:8761`.

---

## 3. Configuring Gmail App Password for Real Emails

Both `auth-service` and `crop-monitoring-service` use `spring-boot-starter-mail` with `smtp.gmail.com:587` (STARTTLS).

- If `MAIL_USERNAME` / `MAIL_PASSWORD` are left blank, the platform **never crashes**—it logs the exact 6-digit OTP and formatted crop alert in the console (and returns `otpCode` in the registration response for effortless local testing).
- To send **real Gmail emails**:
  1. Enable **2-Step Verification** on your Google Account.
  2. Go to **Google Account -> Security -> App Passwords**, generate a 16-character App Password for `Mail`.
  3. Set environment variables before launching STS or Docker:
     ```powershell
     $env:MAIL_USERNAME="your.email@gmail.com"
     $env:MAIL_PASSWORD="your-16-char-app-password"
     ```
     (Or add `MAIL_USERNAME` and `MAIL_PASSWORD` under **Run Configurations -> Environment** in STS for `auth-service` and `crop-monitoring-service`.)

---

## 4. Running the Postman Collection End-to-End

1. Open **Postman**.
2. Import both files from `postman/`:
   - `postman/AgriTech_Microservices.postman_collection.json`
   - `postman/AgriTech_Local.postman_environment.json`
3. Select the **`AgriTech Local`** environment in the top-right dropdown.
   - *Tip:* By default `useUniqueEmail` is `true` so you can re-run the entire collection repeatedly without email conflicts. To receive real emails in your inbox during a live demo, set `useUniqueEmail` to `false` and set `farmerEmail` to your Gmail address.
4. Click **Run collection** on `AgriTech Microservices Platform` (or execute requests `1` through `8` in order):
   1. **Register Farmer** (`POST /api/auth/register`) -> saves `userId`, `farmerEmail`, and `otpCode`.
   2. **Verify Email OTP** (`POST /api/auth/verify-email`) -> marks user `verified=true`.
   3. **Login & Auto-Save JWT Token** (`POST /api/auth/login`) -> saves `jwtToken`.
   4. **Create Crop** (`POST /api/crops`) -> saves `cropId`.
   5. **Submit Critical Crop Telemetry** (`POST /api/crops/telemetry`) -> computes `CRITICAL` risk, triggers OpenFeign auto-irrigation in `irrigation-service`, fetches farmer email via OpenFeign from `auth-service`, and dispatches the farmer alert email.
   6. **Send Manual Crop Advisory Email** (`POST /api/crops/{{cropId}}/send-advisory`) -> sends an on-demand advisory report.
   7. **View Auto-Created Irrigation Schedules** (`GET /api/irrigation/schedules/crop/{{cropId}}`) -> confirms `AUTO_DROUGHT` schedule created by Feign.
   8. **View Risk Analytics** (`GET /api/crops/analytics/risk`) -> returns platform-wide risk & irrigation analytics.

---

## 5. Build & Automated Testing

Run all unit and Spring Boot integration tests across all 5 modules from `agritech-platform/`:

```bash
mvn clean test
```

---

## 6. Simple One-Command Cloud Deployment

### Option A: Local / VM Docker Compose (One Command)
From `agritech-platform/deployment/`:

```bash
docker compose up -d --build
```

Optional real email support:
```bash
MAIL_USERNAME="your.email@gmail.com" MAIL_PASSWORD="your-app-password" docker compose up -d --build
```

Endpoints once healthy:
- **API Gateway**: `http://localhost:8080`
- **Eureka Dashboard**: `http://localhost:8761`

### Option B: AWS EC2 Single-Host Deployment with Terraform
From `agritech-platform/deployment/terraform/`:

```bash
terraform init
terraform apply -var="git_repo_url=https://github.com/<your-org>/agritech-platform.git"
```

Terraform provisions one `t3.medium` Amazon Linux 2023 EC2 instance with Docker + Docker Compose installed, opens ports `22`, `8080`, and `8761`, launches the entire stack automatically, and outputs `api_gateway_url` and `eureka_dashboard_url`.
