-- Flight Booking System - MySQL Database Setup Script
-- This script creates the database and provides useful queries

-- Create database
CREATE DATABASE IF NOT EXISTS flight_booking;
USE flight_booking;

-- The following tables are automatically created by Hibernate
-- But here's the schema for reference:

-- CREATE TABLE flights (
--     id BIGINT AUTO_INCREMENT PRIMARY KEY,
--     flight_number VARCHAR(50) UNIQUE NOT NULL,
--     departure_time DATETIME NOT NULL,
--     available_seats INT NOT NULL
-- );

-- CREATE TABLE tickets (
--     id BIGINT AUTO_INCREMENT PRIMARY KEY,
--     passenger_name VARCHAR(255) NOT NULL,
--     flight_id BIGINT NOT NULL,
--     status VARCHAR(20) NOT NULL,
--     FOREIGN KEY (flight_id) REFERENCES flights(id)
-- );

-- CREATE TABLE error_logs (
--     id BIGINT AUTO_INCREMENT PRIMARY KEY,
--     timestamp DATETIME NOT NULL,
--     method_name VARCHAR(255) NOT NULL,
--     exception_message LONGTEXT NOT NULL
-- );

-- Useful Queries

-- 1. View all flights
SELECT id, flight_number, departure_time, available_seats 
FROM flights 
ORDER BY departure_time;

-- 2. View all tickets
SELECT t.id, t.passenger_name, f.flight_number, t.status, t.flight_id
FROM tickets t
JOIN flights f ON t.flight_id = f.id
ORDER BY t.id DESC;

-- 3. View error logs (most recent first)
SELECT id, timestamp, method_name, exception_message
FROM error_logs
ORDER BY timestamp DESC;

-- 4. Count tickets by status
SELECT status, COUNT(*) as count
FROM tickets
GROUP BY status;

-- 5. Count errors by method
SELECT method_name, COUNT(*) as error_count
FROM error_logs
GROUP BY method_name
ORDER BY error_count DESC;

-- 6. Find all errors from the last hour
SELECT id, timestamp, method_name, exception_message
FROM error_logs
WHERE timestamp >= DATE_SUB(NOW(), INTERVAL 1 HOUR)
ORDER BY timestamp DESC;

-- 7. View flight capacity utilization
SELECT 
    f.id,
    f.flight_number,
    f.departure_time,
    f.available_seats,
    COUNT(t.id) as booked_tickets,
    100 - f.available_seats as total_booked
FROM flights f
LEFT JOIN tickets t ON f.id = t.flight_id AND t.status = 'BOOKED'
GROUP BY f.id, f.flight_number, f.departure_time, f.available_seats;

-- 8. Find flights that are fully booked
SELECT f.id, f.flight_number, f.departure_time
FROM flights f
WHERE f.available_seats <= 0;

-- 9. View passengers who had booking errors
SELECT DISTINCT 
    t.passenger_name,
    el.timestamp,
    el.exception_message
FROM tickets t
JOIN error_logs el ON el.method_name IN ('bookTicket', 'cancelTicket')
ORDER BY el.timestamp DESC;

-- 10. Delete old error logs (older than 30 days)
-- DELETE FROM error_logs WHERE timestamp < DATE_SUB(NOW(), INTERVAL 30 DAY);
