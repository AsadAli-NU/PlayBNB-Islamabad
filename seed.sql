-- PlayBnB Islamabad - MS SQL Server Master Seed Data
-- Run AFTER schema.sql
-- All seeded user passwords are: password123

USE PlayBnB;
GO

-- Wipe any prior data safely by temporarily disabling constraints
EXEC sp_MSforeachtable "ALTER TABLE ? NOCHECK CONSTRAINT all";

DELETE FROM notifications;
DELETE FROM reviews;
DELETE FROM bookings;
DELETE FROM time_slots;
DELETE FROM venue_amenities;
DELETE FROM venue_sports;
DELETE FROM venues;
DELETE FROM users WHERE role <> 'ADMIN';

EXEC sp_MSforeachtable "ALTER TABLE ? WITH CHECK CHECK CONSTRAINT all";
GO

-- ============================================================
-- HELPER PROCEDURE: Ensures discrete 1-hour slots are generated
-- ============================================================
CREATE OR ALTER PROCEDURE book_demo (
    @p_player INT, 
    @p_venue INT,
    @p_offset_days INT,  
    @p_start TIME, 
    @p_dur INT,
    @p_status VARCHAR(20),
    @out_booking_id INT OUTPUT
)
AS
BEGIN
    DECLARE @v_first_slot_id INT;
    DECLARE @v_price DECIMAL(10,2);
    DECLARE @v_slot_status VARCHAR(20) = IIF(@p_status='CANCELLED', 'OPEN', 'BOOKED');
    DECLARE @p_date DATE = DATEADD(DAY, @p_offset_days, CAST(GETDATE() AS DATE));
    
    DECLARE @i INT = 0;
    DECLARE @current_start TIME;
    
    -- Loop to ensure multi-hour bookings create discrete 1-hour slots
    WHILE @i < @p_dur
    BEGIN
        SET @current_start = DATEADD(HOUR, @i, @p_start);
        
        INSERT INTO time_slots(venue_id, slot_date, start_time, end_time, status)
        VALUES (@p_venue, @p_date, @current_start, DATEADD(HOUR, 1, @current_start), @v_slot_status);
        
        IF @i = 0
            SET @v_first_slot_id = SCOPE_IDENTITY();
            
        SET @i = @i + 1;
    END
    
    SELECT @v_price = price_per_hour FROM venues WHERE venue_id = @p_venue;

    -- Bulletproof DateTime construction (no strings attached)
    DECLARE @booking_datetime DATETIME = DATETIMEFROMPARTS(
        YEAR(@p_date), MONTH(@p_date), DAY(@p_date), 
        DATEPART(HOUR, @p_start), DATEPART(MINUTE, @p_start), 0, 0
    );

    INSERT INTO bookings(player_id, venue_id, slot_id, booking_date, duration, total_cost, status, payment_method)
    VALUES (@p_player, @p_venue, @v_first_slot_id, @booking_datetime, @p_dur, @v_price * @p_dur, @p_status, 'PAY_AT_VENUE');
    
    SET @out_booking_id = SCOPE_IDENTITY();
END;
GO

-- ============================================================
-- MAIN BATCH EXECUTION
-- ============================================================
DECLARE @h1 INT, @h2 INT, @h3 INT, @h4 INT, @h5 INT;
DECLARE @p1 INT, @p2 INT, @p3 INT, @p4 INT, @p5 INT, @p6 INT, @p7 INT, @p8 INT, @p9 INT, @p10 INT;
DECLARE @v1 INT, @v2 INT, @v3 INT, @v4 INT, @v5 INT, @v6 INT, @v7 INT, @v8 INT, @v9 INT, @v10 INT, @v11 INT, @v12 INT, @v13 INT, @v14 INT;
DECLARE @now DATETIME = GETDATE();
DECLARE @new_bid INT;

-- ---------------- HOSTS ----------------
INSERT INTO users(role,name,email,phone,password_hash,date_registered,business_name) VALUES
('HOST','Ali Raza',         'ali.host@playbnb.pk',     '03001112221','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', DATEADD(DAY, -120, @now),'Futsal King Sports Arena'),
('HOST','Sara Khan',        'sara.host@playbnb.pk',    '03002223331','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', DATEADD(DAY, -90, @now), 'Padel Pro Bahria'),
('HOST','Imran Sheikh',     'imran.host@playbnb.pk',   '03003334441','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', DATEADD(DAY, -200, @now),'Capital Cricket Grounds'),
('HOST','Maryam Tariq',     'maryam.host@playbnb.pk',  '03004445551','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', DATEADD(DAY, -60, @now), 'Smash Badminton Hub'),
('HOST','Bilal Ahmed',      'bilal.host@playbnb.pk',   '03005556661','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', DATEADD(DAY, -150, @now),'Hoops Basketball Court');

