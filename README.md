# CarePoint – Hospital Appointment Booking System

A Java full-stack portfolio project for fresher developers. It includes patient registration, doctor discovery, weekly schedules, date-specific appointment slots, booking and cancellation, doctor appointment management, and an administrator portal.

> **Educational demo only.** The seed users and doctor profiles are fictional. Do not use this application to store real patient data or operate a real healthcare service.

## Technology

- Java 17+
- Spring Boot 3.5.16
- Spring Web, Spring Data JPA, Hibernate
- Spring Security with server-side sessions and CSRF protection
- MySQL 8.4
- HTML, CSS and vanilla JavaScript (Fetch API)
- Maven, JUnit 5, Spring Boot Test, H2 for tests

## Prerequisites

1. JDK 17 or newer (`java -version`)
2. MySQL 8.x **or** Docker Desktop
3. Internet access on the first run (the included Maven wrapper downloads Maven and project dependencies when required)
4. IntelliJ IDEA or Eclipse (optional)

## Quick start on Windows

### Option A – use Docker for MySQL

1. Extract the ZIP.
2. Open Command Prompt or PowerShell in the extracted `hospital-appointment-booking-system` folder.
3. Start MySQL:

   ```powershell
   docker compose up -d mysql
   ```

4. Run the application (the included wrapper downloads Maven automatically on first use if Maven is not installed):

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

5. Open **http://localhost:8080**.

### Option B – use an existing local MySQL

Create the database (or let the configured MySQL connection create it if the account has permission):

```sql
CREATE DATABASE hospital_appointment_db;
```

The default connection settings are:

- Host: `localhost`
- Port: `3306`
- Database: `hospital_appointment_db`
- Username: `root`
- Password: `root`

Set environment variables before starting the app if your local credentials differ:

**PowerShell**

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
.\mvnw.cmd spring-boot:run
```

**Command Prompt**

```cmd
set DB_USERNAME=root
set DB_PASSWORD=your_mysql_password
.\mvnw.cmd spring-boot:run
```

## Demo accounts

The application seeds demo users, departments, doctors and 14 days of appointment slots on first startup.

| Role | Email | Password |
|---|---|---|
| Admin | `admin@hospital.com` | `Admin@12345` |
| Doctor | `doctor@hospital.com` | `Doctor@12345` |
| Doctor | `doctor2@hospital.com` | `Doctor@12345` |
| Patient | `patient@hospital.com` | `Patient@12345` |

You can also register as a new patient from the website. Change demo passwords before exposing the application to any network. For local overrides, set `ADMIN_PASSWORD`, `DOCTOR_PASSWORD`, and `PATIENT_PASSWORD` before first startup.

## Typical demo flow

1. Open the home page and select **Find a doctor**.
2. Log in as `patient@hospital.com` and book one of the seeded slots.
3. Log out and log in as `doctor@hospital.com` to confirm or reject the appointment.
4. Log out and log in as `admin@hospital.com` to add a department or create a doctor account.
5. Log in as the newly created doctor, add a weekly schedule and generate date-specific slots.

## Pages

- `/` – home page
- `/doctors.html` – doctor directory and department filter
- `/login.html` – login for all roles
- `/register.html` – patient registration
- `/booking.html?doctorId=1` – appointment booking (doctor ID is provided by the directory)
- `/patient-dashboard.html` – patient appointments
- `/doctor-dashboard.html` – doctor appointments and schedules
- `/admin-dashboard.html` – department, doctor and appointment management

## API overview

| Method | Endpoint | Access |
|---|---|---|
| GET | `/api/auth/csrf` | Public |
| POST | `/api/auth/register` | Public (creates patient) |
| POST | `/api/auth/login` | Public |
| GET | `/api/auth/me` | Authenticated |
| POST | `/api/auth/logout` | Authenticated |
| GET | `/api/departments` | Public |
| POST | `/api/departments` | Admin |
| GET | `/api/doctors` | Public |
| GET | `/api/doctors/{id}` | Public |
| GET | `/api/doctors/{id}/slots?date=YYYY-MM-DD` | Public |
| POST | `/api/patient/appointments` | Patient |
| GET | `/api/patient/appointments` | Patient |
| PATCH | `/api/patient/appointments/{id}/cancel` | Patient (owner only) |
| GET | `/api/doctor/appointments` | Doctor |
| PATCH | `/api/doctor/appointments/{id}/status` | Owning doctor |
| GET/POST | `/api/doctor/schedules` | Doctor |
| POST | `/api/doctor/slots/generate?date=YYYY-MM-DD` | Doctor |
| POST | `/api/admin/doctors` | Admin |
| GET | `/api/admin/doctors` | Admin |
| GET | `/api/admin/appointments` | Admin |

The browser frontend obtains a CSRF token from `/api/auth/csrf` and sends it in the `X-CSRF-TOKEN` header for state-changing requests.

## Booking safety and business rules

- A patient can book only a future slot marked `AVAILABLE`.
- A pessimistic database row lock is used while booking to prevent concurrent double booking.
- The database has a unique key for each doctor's date and slot start time.
- Patients can cancel their own future `PENDING` or `CONFIRMED` appointments.
- Doctor rejection releases the slot; confirmation keeps it booked.
- Admin, doctor and patient endpoints are protected by role-based authorization.
- Passwords are stored using BCrypt hashes.

## Database

Hibernate creates or updates these tables from the JPA entities:

- `users`
- `departments`
- `doctor_profiles`
- `doctor_schedules`
- `doctor_time_slots`
- `appointments`

A human-readable SQL reference is included at `database/schema.sql`.

## Run tests

```powershell
.\mvnw.cmd test
```

On macOS/Linux use `./mvnw test` (make sure the script is executable).

## Package as an executable JAR

```powershell
.\mvnw.cmd clean package
java -jar target/hospital-appointment-system-1.0.0.jar
```

On macOS/Linux use `./mvnw clean package`.

## Troubleshooting

- **Maven download fails:** install Maven manually, then run `mvn spring-boot:run`, or retry the included `mvnw.cmd` / `./mvnw` wrapper with internet access.
- **Communications link failure:** confirm MySQL/Docker is running and port `3306` is available.
- **Access denied for user:** update `DB_USERNAME` and `DB_PASSWORD` to match your MySQL account.
- **Port 8080 is busy:** set `PORT=8081` before starting and open `http://localhost:8081`.
- **No available slots:** use a seeded doctor and date in the next 14 days, or log in as a doctor, add a weekly schedule and generate slots for a future date.

## Suggested improvements for a second version

- Add email notifications for booking updates.
- Add pagination and search on admin lists.
- Add audit logs for appointment status changes.
- Add automated integration tests for authorization and concurrent booking.
- Add profile image upload and a proper password reset flow.
- Migrate the schema from Hibernate `update` to Flyway migrations before treating the project as production software.
