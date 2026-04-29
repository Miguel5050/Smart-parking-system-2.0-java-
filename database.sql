CREATE DATABASE IF NOT EXISTS smart_parking;
USE smart_parking;

CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(50) NOT NULL,
    role ENUM('Admin', 'Customer') NOT NULL
);

CREATE TABLE IF NOT EXISTS vehicles (
    id INT AUTO_INCREMENT PRIMARY KEY,
    license_plate VARCHAR(20) NOT NULL UNIQUE,
    owner_id INT NOT NULL,
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS parking_spots (
    id INT AUTO_INCREMENT PRIMARY KEY,
    spot_number VARCHAR(10) NOT NULL UNIQUE,
    status ENUM('Available', 'Occupied') DEFAULT 'Available'
);

CREATE TABLE IF NOT EXISTS parking_transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id INT NOT NULL,
    spot_id INT NOT NULL,
    entry_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    exit_time DATETIME NULL,
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE CASCADE,
    FOREIGN KEY (spot_id) REFERENCES parking_spots(id) ON DELETE CASCADE
);

-- Insert a default admin and customer for testing
INSERT IGNORE INTO users (username, password, role) VALUES ('admin', 'admin', 'Admin');
INSERT IGNORE INTO users (username, password, role) VALUES ('customer1', 'pass123', 'Customer');

-- Insert some default spots
INSERT IGNORE INTO parking_spots (spot_number, status) VALUES ('A1', 'Available');
INSERT IGNORE INTO parking_spots (spot_number, status) VALUES ('A2', 'Available');
INSERT IGNORE INTO parking_spots (spot_number, status) VALUES ('B1', 'Available');