-- ---------------- PLAYERS ----------------
INSERT INTO users(role,name,email,phone,password_hash,date_registered,preferred_sector) VALUES
('PLAYER','Ahmed Shah',     'ahmed@playbnb.pk',   '03101112221','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', DATEADD(DAY, -80, @now), 'F-7'),
('PLAYER','Fatima Noor',    'fatima@playbnb.pk',  '03102223331','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', DATEADD(DAY, -70, @now), 'F-8'),
('PLAYER','Hassan Ali',     'hassan@playbnb.pk',  '03103334441','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', DATEADD(DAY, -60, @now), 'Bahria Town'),
('PLAYER','Ayesha Malik',   'ayesha@playbnb.pk',  '03104445551','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', DATEADD(DAY, -50, @now), 'F-10'),
('PLAYER','Usman Tariq',    'usman@playbnb.pk',   '03105556661','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', DATEADD(DAY, -45, @now), 'DHA'),
('PLAYER','Zainab Hussain', 'zainab@playbnb.pk',  '03106667771','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', DATEADD(DAY, -30, @now), 'I-8'),
('PLAYER','Bilal Yousaf',   'byousaf@playbnb.pk', '03107778881','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', DATEADD(DAY, -20, @now), 'G-9'),
('PLAYER','Hira Sheikh',    'hira@playbnb.pk',    '03108889991','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', DATEADD(DAY, -15, @now), 'F-11'),
('PLAYER','Omar Khan',      'omar@playbnb.pk',    '03109990001','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', DATEADD(DAY, -10, @now), 'E-11'),
('PLAYER','Nida Riaz',      'nida@playbnb.pk',    '03100001112','ef92b778bafe771e89245b89ecbc08a44a4e166c06659911881f383d4473e94f', DATEADD(DAY, -7, @now),  'G-13');

SELECT @h1 = user_id FROM users WHERE email='ali.host@playbnb.pk';
SELECT @h2 = user_id FROM users WHERE email='sara.host@playbnb.pk';
SELECT @h3 = user_id FROM users WHERE email='imran.host@playbnb.pk';
SELECT @h4 = user_id FROM users WHERE email='maryam.host@playbnb.pk';
SELECT @h5 = user_id FROM users WHERE email='bilal.host@playbnb.pk';

SELECT @p1 = user_id FROM users WHERE email='ahmed@playbnb.pk';
SELECT @p2 = user_id FROM users WHERE email='fatima@playbnb.pk';
SELECT @p3 = user_id FROM users WHERE email='hassan@playbnb.pk';
SELECT @p4 = user_id FROM users WHERE email='ayesha@playbnb.pk';
SELECT @p5 = user_id FROM users WHERE email='usman@playbnb.pk';
SELECT @p6 = user_id FROM users WHERE email='zainab@playbnb.pk';
SELECT @p7 = user_id FROM users WHERE email='byousaf@playbnb.pk';
SELECT @p8 = user_id FROM users WHERE email='hira@playbnb.pk';
SELECT @p9 = user_id FROM users WHERE email='omar@playbnb.pk';
SELECT @p10 = user_id FROM users WHERE email='nida@playbnb.pk';

-- ---------------- VENUES ----------------
INSERT INTO venues(host_id,venue_name,description,sector,full_address,price_per_hour,operating_hours_start,operating_hours_end,cancellation_window_hours,status,overall_rating)
VALUES (@h1,'Futsal King F-7','Premium 5-a-side futsal arena with FIFA-approved turf, floodlights, and changing rooms.','F-7','Plot 12, F-7 Markaz, Islamabad',2500.00,'06:00:00','23:00:00',24,'ACTIVE',0);
SET @v1 = SCOPE_IDENTITY();

INSERT INTO venues(host_id,venue_name,description,sector,full_address,price_per_hour,operating_hours_start,operating_hours_end,cancellation_window_hours,status,overall_rating)
VALUES (@h1,'Futsal King F-10','Modern indoor futsal court, AC throughout, ideal for evening tournaments.','F-10','Street 14, F-10/3, Islamabad',3000.00,'07:00:00','23:30:00',24,'ACTIVE',0);
SET @v2 = SCOPE_IDENTITY();

