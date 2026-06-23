# PlayBnB Islamabad

> **Book your court. Own the game.**

A desktop sports-venue booking application built with **JavaFX + Java 21 + Microsoft SQL Server**. PlayBnB digitalises the manual, phone-based process of reserving sports courts and grounds across Islamabad — eliminating double-bookings, miscommunication, and wasted trips.

---

## Table of Contents

- [About the Project](#about-the-project)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
- [Design Patterns](#design-patterns)
- [Use Cases](#use-cases)
- [Prerequisites](#prerequisites)
- [Setup & Installation](#setup--installation)
- [Running the App](#running-the-app)
- [Default Credentials](#default-credentials)
- [Database Schema Overview](#database-schema-overview)
- [Project Structure](#project-structure)
- [Team](#team)

---

## About the Project

Sports facilities across Islamabad sectors (F-7, G-9, Bahria Town, DHA) — futsal arenas, cricket grounds, badminton halls, padel courts, basketball and tennis courts — are currently booked via phone calls and word-of-mouth. This causes frequent double-bookings, opaque pricing, and no formal transaction records.

**PlayBnB Islamabad** solves this with a centralized, role-aware platform where:

- **Players** discover and book venues
- **Hosts** list and manage their facilities
- **Admins** oversee all activity from a unified dashboard

All backed by a shared Microsoft SQL Server database with no internet connection required.

---

## Features

### Player
- Search venues by sport, sector, price, and star rating
- View venue details with a real-time hourly slot grid
- Book single or multi-hour slots (race-condition safe)
- Cancel bookings within the venue's cancellation window
- Write reviews on completed bookings
- Manage profile (name, phone, profile picture, password)

### Host
- List new venues with sports, amenities, and operating hours
- Edit venue details and toggle Active/Inactive status
- View and manage incoming booking requests
- Mark sessions as completed

### Admin
- Central dashboard for managing all users and venues
- Lock/unlock user accounts
- Receive in-app notifications on every booking event

### System
- Automated 1-hour time slot generation on first date view
- Real-time conflict prevention for overlapping bookings
- In-app notification dispatch to all parties (Player, Host, Admin)
- Aggregate star-rating recalculation on each new review
- SHA-256 password hashing

---

## Tech Stack

| Component        | Technology              | Version         |
|------------------|-------------------------|-----------------|
| Language         | Java                    | 21 (LTS)        |
| UI Framework     | JavaFX                  | 21.0.4          |
| Build Tool       | Apache Maven            | 3.9             |
| Database         | Microsoft SQL Server    | 2019+           |
| JDBC Driver      | mssql-jdbc              | 12.4.2.jre11    |
| Architecture     | 3-Layer (UI → Service → DAO) | Strict unidirectional |
| Password Security| SHA-256 hashing         | `PasswordHasher` utility |
| Concurrency      | JavaFX `Task<T>`        | All DB calls off FX Application Thread |

---

## Architecture

The project follows a strict **3-layer architecture**:

```
UI Layer (JavaFX views)
        ↓
Service Layer (business logic / use-case controllers)
        ↓
DAO Layer (SQL queries via JDBC)
        ↓
Microsoft SQL Server
```

All three layers are wired through the `AppContext` singleton (Service Locator pattern), keeping coupling low and cohesion high.

```
src/main/java/com/playbnb/
├── domain/      ← Entity classes (Player, Host, Admin, Venue, Sport,
│                   Amenity, TimeSlot, Booking, Review, Notification)
├── db/          ← DAO layer + Singleton Database connection
├── service/     ← Business logic (Auth, Venue, Booking, Review,
│                   Profile, Notification)
├── app/         ← AppContext (Service Locator / Singleton wiring)
└── ui/          ← JavaFX views (programmatic, one screen per use case)
```

---

## Design Patterns

### GoF Patterns

| Pattern    | Where Applied |
|------------|---------------|
| **Singleton** | `Database`, `Session`, `AppContext` |
| **DAO** | Every `*Dao` class encapsulates table access |
| **Factory** | `UserFactory` builds Player/Host; `UserDao.map` chooses subclass from role |
| **Observer** | `NotificationService` lets UI listeners subscribe to booking/review events |
| **MVC** | UI views call services; services use DAOs |

### GRASP Principles

| Principle | Where Applied |
|-----------|---------------|
| **Information Expert** | `Venue.computeCost`, `Venue.fitsOperatingHours`, `ReviewService` aggregates rating |
| **Creator** | `BookingService` creates `Booking` (owns the required data) |
| **Controller** | Service classes act as use-case controllers |
| **Polymorphism** | `User` (abstract) → `Player` / `Host` / `Admin` via `getRole()` |
| **Low Coupling / High Cohesion** | DAOs isolate DB; services isolate logic |
| **Pure Fabrication** | `NotificationService`, `AppContext` |

---

## Use Cases

| UC  | Description               | Service Entry Point                          | UI Screen            |
|-----|---------------------------|----------------------------------------------|----------------------|
| 01  | Register Account          | `AuthService.register`                       | `RegisterView`       |
| 02  | Login                     | `AuthService.login`                          | `LoginView`          |
| 03  | Search Venues             | `VenueService.search`                        | `SearchView`         |
| 04  | View Venue                | `VenueService.getById` / `getSlotsForDate`   | `VenueDetailsView`   |
| 05  | Book a Venue              | `BookingService.book`                        | `BookingDialog`      |
| 06  | Cancel Booking            | `BookingService.cancel`                      | `MyBookingsView`     |
| 07  | List Venue                | `VenueService.listVenue`                     | `VenueFormDialog`    |
| 08  | Manage Venue              | `VenueService.updateVenue` / `setStatus`     | `MyVenuesView`       |
| 09  | View/Manage Bookings (Host) | `BookingService.requestsForHost` / `markCompleted` | `HostBookingsView` |
| 10  | Write Review              | `ReviewService.submit`                       | `WriteReviewDialog`  |
| 11  | Manage Profile            | `ProfileService.update` / `changePassword`   | `ProfileView`        |
| 12  | View Booking History      | `BookingService.historyForPlayer`            | `MyBookingsView`     |

---

## Prerequisites

Install the following before running the project:

1. **JDK 21** — [Eclipse Temurin 21](https://adoptium.net/) (recommended)
   ```powershell
   java -version   # Must show 21.x.x
   ```
   If it still shows an older version, set `JAVA_HOME` to the JDK 21 directory and prepend `%JAVA_HOME%\bin` to your PATH.

2. **Apache Maven 3.9+** — [Download](https://maven.apache.org/download.cgi), unzip, and add `bin` to PATH.
   ```powershell
   mvn -v
   ```

3. **Microsoft SQL Server 2019+** — [Download](https://www.microsoft.com/en-us/sql-server/sql-server-downloads). Note your SA password during setup.

> **Tip:** Opening the project in **IntelliJ IDEA Community** is the easiest path — it bundles its own JDK and Maven.

---

## Setup & Installation

### 1. Clone or Extract the Project

```powershell
# If cloning from Git:
git clone <repo-url>
cd SDAproject

# Or extract the zip and open the SDAproject folder.
```

### 2. Create the Database

Make sure SQL Server is running, then execute the schema script:

```powershell
sqlcmd -S localhost -U sa -P <your-password> -i schema.sql
```

This creates the `PlayBnB` database, all tables, and seeds a default admin account.

Optionally load demo data:

```powershell
sqlcmd -S localhost -U sa -P <your-password> -i seed.sql
```

### 3. Configure the Database Connection

Edit `src/main/resources/db.properties` to match your SQL Server credentials:

```properties
db.url=jdbc:sqlserver://localhost:1433;databaseName=PlayBnB;encrypt=false;trustServerCertificate=true
db.user=sa
db.password=your_password_here
```

---

## Running the App

```powershell
mvn clean javafx:run
```

Maven will download JavaFX and the SQL Server JDBC driver on the first run. The app window will open after a successful build.

---

## Default Credentials

A default admin account is seeded by `schema.sql`:

| Field    | Value              |
|----------|--------------------|
| Email    | `admin@playbnb.pk` |
| Password | `admin123`         |

To create a Player or Host account, click the **Register** link on the Login screen.

---

## Database Schema Overview

| Table              | Description                                      |
|--------------------|--------------------------------------------------|
| `users`            | All users (Player, Host, Admin) with role column |
| `venues`           | Venue listings with pricing and operating hours  |
| `venue_sports`     | Many-to-many: venues ↔ sports                    |
| `venue_amenities`  | Amenities per venue with availability flag        |
| `time_slots`       | Auto-generated hourly slots (OPEN/BOOKED/BLOCKED) |
| `bookings`         | Booking records linking players, venues, slots   |
| `reviews`          | Player reviews on completed bookings             |
| `notifications`    | In-app notification log for all booking events   |

---

## Project Structure

```
SDAproject/
├── pom.xml                         ← Maven build config (Java 21, JavaFX 21.0.4)
├── schema.sql                      ← MS SQL Server DDL
├── seed.sql                        ← Demo data
├── README.md
└── src/
    └── main/
        └── java/com/playbnb/
            ├── Main.java           ← Entry point
            ├── AppLauncher.java
            ├── app/
            │   └── AppContext.java ← Service Locator / wiring
            ├── domain/             ← Entity classes
            │   ├── User.java (abstract)
            │   ├── Player.java
            │   ├── Host.java
            │   ├── Admin.java
            │   ├── Venue.java
            │   ├── Booking.java
            │   ├── TimeSlot.java
            │   ├── Review.java
            │   ├── Notification.java
            │   ├── Sport.java
            │   └── Amenity.java
            ├── db/                 ← DAO layer
            │   ├── Database.java
            │   ├── UserDao.java
            │   ├── VenueDao.java
            │   ├── BookingDao.java
            │   ├── TimeSlotDao.java
            │   ├── ReviewDao.java
            │   └── NotificationDao.java
            ├── service/            ← Business logic
            │   ├── AuthService.java
            │   ├── VenueService.java
            │   ├── BookingService.java
            │   ├── ReviewService.java
            │   ├── ProfileService.java
            │   ├── NotificationService.java
            │   ├── AdminService.java
            │   ├── UserFactory.java
            │   ├── PasswordHasher.java
            │   └── Session.java
            └── ui/                 ← JavaFX screens
                ├── LoginView.java
                ├── DashboardShell.java
                ├── BookingDialog.java
                ├── MyBookingsView.java
                ├── MyVenuesView.java
                ├── HostBookingsView.java
                ├── HostDashboard.java
                ├── AdminDashboard.java
                ├── AdminUsersView.java
                ├── AdminVenuesView.java
                └── Navigator.java
```

---

## Team

**Course:** Software Design & Analysis — BSCS-4G, FAST NUCES Islamabad  
**Supervised by:** Mr. Majid Hussain

| # | Name         | Roll Number | Role                     |
|---|--------------|-------------|--------------------------|
| 1 | Asad Ali     | 24i-0539    | Team Manager / Developer |
| 2 | Humbal Rana  | 24i-0789    | Analyst / Designer       |
| 3 | Rehan Ahmed  | 24i-0622    | Developer / QA Manager   |

---

## Notes

- **Payment:** Pay at Venue only — no online payment processing (out of scope per Deliverable #1).
- **Cancellations:** Enforced per venue's cancellation window (default 24 hours).
- **Time Slots:** Lazy-generated as 1-hour blocks within operating hours when a date is first viewed.
- **Passwords:** SHA-256 hashed. The seeded admin uses plaintext on first login and is auto-rehashed on the next password change.
- **Performance:** Search results render within 2 seconds for up to 50 venues; slot grid loads within 1 second per date.
