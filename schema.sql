CREATE DATABASE IF NOT EXISTS civicconnect;
USE civicconnect;

CREATE TABLE users (
    user_id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    email      VARCHAR(150) NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    phone      VARCHAR(15),
    role       ENUM('CITIZEN','ADMIN') NOT NULL DEFAULT 'CITIZEN',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE categories (
    category_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(80) NOT NULL UNIQUE
);

INSERT INTO categories (name) VALUES
('Road'), ('Water Supply'), ('Street Light'),
('Waste Management'), ('Drainage'), ('Other');

CREATE TABLE complaints (
    complaint_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tracking_id  VARCHAR(20) NOT NULL UNIQUE,
    user_id      BIGINT NOT NULL,
    category_id  BIGINT NOT NULL,
    title        VARCHAR(150) NOT NULL,
    description  TEXT NOT NULL,
    location     VARCHAR(255) NOT NULL,
    priority     ENUM('LOW','MEDIUM','HIGH') NOT NULL DEFAULT 'MEDIUM',
    status       ENUM('OPEN','IN_PROGRESS','RESOLVED','REJECTED')
                 NOT NULL DEFAULT 'OPEN',
    created_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at  TIMESTAMP NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (category_id) REFERENCES categories(category_id),
    INDEX idx_status (status),
    INDEX idx_category (category_id)
);

CREATE TABLE complaint_updates (
    update_id    BIGINT AUTO_INCREMENT PRIMARY KEY,
    complaint_id BIGINT NOT NULL,
    status       VARCHAR(30) NOT NULL,
    remarks      VARCHAR(500),
    updated_at   TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (complaint_id) REFERENCES complaints(complaint_id)
);