INSERT INTO venues(host_id,venue_name,description,sector,full_address,price_per_hour,operating_hours_start,operating_hours_end,cancellation_window_hours,status,overall_rating)
VALUES (@h1,'Futsal King DHA','Premium outdoor turf in DHA Phase 2, two pitches available.','DHA','DHA Phase 2 Sector A, Islamabad',2800.00,'06:00:00','23:00:00',24,'ACTIVE',0);
SET @v3 = SCOPE_IDENTITY();

INSERT INTO venues(host_id,venue_name,description,sector,full_address,price_per_hour,operating_hours_start,operating_hours_end,cancellation_window_hours,status,overall_rating)
VALUES (@h2,'Padel Pro Bahria','International-standard glass padel courts, on-site coach, racquet rentals.','Bahria Town','Civic Center, Bahria Phase 4, Islamabad',3500.00,'07:00:00','23:00:00',12,'ACTIVE',0);
SET @v4 = SCOPE_IDENTITY();

INSERT INTO venues(host_id,venue_name,description,sector,full_address,price_per_hour,operating_hours_start,operating_hours_end,cancellation_window_hours,status,overall_rating)
VALUES (@h2,'Padel Pro F-11','Two outdoor padel courts with night lights and seating.','F-11','F-11 Markaz, Islamabad',3200.00,'06:30:00','22:30:00',24,'ACTIVE',0);
SET @v5 = SCOPE_IDENTITY();

INSERT INTO venues(host_id,venue_name,description,sector,full_address,price_per_hour,operating_hours_start,operating_hours_end,cancellation_window_hours,status,overall_rating)
VALUES (@h3,'Capital Cricket I-8','Full-size cricket ground, turf wicket, pavilion seating for 50.','I-8','I-8/3 Cricket Complex, Islamabad',5000.00,'05:30:00','19:00:00',48,'ACTIVE',0);
SET @v6 = SCOPE_IDENTITY();

INSERT INTO venues(host_id,venue_name,description,sector,full_address,price_per_hour,operating_hours_start,operating_hours_end,cancellation_window_hours,status,overall_rating)
VALUES (@h3,'Capital Cricket G-9','Tape-ball ground with concrete pitch, ideal for friendly matches.','G-9','G-9/4 Sports Ground, Islamabad',2200.00,'06:00:00','21:00:00',24,'ACTIVE',0);
SET @v7 = SCOPE_IDENTITY();

INSERT INTO venues(host_id,venue_name,description,sector,full_address,price_per_hour,operating_hours_start,operating_hours_end,cancellation_window_hours,status,overall_rating)
VALUES (@h3,'Capital Multi-Sport E-11','Multi-purpose ground supporting cricket and futsal.','E-11','E-11/2 Main Boulevard, Islamabad',3000.00,'06:00:00','22:00:00',24,'ACTIVE',0);
SET @v8 = SCOPE_IDENTITY();

INSERT INTO venues(host_id,venue_name,description,sector,full_address,price_per_hour,operating_hours_start,operating_hours_end,cancellation_window_hours,status,overall_rating)
VALUES (@h4,'Smash Badminton F-8','Indoor wooden-floor courts (4), AC, racquets and shuttles available.','F-8','F-8 Markaz, Islamabad',1500.00,'06:00:00','23:00:00',12,'ACTIVE',0);
SET @v9 = SCOPE_IDENTITY();

INSERT INTO venues(host_id,venue_name,description,sector,full_address,price_per_hour,operating_hours_start,operating_hours_end,cancellation_window_hours,status,overall_rating)
VALUES (@h4,'Smash Badminton G-13','Six PVC mat courts with tournament-grade lighting.','G-13','G-13/1, Islamabad',1800.00,'07:00:00','22:30:00',24,'ACTIVE',0);
SET @v10 = SCOPE_IDENTITY();

INSERT INTO venues(host_id,venue_name,description,sector,full_address,price_per_hour,operating_hours_start,operating_hours_end,cancellation_window_hours,status,overall_rating)
VALUES (@h4,'Smash Tennis F-6','Two clay tennis courts, coaching available.','F-6','F-6/2 Club Road, Islamabad',2500.00,'06:00:00','21:00:00',24,'ACTIVE',0);
SET @v11 = SCOPE_IDENTITY();

