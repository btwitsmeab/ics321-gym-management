-- MySQL 8.0.16+ (CHECK enforcement), recommended MySQL 8.4.
-- Run in a new database. This script never drops existing data.
CREATE TABLE member (
 member_id BIGINT PRIMARY KEY AUTO_INCREMENT,
 name VARCHAR(100) NOT NULL UNIQUE,
 email VARCHAR(254) NOT NULL UNIQUE,
 CONSTRAINT ck_member_name CHECK (CHAR_LENGTH(TRIM(name)) > 0)
) ENGINE=InnoDB;
CREATE TABLE trainer (
 trainer_id BIGINT PRIMARY KEY AUTO_INCREMENT,
 name VARCHAR(100) NOT NULL UNIQUE,
 specialty VARCHAR(100) NOT NULL,
 contact VARCHAR(254) NOT NULL,
 CONSTRAINT ck_trainer_name CHECK (CHAR_LENGTH(TRIM(name)) > 0)
) ENGINE=InnoDB;
CREATE TABLE membership_plan (
 plan_id BIGINT PRIMARY KEY AUTO_INCREMENT,
 name VARCHAR(80) NOT NULL UNIQUE,
 duration_months SMALLINT NOT NULL,
 price DECIMAL(10,2) NOT NULL,
 benefits VARCHAR(500) NOT NULL,
 CONSTRAINT ck_plan_duration CHECK (duration_months > 0),
 CONSTRAINT ck_plan_price CHECK (price >= 0)
) ENGINE=InnoDB;
CREATE TABLE gym_class (
 class_id BIGINT PRIMARY KEY AUTO_INCREMENT,
 name VARCHAR(100) NOT NULL UNIQUE,
 trainer_id BIGINT NOT NULL,
 weekday CHAR(3) NOT NULL,
 start_time TIME NOT NULL,
 capacity SMALLINT NOT NULL,
 CONSTRAINT fk_class_trainer FOREIGN KEY (trainer_id) REFERENCES trainer(trainer_id),
 CONSTRAINT ck_class_day CHECK (weekday IN ('Mon','Tue','Wed','Thu','Fri','Sat','Sun')),
 CONSTRAINT ck_class_time CHECK (start_time >= '00:00:00' AND start_time < '24:00:00'),
 CONSTRAINT ck_class_capacity CHECK (capacity > 0)
) ENGINE=InnoDB;
CREATE TABLE subscription (
 subscription_id BIGINT PRIMARY KEY AUTO_INCREMENT,
 member_id BIGINT NOT NULL,
 plan_id BIGINT NOT NULL,
 start_date DATE NOT NULL,
 end_date DATE NOT NULL,
 cancelled BOOLEAN NOT NULL DEFAULT FALSE,
 CONSTRAINT fk_subscription_member FOREIGN KEY (member_id) REFERENCES member(member_id),
 CONSTRAINT fk_subscription_plan FOREIGN KEY (plan_id) REFERENCES membership_plan(plan_id),
 CONSTRAINT uq_subscription_period UNIQUE (member_id, start_date),
 CONSTRAINT ck_subscription_dates CHECK (end_date >= start_date),
 CONSTRAINT ck_subscription_cancelled CHECK (cancelled IN (0,1))
) ENGINE=InnoDB;
CREATE TABLE payment (
 payment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
 subscription_id BIGINT NOT NULL,
 amount DECIMAL(10,2) NOT NULL,
 paid_on DATE NOT NULL,
 method VARCHAR(20) NOT NULL,
 CONSTRAINT fk_payment_subscription FOREIGN KEY (subscription_id) REFERENCES subscription(subscription_id),
 CONSTRAINT ck_payment_amount CHECK (amount > 0),
 CONSTRAINT ck_payment_method CHECK (method IN ('Card','Cash','Transfer'))
) ENGINE=InnoDB;
CREATE TABLE enrollment (
 enrollment_id BIGINT PRIMARY KEY AUTO_INCREMENT,
 member_id BIGINT NOT NULL,
 class_id BIGINT NOT NULL,
 enrolled_on DATE NOT NULL,
 status VARCHAR(12) NOT NULL,
 cancelled_on DATE NULL,
 -- NULLs in the unique index allow multiple retained cancelled attempts.
 active_marker TINYINT GENERATED ALWAYS AS (CASE WHEN status = 'Confirmed' THEN 1 ELSE NULL END) STORED,
 CONSTRAINT fk_enrollment_member FOREIGN KEY (member_id) REFERENCES member(member_id),
 CONSTRAINT fk_enrollment_class FOREIGN KEY (class_id) REFERENCES gym_class(class_id),
 CONSTRAINT uq_active_enrollment UNIQUE (member_id, class_id, active_marker),
 CONSTRAINT ck_enrollment_status CHECK (status IN ('Confirmed','Cancelled')),
 CONSTRAINT ck_enrollment_cancelled CHECK (
 (status = 'Confirmed' AND cancelled_on IS NULL) OR
 (status = 'Cancelled' AND cancelled_on IS NOT NULL AND cancelled_on >= enrolled_on)),
 INDEX ix_enrollment_class_status (class_id, status),
 INDEX ix_enrollment_pair_history (member_id, class_id, enrollment_id)
) ENGINE=InnoDB;
