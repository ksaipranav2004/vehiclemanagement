-- Fresh database setup (MySQL 8.0.16+). For the previous version, run migrate_existing_database.sql instead.
-- Creates the schema without deleting records; does not change an existing table structure.
CREATE DATABASE IF NOT EXISTS vehicle_db CHARACTER SET utf8mb4;
USE vehicle_db;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL,
    username VARCHAR(30) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    role ENUM('ADMIN', 'USER') NOT NULL DEFAULT 'USER'
);

CREATE TABLE IF NOT EXISTS vehicles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NULL,
    vehicle_number VARCHAR(20) NOT NULL UNIQUE,
    brand VARCHAR(60) NOT NULL,
    model VARCHAR(60) NOT NULL,
    type VARCHAR(20) NOT NULL,
    registration_date DATE NULL,
    registration_time TIME NULL,
    status ENUM('Pending', 'Approved', 'Rejected', 'Completed') NOT NULL DEFAULT 'Pending',
    legacy_registration_date DATE NULL,
    INDEX idx_vehicles_user_id (user_id),
    CONSTRAINT fk_vehicles_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT chk_vehicle_schedule CHECK (
        (status IN ('Approved', 'Completed') AND registration_date IS NOT NULL AND registration_time IS NOT NULL)
        OR (status IN ('Pending', 'Rejected') AND registration_date IS NULL AND registration_time IS NULL)
    )
);

-- Demo credentials (local coursework only):
-- admin / Admin@123
-- user  / User@123
-- Passwords are stored as salted PBKDF2 hashes; existing accounts are not changed.
INSERT INTO users (name, username, password_hash, role) VALUES
    ('Administrator', 'admin', '+O+JD/RbuQHFQaSEFwYm1w==:Hp45hpVtq0XXY+a6EJGf7rFMrLLdVwScOOnpnXn5kt8=', 'ADMIN'),
    ('Demo User', 'user', 'zILfdhBvZ0ETqTzpbxKPLg==:v40Av/BAp6kgVo651W6/hXljokvBJISWu88qrqKG9X0=', 'USER')
ON DUPLICATE KEY UPDATE id = id;

-- Check the tables:
SELECT * FROM vehicles;
SELECT id, name, username, role FROM users;