INSERT INTO venues(host_id,venue_name,description,sector,full_address,price_per_hour,operating_hours_start,operating_hours_end,cancellation_window_hours,status,overall_rating)
VALUES (@h5,'Hoops Basketball I-10','Outdoor full court, FIBA-spec hoops, night lights.','I-10','I-10/4, Islamabad',2000.00,'06:00:00','23:00:00',24,'ACTIVE',0);
SET @v12 = SCOPE_IDENTITY();

INSERT INTO venues(host_id,venue_name,description,sector,full_address,price_per_hour,operating_hours_start,operating_hours_end,cancellation_window_hours,status,overall_rating)
VALUES (@h5,'Hoops Basketball Bahria','Indoor wooden floor half court with electronic scoreboard.','Bahria Town','Bahria Town Phase 7, Islamabad',2400.00,'08:00:00','23:00:00',24,'ACTIVE',0);
SET @v13 = SCOPE_IDENTITY();

INSERT INTO venues(host_id,venue_name,description,sector,full_address,price_per_hour,operating_hours_start,operating_hours_end,cancellation_window_hours,status,overall_rating)
VALUES (@h5,'Hoops Multi-Court F-7','Combined basketball + futsal arena with cafe.','F-7','F-7/1 Service Road, Islamabad',3200.00,'06:00:00','23:30:00',24,'INACTIVE',0);
SET @v14 = SCOPE_IDENTITY();

-- ---------------- VENUE SPORTS ----------------
INSERT INTO venue_sports(venue_id,sport_name) VALUES
(@v1,'FUTSAL'),(@v2,'FUTSAL'),(@v3,'FUTSAL'),(@v4,'PADEL'),(@v5,'PADEL'),
(@v6,'CRICKET'),(@v7,'CRICKET'),(@v8,'CRICKET'),(@v8,'FUTSAL'),(@v9,'BADMINTON'),
(@v10,'BADMINTON'),(@v11,'TENNIS'),(@v12,'BASKETBALL'),(@v13,'BASKETBALL'),
(@v14,'BASKETBALL'),(@v14,'FUTSAL');

-- ---------------- VENUE AMENITIES ----------------
INSERT INTO venue_amenities(venue_id,amenity_name,is_available) VALUES
(@v1,'Parking',1),(@v1,'Changing Rooms',1),(@v1,'Lights',1),(@v1,'Washroom',1),(@v1,'Cafeteria',1),(@v1,'First Aid',1),
(@v2,'Parking',1),(@v2,'Changing Rooms',1),(@v2,'Lights',1),(@v2,'Washroom',1),(@v2,'Cafeteria',1),
(@v3,'Parking',1),(@v3,'Changing Rooms',1),(@v3,'Lights',1),(@v3,'Washroom',1),(@v3,'First Aid',1),
(@v4,'Parking',1),(@v4,'Changing Rooms',1),(@v4,'Lights',1),(@v4,'Washroom',1),(@v4,'Cafeteria',1),(@v4,'First Aid',1),
(@v5,'Parking',1),(@v5,'Lights',1),(@v5,'Washroom',1),
(@v6,'Parking',1),(@v6,'Changing Rooms',1),(@v6,'Washroom',1),(@v6,'First Aid',1),
(@v7,'Parking',1),(@v7,'Washroom',1),(@v7,'Lights',1),
(@v8,'Parking',1),(@v8,'Washroom',1),(@v8,'Lights',1),(@v8,'Changing Rooms',1),
(@v9,'Parking',1),(@v9,'Changing Rooms',1),(@v9,'Washroom',1),(@v9,'Cafeteria',1),(@v9,'First Aid',1),
(@v10,'Parking',1),(@v10,'Washroom',1),(@v10,'Lights',1),
(@v11,'Parking',1),(@v11,'Lights',1),(@v11,'Washroom',1),(@v11,'Changing Rooms',1),
(@v12,'Parking',1),(@v12,'Lights',1),(@v12,'Washroom',1),
(@v13,'Parking',1),(@v13,'Changing Rooms',1),(@v13,'Lights',1),(@v13,'Washroom',1),(@v13,'Cafeteria',1),
(@v14,'Parking',1),(@v14,'Lights',1),(@v14,'Cafeteria',1),(@v14,'Washroom',1);


