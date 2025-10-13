-- Create DB (run in MySQL)
CREATE DATABASE IF NOT EXISTS shopapp;
USE shopapp;

-- Roles
CREATE TABLE IF NOT EXISTS role (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(255) UNIQUE NOT NULL
);

-- Users table will be created by JPA, but you may create sample roles:
INSERT INTO role (name) VALUES ('ROLE_USER'), ('ROLE_ADMIN') ON DUPLICATE KEY UPDATE name=name;
