-- ============================================================
-- Oracle XE Schema for Tourism Management API
-- Run this as SYSDBA to create the user, then connect as C##ROHIT
-- ============================================================

-- Step 1: Connect as SYSDBA and run:
-- CREATE USER C##ROHIT IDENTIFIED BY ROHIT;
-- GRANT CONNECT, RESOURCE, DBA TO C##ROHIT;
-- ALTER USER C##ROHIT QUOTA UNLIMITED ON USERS;

-- Step 2: Connect as C##ROHIT and run the rest:

-- Sequences for auto-increment
CREATE SEQUENCE tourists_seq     START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE users_seq        START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;
CREATE SEQUENCE tour_packages_seq START WITH 1 INCREMENT BY 1 NOCACHE NOCYCLE;

-- Create Tourists Table
CREATE TABLE tourists (
    id             NUMBER(19)    DEFAULT tourists_seq.NEXTVAL PRIMARY KEY,
    first_name     VARCHAR2(50)  NOT NULL,
    last_name      VARCHAR2(50)  NOT NULL,
    email          VARCHAR2(100) NOT NULL,
    phone          VARCHAR2(20)  NOT NULL,
    country        VARCHAR2(50),
    passport_number VARCHAR2(20),
    tour_package   VARCHAR2(100),
    check_in_date  DATE,
    check_out_date DATE,
    room_number    VARCHAR2(10),
    total_cost     NUMBER(10,2),
    is_active      NUMBER(1)     DEFAULT 1,
    booking_status VARCHAR2(20)  DEFAULT 'PENDING',
    created_at     TIMESTAMP     DEFAULT SYSTIMESTAMP,
    updated_at     TIMESTAMP     DEFAULT SYSTIMESTAMP
);

CREATE INDEX idx_tourist_email    ON tourists(email);
CREATE INDEX idx_tourist_country  ON tourists(country);
CREATE INDEX idx_tourist_package  ON tourists(tour_package);
CREATE INDEX idx_tourist_status   ON tourists(booking_status);
CREATE INDEX idx_tourist_active   ON tourists(is_active);
CREATE INDEX idx_tourist_checkin  ON tourists(check_in_date);

-- Create Users Table
CREATE TABLE users (
    id         NUMBER(19)    DEFAULT users_seq.NEXTVAL PRIMARY KEY,
    username   VARCHAR2(50)  NOT NULL UNIQUE,
    email      VARCHAR2(100) NOT NULL UNIQUE,
    password   VARCHAR2(100) NOT NULL,
    created_at TIMESTAMP     DEFAULT SYSTIMESTAMP
);

-- Create User Roles Join Table
CREATE TABLE user_roles (
    user_id NUMBER(19)   NOT NULL,
    role    VARCHAR2(50) NOT NULL,
    PRIMARY KEY (user_id, role),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Sample Users (BCrypt hashed passwords)
-- admin / admin123
INSERT INTO users (id, username, email, password)
VALUES (1, 'admin', 'admin@example.com', '$2a$10$R7M4.6Nl0kS3c0vj/pTFOuB5.r7F1npeEwB6WnS7x/m.Cdf7r6Jle');

-- user / user123
INSERT INTO users (id, username, email, password)
VALUES (2, 'user', 'user@example.com', '$2a$10$iIpx7b1zN92Vp/H3Llh9L.7j/F7tZl35xN45l2Kx791l6gLqj1.u.');

-- Assign Roles
INSERT INTO user_roles (user_id, role) VALUES (1, 'ROLE_ADMIN');
INSERT INTO user_roles (user_id, role) VALUES (1, 'ROLE_USER');
INSERT INTO user_roles (user_id, role) VALUES (2, 'ROLE_USER');

-- Sample Tourists
INSERT INTO tourists (first_name, last_name, email, phone, country, passport_number, tour_package,
    check_in_date, check_out_date, room_number, total_cost, is_active, booking_status)
VALUES ('Alex','Rivera','user@example.com','9876543210','USA','US12345678','Maldive Serenity Escape',
    SYSDATE+5, SYSDATE+10, '101', 2499.00, 1, 'CONFIRMED');

INSERT INTO tourists (first_name, last_name, email, phone, country, passport_number, tour_package,
    check_in_date, check_out_date, room_number, total_cost, is_active, booking_status)
VALUES ('Alex','Rivera','user@example.com','9876543210','USA','US12345678','Alpine Summit Trek',
    SYSDATE-20, SYSDATE-15, '201', 3200.00, 0, 'EXPIRED');

INSERT INTO tourists (first_name, last_name, email, phone, country, passport_number, tour_package,
    check_in_date, check_out_date, room_number, total_cost, is_active, booking_status)
VALUES ('Rohan','Gupta','rohan.gupta@example.com','9876543211','India','IN98765432','Maldive Serenity Escape',
    SYSDATE+3, SYSDATE+8, '202', 2499.00, 1, 'CONFIRMED');

INSERT INTO tourists (first_name, last_name, email, phone, country, passport_number, tour_package,
    check_in_date, check_out_date, room_number, total_cost, is_active, booking_status)
VALUES ('Carlos','Sainz','carlos@example.com','9876543212','Spain','ES11111111','Greek Islands Sailing Odyssey',
    SYSDATE-30, SYSDATE-22, '302', 2850.00, 0, 'COMPLETED');

INSERT INTO tourists (first_name, last_name, email, phone, country, passport_number, tour_package,
    check_in_date, check_out_date, room_number, total_cost, is_active, booking_status)
VALUES ('James','Smith','james@example.com','9876543214','UK','GB33333333','Alpine Summit Trek',
    SYSDATE+12, SYSDATE+19, '501', 3200.00, 1, 'PENDING');

COMMIT;

-- Verify Data
SELECT COUNT(*) AS total_tourists FROM tourists;
SELECT COUNT(*) AS total_users FROM users;