-- ---------------- STANDARD BOOKINGS ----------------
EXEC book_demo @p1, @v1, -14, '18:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
EXEC book_demo @p2, @v1, -10, '20:00:00', 2, 'COMPLETED', @new_bid OUTPUT;
EXEC book_demo @p3, @v4, -12, '17:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
EXEC book_demo @p4, @v4, -8,  '19:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
EXEC book_demo @p5, @v6, -20, '06:00:00', 3, 'COMPLETED', @new_bid OUTPUT;
EXEC book_demo @p6, @v9, -5,  '18:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
EXEC book_demo @p7, @v9, -9,  '20:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
EXEC book_demo @p8, @v12,-6,  '19:00:00', 2, 'COMPLETED', @new_bid OUTPUT;
EXEC book_demo @p9, @v11,-4,  '07:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
EXEC book_demo @p10,@v2, -11, '21:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
EXEC book_demo @p1, @v6, -25, '06:00:00', 4, 'COMPLETED', @new_bid OUTPUT;
EXEC book_demo @p2, @v10,-3,  '17:00:00', 1, 'COMPLETED', @new_bid OUTPUT;

EXEC book_demo @p1, @v2,  2, '20:00:00', 1, 'CONFIRMED', @new_bid OUTPUT;
EXEC book_demo @p3, @v5,  3, '18:00:00', 1, 'CONFIRMED', @new_bid OUTPUT;
EXEC book_demo @p4, @v7,  5, '07:00:00', 2, 'CONFIRMED', @new_bid OUTPUT;
EXEC book_demo @p5, @v9,  1, '19:00:00', 1, 'CONFIRMED', @new_bid OUTPUT;
EXEC book_demo @p6, @v12, 4, '20:00:00', 1, 'CONFIRMED', @new_bid OUTPUT;
EXEC book_demo @p7, @v3,  6, '21:00:00', 1, 'CONFIRMED', @new_bid OUTPUT;
EXEC book_demo @p8, @v13, 7, '18:00:00', 2, 'CONFIRMED', @new_bid OUTPUT;
EXEC book_demo @p9, @v8,  2, '17:00:00', 2, 'CONFIRMED', @new_bid OUTPUT;

EXEC book_demo @p2, @v3,  10,'19:00:00', 1, 'CANCELLED', @new_bid OUTPUT;
EXEC book_demo @p10,@v5,  8, '20:00:00', 1, 'CANCELLED', @new_bid OUTPUT;


-- ---------------- REVIEWS & SYNTHETIC BOOKINGS ----------------
-- VENUE 1
EXEC book_demo @p1, @v1, -30, '18:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v1,@p1,5,'Premium FIFA-approved turf. Best futsal in Islamabad, lights are excellent!',DATEADD(DAY,-29,@now),1);

EXEC book_demo @p2, @v1, -25, '20:00:00', 2, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v1,@p2,4,'Great arena, changing rooms are clean. Good value for money.',DATEADD(DAY,-24,@now),1);

EXEC book_demo @p3, @v1, -18, '17:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v1,@p3,5,'Pitch plays perfectly. Already booked again for next week!',DATEADD(DAY,-17,@now),1);

-- VENUE 2
EXEC book_demo @p4, @v2, -28, '21:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v2,@p4,4,'Modern indoor futsal, AC is a lifesaver in summer. Very clean.',DATEADD(DAY,-27,@now),1);

EXEC book_demo @p5, @v2, -15, '19:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v2,@p5,5,'Indoor futsal at its finest! Well lit and super clean facility.',DATEADD(DAY,-14,@now),1);

EXEC book_demo @p6, @v2, -8, '20:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v2,@p6,4,'Good location in F-10, court quality is top notch.',DATEADD(DAY,-7,@now),1);

-- VENUE 3
EXEC book_demo @p7, @v3, -22, '18:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v3,@p7,4,'Two outdoor pitches available, no waiting. Turf is in great shape.',DATEADD(DAY,-21,@now),1);

EXEC book_demo @p8, @v3, -10, '20:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v3,@p8,3,'Good value for DHA area. Lights could be a bit brighter at night.',DATEADD(DAY,-9,@now),1);

-- VENUE 4
EXEC book_demo @p9, @v4, -35, '17:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v4,@p9,5,'World-class glass padel courts. The on-site coach is exceptional!',DATEADD(DAY,-34,@now),1);

EXEC book_demo @p10, @v4, -20, '19:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v4,@p10,5,'Best padel experience I have had in Pakistan. Courts are spotless.',DATEADD(DAY,-19,@now),1);

