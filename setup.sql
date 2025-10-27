CREATE DATABASE IF NOT EXISTS smart_complaints;
USE smart_complaints;
CREATE TABLE IF NOT EXISTS complaints (
    id INT AUTO_INCREMENT PRIMARY KEY,
    tracking_id VARCHAR(50),
    category VARCHAR(100),
    details TEXT,
    status VARCHAR(50)
);
