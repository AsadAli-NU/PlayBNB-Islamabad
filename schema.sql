-- PlayBnB Islamabad - MS SQL Server schema

-- 1. Create the Database
IF NOT EXISTS (SELECT * FROM sys.databases WHERE name = 'PlayBnB')
BEGIN
    CREATE DATABASE PlayBnB;
END
GO

USE PlayBnB;
GO

-- 2. Drop existing tables (in reverse order of dependencies)
IF OBJECT_ID('notifications', 'U') IS NOT NULL DROP TABLE notifications;
IF OBJECT_ID('reviews', 'U') IS NOT NULL DROP TABLE reviews;
IF OBJECT_ID('bookings', 'U') IS NOT NULL DROP TABLE bookings;
IF OBJECT_ID('time_slots', 'U') IS NOT NULL DROP TABLE time_slots;
IF OBJECT_ID('venue_amenities', 'U') IS NOT NULL DROP TABLE venue_amenities;
IF OBJECT_ID('venue_sports', 'U') IS NOT NULL DROP TABLE venue_sports;
IF OBJECT_ID('venues', 'U') IS NOT NULL DROP TABLE venues;
IF OBJECT_ID('users', 'U') IS NOT NULL DROP TABLE users;
GO

-- 3. Create Tables
CREATE TABLE users (
    user_id          INT IDENTITY(1,1) PRIMARY KEY,
    role             VARCHAR(20) NOT NULL CHECK (role IN ('PLAYER','HOST','ADMIN')),
    name             VARCHAR(120) NOT NULL,
    email            VARCHAR(150) NOT NULL UNIQUE,
    phone            VARCHAR(30),
    password_hash    VARCHAR(255) NOT NULL,
    date_registered  DATE NOT NULL,
    preferred_sector VARCHAR(50)  NULL,    -- player only
    business_name    VARCHAR(150) NULL,    -- host only
    profile_picture  VARCHAR(255) NULL,
    admin_level      INT          NULL,    -- admin only
    failed_attempts  INT NOT NULL DEFAULT 0,
    locked           BIT NOT NULL DEFAULT 0
);

CREATE TABLE venues (
    venue_id                   INT IDENTITY(1,1) PRIMARY KEY,
    host_id                    INT NOT NULL,
    venue_name                 VARCHAR(150) NOT NULL,
    description                VARCHAR(MAX),
    sector                     VARCHAR(50) NOT NULL,
    full_address               VARCHAR(255) NOT NULL,
    price_per_hour             DECIMAL(10,2) NOT NULL,
    operating_hours_start      TIME NOT NULL,
    operating_hours_end        TIME NOT NULL,
    cancellation_window_hours  INT NOT NULL DEFAULT 24,
    status                     VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','INACTIVE')),
    overall_rating             DECIMAL(3,2) NOT NULL DEFAULT 0,
    photos                     VARCHAR(MAX),
    FOREIGN KEY (host_id) REFERENCES users(user_id) ON DELETE CASCADE
);

CREATE TABLE venue_sports (
    venue_id   INT NOT NULL,
    sport_name VARCHAR(40) NOT NULL,
    PRIMARY KEY (venue_id, sport_name),
    FOREIGN KEY (venue_id) REFERENCES venues(venue_id) ON DELETE CASCADE
);

CREATE TABLE venue_amenities (
    venue_id     INT NOT NULL,
    amenity_name VARCHAR(60) NOT NULL,
    is_available BIT NOT NULL DEFAULT 1,
    PRIMARY KEY (venue_id, amenity_name),
    FOREIGN KEY (venue_id) REFERENCES venues(venue_id) ON DELETE CASCADE
);

CREATE TABLE time_slots (
    slot_id    INT IDENTITY(1,1) PRIMARY KEY,
    venue_id   INT NOT NULL,
    slot_date  DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time   TIME NOT NULL,
    status     VARCHAR(20) NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN','BOOKED','BLOCKED')),
    CONSTRAINT uniq_slot UNIQUE (venue_id, slot_date, start_time),
    FOREIGN KEY (venue_id) REFERENCES venues(venue_id) ON DELETE CASCADE
);

CREATE TABLE bookings (
    booking_id    INT IDENTITY(1,1) PRIMARY KEY,
    player_id     INT NOT NULL,
    venue_id      INT NOT NULL,
    slot_id       INT NOT NULL,
    booking_date  DATETIME NOT NULL,
    duration      INT NOT NULL,
    total_cost    DECIMAL(10,2) NOT NULL,
    status        VARCHAR(20) NOT NULL CHECK (status IN ('CONFIRMED','CANCELLED','COMPLETED')),
    payment_method VARCHAR(40) NOT NULL DEFAULT 'PAY_AT_VENUE',
    FOREIGN KEY (player_id) REFERENCES users(user_id) ON DELETE NO ACTION,
    FOREIGN KEY (venue_id)  REFERENCES venues(venue_id) ON DELETE NO ACTION,
    FOREIGN KEY (slot_id)   REFERENCES time_slots(slot_id) ON DELETE CASCADE
);

CREATE TABLE reviews (
    review_id    INT IDENTITY(1,1) PRIMARY KEY,
    booking_id   INT NOT NULL UNIQUE,
    venue_id     INT NOT NULL,
    player_id    INT NOT NULL,
    rating       INT NOT NULL,
    comment      VARCHAR(MAX),
    date_written DATETIME NOT NULL,
    is_verified  BIT NOT NULL DEFAULT 1,
    FOREIGN KEY (booking_id) REFERENCES bookings(booking_id) ON DELETE CASCADE,
    FOREIGN KEY (venue_id)   REFERENCES venues(venue_id) ON DELETE NO ACTION,
    FOREIGN KEY (player_id)  REFERENCES users(user_id) ON DELETE NO ACTION
);

CREATE TABLE notifications (
    notification_id INT IDENTITY(1,1) PRIMARY KEY,
    recipient_id    INT NOT NULL,
    recipient_role  VARCHAR(20) NOT NULL CHECK (recipient_role IN ('PLAYER','HOST','ADMIN')),
    message         VARCHAR(500) NOT NULL,
    sent_at         DATETIME NOT NULL,
    is_read         BIT NOT NULL DEFAULT 0,
    FOREIGN KEY (recipient_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Seed admin
INSERT INTO users(role,name,email,phone,password_hash,date_registered,admin_level)
VALUES ('ADMIN','Site Admin','admin@playbnb.pk','03000000000','admin123',CAST(GETDATE() AS DATE),1);
GO