EXEC book_demo @p1, @v4, -5, '20:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v4,@p1,4,'Racquet rentals available, great for beginners. Highly recommended.',DATEADD(DAY,-4,@now),1);

-- VENUE 5
EXEC book_demo @p2, @v5, -19, '18:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v5,@p2,4,'Night lights work perfectly. Outdoor padel under the stars is amazing!',DATEADD(DAY,-18,@now),1);

EXEC book_demo @p4, @v5, -7, '20:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v5,@p4,4,'Great seating for spectators, courts are well maintained.',DATEADD(DAY,-6,@now),1);

-- VENUE 6
EXEC book_demo @p3, @v6, -40, '06:00:00', 3, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v6,@p3,5,'Best cricket ground in Islamabad. Turf wicket is world-class quality!',DATEADD(DAY,-39,@now),1);

EXEC book_demo @p5, @v6, -33, '07:00:00', 3, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v6,@p5,5,'Pavilion seating made our match feel like a professional event!',DATEADD(DAY,-32,@now),1);

EXEC book_demo @p7, @v6, -14, '08:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v6,@p7,4,'Well-organised ground, pitch plays true. Highly recommended for serious cricket.',DATEADD(DAY,-13,@now),1);

-- VENUE 7
EXEC book_demo @p6, @v7, -27, '06:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v7,@p6,4,'Tape-ball ground is perfect for friendly matches. Fair price.',DATEADD(DAY,-26,@now),1);

EXEC book_demo @p8, @v7, -12, '08:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v7,@p8,4,'Concrete pitch is solid. Lights keep going till 21:00, great for evening.',DATEADD(DAY,-11,@now),1);

EXEC book_demo @p10, @v7, -3, '07:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v7,@p10,5,'Budget-friendly and great for casual weekend cricket. Love it!',DATEADD(DAY,-2,@now),1);

-- VENUE 8
EXEC book_demo @p9, @v8, -24, '17:00:00', 2, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v8,@p9,4,'Multi-sport ground is very versatile. Played both cricket and futsal in one session.',DATEADD(DAY,-23,@now),1);

EXEC book_demo @p1, @v8, -9, '18:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v8,@p1,3,'Good facility but lighting in the futsal section needs an upgrade.',DATEADD(DAY,-8,@now),1);

-- VENUE 9
EXEC book_demo @p2, @v9, -21, '18:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v9,@p2,5,'Indoor wooden courts are superb. AC kept it cool throughout the game.',DATEADD(DAY,-20,@now),1);

EXEC book_demo @p4, @v9, -13, '20:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v9,@p4,5,'Shuttles and racquets provided. Staff is very friendly and helpful.',DATEADD(DAY,-12,@now),1);

EXEC book_demo @p6, @v9, -4, '19:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v9,@p6,4,'Four courts available, never had to queue. Booking was very smooth.',DATEADD(DAY,-3,@now),1);

-- VENUE 10
EXEC book_demo @p3, @v10, -29, '17:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v10,@p3,4,'PVC mat courts with tournament-grade lighting. Great for serious play.',DATEADD(DAY,-28,@now),1);

EXEC book_demo @p5, @v10, -11, '20:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v10,@p5,5,'Six courts means you never wait. Excellent value for the price.',DATEADD(DAY,-10,@now),1);

EXEC book_demo @p8, @v10, -2, '18:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v10,@p8,5,'Clean, professional setup. Will be my regular badminton spot.',DATEADD(DAY,-1,@now),1);

-- VENUE 11
EXEC book_demo @p7, @v11, -26, '07:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v11,@p7,5,'Clay surface is perfect for long rallies. Coaching helped me improve a lot!',DATEADD(DAY,-25,@now),1);

EXEC book_demo @p9, @v11, -6, '08:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v11,@p9,4,'Two good clay courts, great lighting. Affordable for Islamabad tennis.',DATEADD(DAY,-5,@now),1);

-- VENUE 12
EXEC book_demo @p1, @v12, -32, '19:00:00', 2, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v12,@p1,5,'FIBA-spec hoops under night lights - felt like a real league match!',DATEADD(DAY,-31,@now),1);

EXEC book_demo @p3, @v12, -16, '20:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v12,@p3,4,'Full outdoor court, well maintained. Great for weekend pick-up games.',DATEADD(DAY,-15,@now),1);

