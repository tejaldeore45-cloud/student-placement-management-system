-- Student Placement Management System
-- Developed by Tejal Deore
-- Database Setup Script
-- MySQL 8.0 or later

CREATE DATABASE IF NOT EXISTS placement_management
CHARACTER SET utf8mb4
COLLATE utf8mb4_0900_ai_ci;

USE placement_management;

-- 1. Students Table

CREATE TABLE IF NOT EXISTS students (
    student_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL,
    password VARCHAR(100) NOT NULL,
    phone VARCHAR(15) DEFAULT NULL,
    department VARCHAR(50) DEFAULT NULL,
    cgpa DECIMAL(4,2) DEFAULT NULL,
    PRIMARY KEY (student_id),
    UNIQUE KEY email (email)
) ENGINE=InnoDB;

-- 2. Admin Table

CREATE TABLE IF NOT EXISTS admin (
    admin_id INT NOT NULL AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL,
    password VARCHAR(100) NOT NULL,
    PRIMARY KEY (admin_id),
    UNIQUE KEY username (username)
) ENGINE=InnoDB;

-- 3. Companies Table

CREATE TABLE IF NOT EXISTS companies (
    company_id INT NOT NULL AUTO_INCREMENT,
    company_name VARCHAR(100) NOT NULL,
    location VARCHAR(100) DEFAULT NULL,
    PRIMARY KEY (company_id)
) ENGINE=InnoDB;

-- 4. Jobs Table

CREATE TABLE IF NOT EXISTS jobs (
    job_id INT NOT NULL AUTO_INCREMENT,
    company_id INT DEFAULT NULL,
    job_role VARCHAR(100) DEFAULT NULL,
    `package` DECIMAL(10,2) DEFAULT NULL,
    eligibility_cgpa DECIMAL(4,2) DEFAULT NULL,
    PRIMARY KEY (job_id),
    KEY company_id (company_id),
    CONSTRAINT jobs_ibfk_1
        FOREIGN KEY (company_id)
        REFERENCES companies(company_id)
) ENGINE=InnoDB;

-- 5. Applications Table

CREATE TABLE IF NOT EXISTS applications (
    application_id INT NOT NULL AUTO_INCREMENT,
    student_id INT DEFAULT NULL,
    job_id INT DEFAULT NULL,
    status VARCHAR(30) DEFAULT 'Pending',
    PRIMARY KEY (application_id),
    UNIQUE KEY unique_application (student_id, job_id),
    KEY job_id (job_id),
    CONSTRAINT applications_ibfk_1
        FOREIGN KEY (student_id)
        REFERENCES students(student_id),
    CONSTRAINT applications_ibfk_2
        FOREIGN KEY (job_id)
        REFERENCES jobs(job_id)
) ENGINE=InnoDB;

-- Verify all tables

SHOW TABLES;