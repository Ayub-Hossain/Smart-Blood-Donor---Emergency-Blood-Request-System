-- ============================================================
--  Smart Blood Donor & Emergency Blood Request System
--  MySQL Database Schema
--  Author: Senior Java Enterprise Engineer
--  Version: 2.0 – Enhanced with donation history, notifications,
--           and activity logging
-- ============================================================

-- Create & use the database
CREATE DATABASE IF NOT EXISTS blood_donor_system
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE blood_donor_system;

-- ============================================================
--  TABLE: users
--  Stores system users with role-based access
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    username     VARCHAR(50)  NOT NULL UNIQUE,
    password     VARCHAR(255) NOT NULL,          -- store hashed password
    full_name    VARCHAR(100) NOT NULL,
    email        VARCHAR(100) NOT NULL UNIQUE,
    phone        VARCHAR(20),
    role         ENUM('admin', 'user') NOT NULL DEFAULT 'user',
    is_active    TINYINT(1)   NOT NULL DEFAULT 1,
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
                              ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_role (role),
    INDEX idx_users_username (username)
) ENGINE=InnoDB;

-- ============================================================
--  TABLE: donors
--  Stores blood donor profiles linked to registered users
-- ============================================================
CREATE TABLE IF NOT EXISTS donors (
    id                 INT AUTO_INCREMENT PRIMARY KEY,
    full_name          VARCHAR(100) NOT NULL,
    blood_group        ENUM('A+','A-','B+','B-','AB+','AB-','O+','O-') NOT NULL,
    age                INT          NOT NULL CHECK (age >= 18 AND age <= 65),
    phone              VARCHAR(20)  NOT NULL,
    email              VARCHAR(100),
    address            VARCHAR(255),
    last_donation_date DATE,
    is_available       TINYINT(1)   NOT NULL DEFAULT 1,
    user_id            INT,                        -- nullable: donor may be added by admin
    created_at         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
                                    ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_donors_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX idx_donors_blood_group (blood_group),
    INDEX idx_donors_available (is_available)
) ENGINE=InnoDB;

-- ============================================================
--  TABLE: blood_requests
--  Emergency blood requests submitted by users
-- ============================================================
CREATE TABLE IF NOT EXISTS blood_requests (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    patient_name    VARCHAR(100) NOT NULL,
    blood_group     ENUM('A+','A-','B+','B-','AB+','AB-','O+','O-') NOT NULL,
    hospital_name   VARCHAR(150) NOT NULL,
    contact_phone   VARCHAR(20)  NOT NULL,
    required_date   DATE         NOT NULL,
    urgency_level   ENUM('Critical','High','Medium','Low') NOT NULL DEFAULT 'Medium',
    status          ENUM('Pending','Fulfilled','Cancelled') NOT NULL DEFAULT 'Pending',
    notes           TEXT,
    requested_by    INT          NOT NULL,          -- FK to users
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP
                                 ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_requests_user FOREIGN KEY (requested_by)
        REFERENCES users(id) ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_requests_blood_group (blood_group),
    INDEX idx_requests_status (status),
    INDEX idx_requests_urgency (urgency_level)
) ENGINE=InnoDB;

-- ============================================================
--  TABLE: donation_history
--  Tracks individual blood donation events for donors
-- ============================================================
CREATE TABLE IF NOT EXISTS donation_history (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    donor_id      INT          NOT NULL,
    donation_date DATE         NOT NULL,
    location      VARCHAR(255),
    notes         TEXT,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_donation_donor FOREIGN KEY (donor_id)
        REFERENCES donors(id) ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_donation_donor (donor_id),
    INDEX idx_donation_date (donation_date)
) ENGINE=InnoDB;

-- ============================================================
--  TABLE: notifications
--  In-app notification system for users
-- ============================================================
CREATE TABLE IF NOT EXISTS notifications (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT          NOT NULL,
    title       VARCHAR(200) NOT NULL,
    message     TEXT         NOT NULL,
    type        ENUM('INFO','WARNING','URGENT','SUCCESS') NOT NULL DEFAULT 'INFO',
    is_read     TINYINT(1)   NOT NULL DEFAULT 0,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE ON UPDATE CASCADE,
    INDEX idx_notification_user (user_id),
    INDEX idx_notification_read (is_read)
) ENGINE=InnoDB;

-- ============================================================
--  TABLE: activity_log
--  Admin audit trail – who did what and when
-- ============================================================
CREATE TABLE IF NOT EXISTS activity_log (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT,
    action      VARCHAR(100) NOT NULL,
    details     TEXT,
    entity_type VARCHAR(50),
    entity_id   INT,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_activity_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE SET NULL ON UPDATE CASCADE,
    INDEX idx_activity_user (user_id),
    INDEX idx_activity_date (created_at)
) ENGINE=InnoDB;

-- ============================================================
--  SEED DATA: Default admin account
--  Password: admin123 (plain text – auto-migrated to hash on first login)
-- ============================================================
INSERT IGNORE INTO users (username, password, full_name, email, phone, role)
VALUES ('admin', 'admin123', 'System Administrator', 'admin@bloodsystem.com', '01700000000', 'admin');

-- ============================================================
--  SEED DATA: Sample donors
-- ============================================================
INSERT INTO donors (full_name, blood_group, age, phone, email, address, is_available)
SELECT 'Rahim Uddin', 'A+', 28, '01711111111', 'rahim@email.com', 'Dhaka, Bangladesh', 1
WHERE NOT EXISTS (SELECT 1 FROM donors WHERE phone = '01711111111');

INSERT INTO donors (full_name, blood_group, age, phone, email, address, is_available)
SELECT 'Karim Hossain', 'B+', 35, '01722222222', 'karim@email.com', 'Chittagong, Bangladesh', 1
WHERE NOT EXISTS (SELECT 1 FROM donors WHERE phone = '01722222222');

INSERT INTO donors (full_name, blood_group, age, phone, email, address, is_available)
SELECT 'Sadia Islam', 'O+', 22, '01733333333', 'sadia@email.com', 'Sylhet, Bangladesh', 1
WHERE NOT EXISTS (SELECT 1 FROM donors WHERE phone = '01733333333');

INSERT INTO donors (full_name, blood_group, age, phone, email, address, is_available)
SELECT 'Nasrin Akter', 'AB+', 30, '01744444444', 'nasrin@email.com', 'Rajshahi, Bangladesh', 1
WHERE NOT EXISTS (SELECT 1 FROM donors WHERE phone = '01744444444');

INSERT INTO donors (full_name, blood_group, age, phone, email, address, is_available)
SELECT 'Farhan Ali', 'O-', 26, '01755555555', 'farhan@email.com', 'Khulna, Bangladesh', 1
WHERE NOT EXISTS (SELECT 1 FROM donors WHERE phone = '01755555555');
