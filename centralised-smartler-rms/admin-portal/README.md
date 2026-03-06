# Admin Portal

Secure admin portal for application configuration management with two-factor authentication (2FA) via email OTP.

## Tech stack

- Java 17
- Spring Boot 3.2
- Spring Security 6
- Thymeleaf
- Spring Data JPA / Hibernate
- Flyway
- MySQL (configurable)
- Lombok
- Spring Mail

## Prerequisites

- JDK 17+
- Maven 3.8+
- MySQL 8 (or compatible)

## Setup

### 1. Database

Create a database (or let the app create it if using `createDatabaseIfNotExist=true`):

```sql
CREATE DATABASE IF NOT EXISTS admin_portal;
```

Configure in `application.yml` or via environment variables:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/admin_portal?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
    username: your_user
    password: your_password
```

### 2. Mail (for OTP)

Set mail settings for OTP delivery. Example (Gmail):

```yaml
spring:
  mail:
    host: smtp.gmail.com
    port: 587
    username: your_email@gmail.com
    password: your_app_password
    properties:
      mail.smtp.auth: true
      mail.smtp.starttls.enable: true
```

Or use environment variables:

- `MAIL_USERNAME`
- `MAIL_PASSWORD`

For local testing without real mail, you can use [Mailtrap](https://mailtrap.io) or similar and set `application-dev.yml` accordingly.

**Static OTP (no email):** Set `app.otp.static-code` to a 6-digit value (e.g. `123456`) in `application.yml` to skip email and always accept that code on the OTP verification page. Default is `123456` for convenience. For production, set `app.otp.static-code:` (empty) so only email OTPs work.

### 3. Run

From the `admin-portal` directory:

```bash
mvn spring-boot:run
```

Or from the parent project (if using aggregator POM):

```bash
mvn -pl admin-portal spring-boot:run
```

The app runs on **http://localhost:8081** by default.

### 4. First login

After the first Flyway migration, a default admin user is created:

- **Email:** `admin@example.com`
- **Password:** `admin123`
- **OTP (when static OTP is enabled, default):** `123456`

**Change this password after first login.**

Login flow:

1. Enter email and password on `/login`.
2. If valid, a 6-digit OTP is sent to your email (valid 5 minutes).
3. Enter the OTP on `/otp/verify`.
4. You are redirected to the dashboard.

## Roles and permissions

- **ADMIN** – All permissions (CONFIG_READ, CONFIG_WRITE, USER_MANAGE).
- **CONFIG_MANAGER** – CONFIG_READ, CONFIG_WRITE.

- **Configuration**: List (CONFIG_READ or CONFIG_WRITE). Edit (CONFIG_WRITE). Add/Delete (ADMIN only).
- **User management**: ADMIN or USER_MANAGE.

## Profiles

- Default: `application.yml`
- Dev: `spring.profiles.active=dev` uses `application-dev.yml` (sample DB and mail).

## Building

```bash
mvn clean package
java -jar target/admin-portal-1.0.0.jar
```

## Configuration reference

| Property | Description |
|----------|-------------|
| `server.port` | Server port (default 8081) |
| `spring.datasource.*` | Data source URL, username, password |
| `spring.mail.*` | Mail host, port, username, password |
| `app.otp.expiry-minutes` | OTP validity in minutes (default 5) |
| `app.otp.length` | OTP digit count (default 6) |
