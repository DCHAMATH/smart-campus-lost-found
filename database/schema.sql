-- =====================================================================
--  Smart Campus Lost & Found - MySQL 8 database schema
--
--  NOTE: The Spring Boot backend creates these tables automatically
--  (spring.jpa.hibernate.ddl-auto=update) from the @Entity classes
--  User.java and Item.java. This file shows the same structure in SQL
--  and can be used to create the database by hand:
--      mysql -u root -p < database/schema.sql
-- =====================================================================

CREATE DATABASE IF NOT EXISTS lostfound
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE lostfound;

-- ---------------------------------------------------------------------
-- users: students, staff and administrators
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    full_name     VARCHAR(100)  NOT NULL,
    email         VARCHAR(150)  NOT NULL,
    password_hash VARCHAR(255)  NOT NULL,              -- BCrypt hash, never the real password
    role          VARCHAR(20)   NOT NULL,              -- USER or ADMIN
    enabled       BIT(1)        NOT NULL DEFAULT 1,     -- 0 = blocked by an admin
    created_at    DATETIME(6)   NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email)
);

-- ---------------------------------------------------------------------
-- items: every lost or found report
-- ---------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS items (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    item_type       VARCHAR(10)   NOT NULL,               -- LOST or FOUND
    title           VARCHAR(120)  NOT NULL,
    description     VARCHAR(1000) NOT NULL,
    category        VARCHAR(30)   NOT NULL,               -- PHONE, LAPTOP, ELECTRONICS, WALLET, ID_CARD,
                                                          -- KEYS, BAG, BOOK, CLOTHING, OTHER (Category.java)
    location        VARCHAR(150)  NOT NULL,
    event_date      DATE          NOT NULL,               -- day it was lost / found
    image_url       VARCHAR(500)  NULL,                   -- Cloudinary URL
    status          VARCHAR(20)   NOT NULL,               -- LOST, FOUND, MATCHED, RETURNED
    verified        BIT(1)        NOT NULL DEFAULT 0,     -- admin approved?
    reporter_id     BIGINT        NOT NULL,               -- who reported it
    matched_item_id BIGINT        NULL,                   -- the other half of a match
    created_at      DATETIME(6)   NOT NULL,
    updated_at      DATETIME(6)   NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_items_reporter FOREIGN KEY (reporter_id)     REFERENCES users (id),
    CONSTRAINT fk_items_matched  FOREIGN KEY (matched_item_id) REFERENCES items (id),
    INDEX idx_items_type_status (item_type, status),
    INDEX idx_items_category    (category),
    INDEX idx_items_event_date  (event_date)
);

-- Relationships:
--   users 1 ---- * items          (items.reporter_id -> users.id)
--   items 1 ---- 1 items          (items.matched_item_id -> items.id, LOST <-> FOUND)
