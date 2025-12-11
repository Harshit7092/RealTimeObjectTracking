CREATE DATABASE IF NOT EXISTS tracking_db;
USE tracking_db;

CREATE TABLE IF NOT EXISTS detection_session (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_name VARCHAR(100) NOT NULL,
    start_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    end_time TIMESTAMP NULL
);

CREATE TABLE IF NOT EXISTS detected_object (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id BIGINT NOT NULL,
    object_label VARCHAR(100),
    confidence DOUBLE,
    x INT,
    y INT,
    width INT,
    height INT,
    detected_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (session_id) REFERENCES detection_session(id)
);
