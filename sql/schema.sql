-- Autosalon database schema (MySQL 8.4 LTS / 8.x, InnoDB, utf8mb4)
-- Run as a privileged user:  mysql -u root -p < sql/schema.sql

CREATE DATABASE IF NOT EXISTS autosalon
  CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE autosalon;

DROP TABLE IF EXISTS deal;
DROP TABLE IF EXISTS car_request;
DROP TABLE IF EXISTS car;
DROP TABLE IF EXISTS trim_level;
DROP TABLE IF EXISTS car_model;
DROP TABLE IF EXISTS brand;
DROP TABLE IF EXISTS users;

-- Users of the system (roles: ADMIN, MANAGER, CLIENT)
CREATE TABLE users (
  id            BIGINT        NOT NULL AUTO_INCREMENT,
  email         VARCHAR(120)  NOT NULL,
  password_hash VARCHAR(100)  NOT NULL,
  full_name     VARCHAR(100)  NOT NULL,
  phone         VARCHAR(20)   NOT NULL,
  role          ENUM('ADMIN','MANAGER','CLIENT') NOT NULL DEFAULT 'CLIENT',
  enabled       BOOLEAN       NOT NULL DEFAULT TRUE,
  created_at    TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT uq_users_email UNIQUE (email)
) ENGINE=InnoDB;

-- Car makes
CREATE TABLE brand (
  id      BIGINT      NOT NULL AUTO_INCREMENT,
  name    VARCHAR(50) NOT NULL,
  country VARCHAR(50) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_brand_name UNIQUE (name)
) ENGINE=InnoDB;

-- Car models (belong to a brand)
CREATE TABLE car_model (
  id        BIGINT      NOT NULL AUTO_INCREMENT,
  brand_id  BIGINT      NOT NULL,
  name      VARCHAR(50) NOT NULL,
  body_type ENUM('SEDAN','HATCHBACK','WAGON','SUV','COUPE','MINIVAN','PICKUP') NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_model_brand_name UNIQUE (brand_id, name),
  CONSTRAINT fk_model_brand FOREIGN KEY (brand_id) REFERENCES brand (id)
) ENGINE=InnoDB;

-- Trim levels / configurations of a model (engine, gearbox, equipment)
CREATE TABLE trim_level (
  id            BIGINT       NOT NULL AUTO_INCREMENT,
  model_id      BIGINT       NOT NULL,
  name          VARCHAR(60)  NOT NULL,
  engine_volume DECIMAL(3,1) NULL,
  power_hp      SMALLINT UNSIGNED NOT NULL,
  fuel_type     ENUM('PETROL','DIESEL','HYBRID','ELECTRIC') NOT NULL,
  transmission  ENUM('MANUAL','AUTOMATIC') NOT NULL,
  drive_type    ENUM('FWD','RWD','AWD') NOT NULL,
  equipment     TEXT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uq_trim_model_name UNIQUE (model_id, name),
  CONSTRAINT fk_trim_model FOREIGN KEY (model_id) REFERENCES car_model (id),
  CONSTRAINT chk_trim_engine CHECK (engine_volume IS NULL OR engine_volume > 0),
  CONSTRAINT chk_trim_power CHECK (power_hp > 0)
) ENGINE=InnoDB;

-- Concrete cars in the dealership stock
CREATE TABLE car (
  id              BIGINT        NOT NULL AUTO_INCREMENT,
  trim_id         BIGINT        NOT NULL,
  vin             CHAR(17)      NOT NULL,
  production_year SMALLINT      NOT NULL,
  color           VARCHAR(30)   NOT NULL,
  mileage         INT UNSIGNED  NOT NULL DEFAULT 0,
  price           DECIMAL(12,2) NOT NULL,
  status          ENUM('AVAILABLE','RESERVED','SOLD') NOT NULL DEFAULT 'AVAILABLE',
  image_url       VARCHAR(255)  NULL,
  description     TEXT          NULL,
  created_at      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT uq_car_vin UNIQUE (vin),
  CONSTRAINT fk_car_trim FOREIGN KEY (trim_id) REFERENCES trim_level (id),
  CONSTRAINT chk_car_year CHECK (production_year BETWEEN 1990 AND 2100),
  CONSTRAINT chk_car_price CHECK (price > 0),
  INDEX idx_car_status_price (status, price),
  INDEX idx_car_year (production_year)
) ENGINE=InnoDB;

-- Client requests: test drive or purchase
CREATE TABLE car_request (
  id              BIGINT       NOT NULL AUTO_INCREMENT,
  client_id       BIGINT       NOT NULL,
  car_id          BIGINT       NOT NULL,
  type            ENUM('TEST_DRIVE','PURCHASE') NOT NULL,
  preferred_at    DATETIME     NULL,
  comment         VARCHAR(500) NULL,
  status          ENUM('NEW','IN_PROGRESS','APPROVED','REJECTED','CANCELLED','COMPLETED') NOT NULL DEFAULT 'NEW',
  manager_id      BIGINT       NULL,
  manager_comment VARCHAR(500) NULL,
  created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT fk_request_client  FOREIGN KEY (client_id)  REFERENCES users (id),
  CONSTRAINT fk_request_car     FOREIGN KEY (car_id)     REFERENCES car (id),
  CONSTRAINT fk_request_manager FOREIGN KEY (manager_id) REFERENCES users (id),
  CONSTRAINT chk_request_time   CHECK (type = 'PURCHASE' OR preferred_at IS NOT NULL),
  INDEX idx_request_client (client_id),
  INDEX idx_request_car_type (car_id, type, status),
  INDEX idx_request_status (status)
) ENGINE=InnoDB;

-- Deals (one deal per completed purchase request)
CREATE TABLE deal (
  id             BIGINT        NOT NULL AUTO_INCREMENT,
  request_id     BIGINT        NOT NULL,
  final_price    DECIMAL(12,2) NOT NULL,
  payment_method ENUM('CASH','CARD','CREDIT') NOT NULL,
  deal_date      DATE          NOT NULL,
  note           VARCHAR(500)  NULL,
  created_at     TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT uq_deal_request UNIQUE (request_id),
  CONSTRAINT fk_deal_request FOREIGN KEY (request_id) REFERENCES car_request (id),
  CONSTRAINT chk_deal_price CHECK (final_price > 0),
  INDEX idx_deal_date (deal_date)
) ENGINE=InnoDB;
