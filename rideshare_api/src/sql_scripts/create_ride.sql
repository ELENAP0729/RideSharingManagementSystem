CREATE TABLE app.rides (
                           id BIGSERIAL PRIMARY KEY,
                           rider_email VARCHAR(255) NOT NULL,
                           driver_email VARCHAR(255),
                           pickup_location CHAR(4) NOT NULL,
                           dropoff_location CHAR(4) NOT NULL,
                           fare DECIMAL(10,2),
                           ride_status INT NOT NULL,
                           requested_date DATE NOT NULL DEFAULT CURRENT_DATE,
                           requested_time TIME NOT NULL DEFAULT CURRENT_TIME,
                           day_of_week VARCHAR(20) NOT NULL
);
INSERT INTO app.rides
(rider_email, driver_email, pickup_location, dropoff_location, fare, ride_status, requested_date, requested_time, day_of_week)
VALUES
    ('alice@example.com', 'bob@example.com', '2000', '3000', 35.50, 1, '2025-09-23', TIME '03:00:00', 'TUESDAY'),
    ('charlie@example.com', 'dan@example.com', '3000', '4000', 78.20, 2, '2025-09-23', TIME '07:45:00', 'TUESDAY'),
    ('eve@example.com', NULL, '4000', '2000', 52.75, 0, '2025-09-23', TIME '08:15:00', 'TUESDAY'),
    ('frank@example.com', 'grace@example.com', '5000', '6000', 120.00, 3, '2025-09-24', TIME '14:30:00', 'WEDNESDAY'),
    ('henry@example.com', 'irene@example.com', '6000', '2000', 45.90, 1, '2025-09-24', TIME '09:00:00', 'WEDNESDAY'),
    ('jane@example.com', NULL, '2000', '4000', 63.40, 0, '2025-09-25', TIME '17:45:00', 'THURSDAY'),
    ('kate@example.com', 'leo@example.com', '3000', '5000', 88.10, 1, '2025-09-25', TIME '06:20:00', 'THURSDAY'),
    ('mike@example.com', 'nina@example.com', '5000', '6000', 134.80, 2, '2025-09-26', TIME '11:15:00', 'FRIDAY'),
    ('oliver@example.com', 'paula@example.com', '2000', '3000', 47.25, 1, '2025-09-26', TIME '08:50:00', 'FRIDAY'),
    ('quinn@example.com', 'rachel@example.com', '4000', '5000', 120.35, 3, '2025-09-27', TIME '19:05:00', 'SATURDAY');