EXEC book_demo @p6, @v12, -4, '18:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v12,@p6,5,'I love this court! Night lights are bright and the hoops are regulation height.',DATEADD(DAY,-3,@now),1);

-- VENUE 13
EXEC book_demo @p10, @v13, -23, '18:00:00', 2, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v13,@p10,4,'Indoor wooden floor and electronic scoreboard made the match feel so professional.',DATEADD(DAY,-22,@now),1);

EXEC book_demo @p2, @v13, -5, '19:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v13,@p2,5,'Scoreboard and AC - perfect for serious tournament-style play in Bahria.',DATEADD(DAY,-4,@now),1);

-- VENUE 14
EXEC book_demo @p3, @v14, -31, '20:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v14,@p3,4,'Basketball plus futsal combo is brilliant. Cafe on site is a great bonus.',DATEADD(DAY,-30,@now),1);

EXEC book_demo @p9, @v14, -6, '21:00:00', 1, 'COMPLETED', @new_bid OUTPUT;
INSERT INTO reviews(booking_id,venue_id,player_id,rating,comment,date_written,is_verified)
VALUES(@new_bid,@v14,@p9,4,'Huge well-lit arena, the cafe made the after-game session even better.',DATEADD(DAY,-5,@now),1);

-- Update all aggregate ratings
UPDATE v
SET overall_rating = ROUND(ISNULL(r.avg_rating, 0), 2)
FROM venues v
LEFT JOIN (
    SELECT venue_id, AVG(CAST(rating AS DECIMAL(5,2))) AS avg_rating
    FROM reviews
    GROUP BY venue_id
) r ON r.venue_id = v.venue_id;

-- ---------------- NOTIFICATIONS ----------------
-- Standard Notifications
INSERT INTO notifications(recipient_id, recipient_role, message, sent_at, is_read)
SELECT b.player_id, 'PLAYER',
       CONCAT('Booking confirmed at ', v.venue_name, ' on ', CAST(b.booking_date AS VARCHAR)),
       b.booking_date, 1
FROM bookings b JOIN venues v ON b.venue_id=v.venue_id
WHERE b.status IN ('CONFIRMED','COMPLETED');

INSERT INTO notifications(recipient_id, recipient_role, message, sent_at, is_read)
SELECT v.host_id, 'HOST',
       CONCAT('New booking received for ', v.venue_name, ' on ', CAST(b.booking_date AS VARCHAR)),
       b.booking_date, 0
FROM bookings b JOIN venues v ON b.venue_id=v.venue_id
WHERE b.status IN ('CONFIRMED','COMPLETED');

-- Admin Notifications (Showing names as requested)
DECLARE @admin_id INT;
SELECT TOP 1 @admin_id = user_id FROM users WHERE role = 'ADMIN';

IF @admin_id IS NOT NULL
BEGIN
    INSERT INTO notifications(recipient_id, recipient_role, message, sent_at, is_read)
    SELECT @admin_id, 'ADMIN',
           CONCAT('New venue added: ', v.venue_name, ' by host ', u.name),
           DATEADD(DAY, -1, @now), 0
    FROM venues v JOIN users u ON v.host_id = u.user_id;
    
    INSERT INTO notifications(recipient_id, recipient_role, message, sent_at, is_read)
    SELECT @admin_id, 'ADMIN',
           CONCAT('New booking #', b.booking_id, ' at ', v.venue_name, ' by player ', u.name),
           b.booking_date, 0
    FROM bookings b 
    JOIN venues v ON b.venue_id = v.venue_id
    JOIN users u ON b.player_id = u.user_id
    WHERE b.status IN ('CONFIRMED','COMPLETED');
END
GO

-- ---------------- SUMMARY ----------------
SELECT 'users'         AS table_name, COUNT(*) AS rows_seeded FROM users
UNION ALL SELECT 'venues',        COUNT(*) FROM venues
UNION ALL SELECT 'venue_sports',  COUNT(*) FROM venue_sports
UNION ALL SELECT 'amenities',     COUNT(*) FROM venue_amenities
UNION ALL SELECT 'time_slots',    COUNT(*) FROM time_slots
UNION ALL SELECT 'bookings',      COUNT(*) FROM bookings
UNION ALL SELECT 'reviews',       COUNT(*) FROM reviews
UNION ALL SELECT 'notifications', COUNT(*) FROM notifications;
GO

-- Clean up helper procedure
DROP PROCEDURE IF EXISTS book_demo;
GO