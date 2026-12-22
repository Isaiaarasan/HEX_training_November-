
-- Drop and recreate for a clean setup (remove DROP DATABASE if you want to keep existing data)
DROP DATABASE IF EXISTS lms_db_nov_2026;
CREATE DATABASE lms_db_nov_2026;
USE lms_db_nov_2026;

CREATE TABLE IF NOT EXISTS user (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS contact (
    id INT PRIMARY KEY AUTO_INCREMENT,
    primary_contact VARCHAR(50) NOT NULL,
    alternate_contact VARCHAR(50) NULL,
    main_email VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS address (
    id INT PRIMARY KEY AUTO_INCREMENT,
    city VARCHAR(255) NOT NULL,
    pincode VARCHAR(20) NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS department (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL UNIQUE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS instructor (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    salary DOUBLE NOT NULL,
    contact_id INT NOT NULL,
    user_id INT NOT NULL UNIQUE,
    address_id INT NULL,
    lead_id INT NULL,
    CONSTRAINT fk_instructor_contact FOREIGN KEY (contact_id) REFERENCES contact(id),
    CONSTRAINT fk_instructor_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    CONSTRAINT fk_instructor_address FOREIGN KEY (address_id) REFERENCES address(id) ON DELETE SET NULL,
    CONSTRAINT fk_instructor_lead FOREIGN KEY (lead_id) REFERENCES instructor(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS learner (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    user_id INT NOT NULL UNIQUE,
    contact_id INT NOT NULL,
    address_id INT NULL,
    CONSTRAINT fk_learner_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
    CONSTRAINT fk_learner_contact FOREIGN KEY (contact_id) REFERENCES contact(id),
    CONSTRAINT fk_learner_address1 FOREIGN KEY (address_id) REFERENCES address(id) ON DELETE SET NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS course (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL UNIQUE,
    fee DOUBLE NOT NULL,
    instructor_id INT NOT NULL,
    department_id INT NOT NULL,
    review_count INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_course_instructor FOREIGN KEY (instructor_id) REFERENCES instructor(id),
    CONSTRAINT fk_course_department FOREIGN KEY (department_id) REFERENCES department(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS track (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS course_track (
    course_id INT NOT NULL,
    track_id INT NOT NULL,
    PRIMARY KEY (course_id, track_id),
    CONSTRAINT fk_ct_course FOREIGN KEY (course_id) REFERENCES course(id) ON DELETE CASCADE,
    CONSTRAINT fk_ct_track FOREIGN KEY (track_id) REFERENCES track(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS learner_course (
    id INT PRIMARY KEY AUTO_INCREMENT,
    learner_id INT NOT NULL,
    course_id INT NOT NULL,
    date_of_enroll DATETIME NOT NULL,
    amount_paid DOUBLE NOT NULL,
    coupon VARCHAR(100) NULL,
    discount DOUBLE NOT NULL DEFAULT 0,
    CONSTRAINT fk_lc_learner FOREIGN KEY (learner_id) REFERENCES learner(id) ON DELETE CASCADE,
    CONSTRAINT fk_lc_course FOREIGN KEY (course_id) REFERENCES course(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS review (
    id INT NOT NULL AUTO_INCREMENT,
    rating DOUBLE NULL,
    review_text VARCHAR(255) NULL,
    learner_id INT NOT NULL,
    course_id INT NOT NULL,
    PRIMARY KEY (id, learner_id, course_id),
    INDEX fk_review_learner1_idx (learner_id ASC),
    INDEX fk_review_course1_idx (course_id ASC),
    CONSTRAINT fk_review_learner1 FOREIGN KEY (learner_id) REFERENCES learner(id),
    CONSTRAINT fk_review_course1 FOREIGN KEY (course_id) REFERENCES course(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS enrollment_audit_log (
    id INT NOT NULL AUTO_INCREMENT,
    action VARCHAR(45) NULL,
    performed_by VARCHAR(45) NULL,
    performed_at DATE NULL,
    learner_id INT NULL,
    course_id INT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

-- ============================================================
-- 2. SEED DATA
-- ============================================================

-- Admin user
INSERT INTO user (username, password, role, is_active) VALUES
('admin', 'admin@123', 'ADMIN', TRUE);

-- Instructor users, contacts, addresses
INSERT INTO user (username, password, role, is_active) VALUES
('albus', 'albus@123', 'INSTRUCTOR', TRUE),
('severus', 'severus@123', 'INSTRUCTOR', TRUE),
('jack', 'jack@123', 'INSTRUCTOR', TRUE),
('simon', 'simon@123', 'INSTRUCTOR', TRUE);

INSERT INTO contact (primary_contact, main_email) VALUES
('85968978567', 'albus@gmail.com'),
('6656565656', 'severus@gmail.com'),
('453534535345', 'jack@gmail.com'),
('78785657567', 'simon@gmail.com');

INSERT INTO address (city, pincode) VALUES
('MUMBAI', '400092'),
('LONDON', 'TW31SE'),
('NEW YORK', 'NY5 6yth'),
('CHENNAI', '556098');

INSERT INTO instructor (name, salary, contact_id, user_id, address_id, lead_id) VALUES
('Albus Dumbledore', 250000, 1, 2, 1, NULL),
('Severus Snape', 230000, 2, 3, 2, 1),
('Jack Reacher', 270000, 3, 4, 3, 2),
('Simon Orielly', 180000, 4, 5, 4, 2);

-- Departments & Courses (6 courses)
INSERT INTO department (name) VALUES
('programming'),
('product management');

INSERT INTO course (name, fee, instructor_id, department_id) VALUES
('SQL programming', 3500, 1, 1),
('JAVA programming', 6500, 1, 1),
('SPRING Framework', 8500, 2, 1),
('Product Management', 9500, 3, 2),
('ITA cert 1', 2345, 4, 2),
('Scrum A-Z', 6000, 3, 2);

-- Tracks
INSERT INTO track (name) VALUES
('Java Programming'),
('Product Mgmt'),
('App Development');

INSERT INTO course_track (course_id, track_id) VALUES
(1, 1), (2, 1), (2, 3), (3, 3), (4, 2), (5, 2);

-- Sample Learners
INSERT INTO user (username, password, role, is_active) VALUES
('harry', 'harry@123', 'LEARNER', TRUE),
('draco', 'draco@123', 'LEARNER', TRUE);

INSERT INTO contact (primary_contact, main_email) VALUES
('123654756', 'harry@gmail.com'),
('547567567567', 'draco@gmail.com');

INSERT INTO address (city, pincode) VALUES
('LONDON', 'SW1A 1AA');

INSERT INTO learner (name, user_id, contact_id, address_id) VALUES
('Harry Potter', 6, 5, 5),
('Draco Malfoy', 7, 6, NULL);

-- Sample Enrollments
INSERT INTO learner_course (learner_id, course_id, date_of_enroll, amount_paid, coupon, discount) VALUES
(1, 1, NOW(), 3500, NULL, 0),
(1, 2, NOW(), 6000, 'OFF500', 500),
(2, 1, NOW(), 3500, NULL, 0);

-- ============================================================
-- 3. STORED PROCEDURES
-- ============================================================

DROP PROCEDURE IF EXISTS login;
DROP PROCEDURE IF EXISTS learner_signup;
DROP PROCEDURE IF EXISTS enroll;
DROP PROCEDURE IF EXISTS all_courses;
DROP PROCEDURE IF EXISTS courses_by_dept_id;

DELIMITER $$

CREATE PROCEDURE login(
    IN p_username VARCHAR(255),
    IN p_password VARCHAR(255),
    OUT p_role VARCHAR(255)
)
BEGIN
    DECLARE v_password VARCHAR(255);
    DECLARE v_role VARCHAR(255);
    DECLARE v_isactive BOOLEAN;

    SELECT u.password, u.role, u.is_active
    INTO v_password, v_role, v_isactive
    FROM user u
    WHERE u.username = p_username;

    IF v_password IS NULL OR p_password <> v_password THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Invalid credentials';
    END IF;

    IF v_isactive = FALSE THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'User is disabled';
    END IF;

    SET p_role = v_role;
END$$

CREATE PROCEDURE learner_signup(
    IN p_username VARCHAR(255),
    IN p_password VARCHAR(255),
    IN p_primary_contact VARCHAR(255),
    IN p_main_email VARCHAR(255),
    IN p_learner_name VARCHAR(255)
)
BEGIN
    DECLARE v_user_id INT;
    DECLARE v_contact_id INT;

    IF EXISTS (SELECT 1 FROM user u WHERE u.username = p_username) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Username already taken, try a new one';
    END IF;

    INSERT INTO user (username, password, role, is_active)
    VALUES (p_username, p_password, 'LEARNER', TRUE);
    SET v_user_id = LAST_INSERT_ID();

    INSERT INTO contact (primary_contact, main_email)
    VALUES (p_primary_contact, p_main_email);
    SET v_contact_id = LAST_INSERT_ID();

    INSERT INTO learner (name, user_id, contact_id)
    VALUES (p_learner_name, v_user_id, v_contact_id);
END$$

CREATE PROCEDURE enroll(
    IN p_learner_id INT,
    IN p_course_id INT,
    IN p_amount_paid DOUBLE,
    IN p_coupon VARCHAR(255)
)
BEGIN
    DECLARE v_discount DOUBLE;
    DECLARE v_fee DOUBLE;

    IF NOT EXISTS (SELECT 1 FROM learner WHERE id = p_learner_id) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Learner id invalid';
    END IF;

    IF NOT EXISTS (SELECT 1 FROM course WHERE id = p_course_id) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Course id invalid';
    END IF;

    IF EXISTS (SELECT 1 FROM learner_course WHERE learner_id = p_learner_id AND course_id = p_course_id) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Learner already enrolled in the course';
    END IF;

    SELECT fee INTO v_fee FROM course WHERE id = p_course_id;
    SET v_discount = v_fee - p_amount_paid;

    INSERT INTO learner_course (learner_id, course_id, date_of_enroll, amount_paid, coupon, discount)
    VALUES (p_learner_id, p_course_id, CURRENT_DATE(), p_amount_paid, p_coupon, v_discount);
END$$

CREATE PROCEDURE all_courses()
BEGIN
    SELECT * FROM course;
END$$

CREATE PROCEDURE courses_by_dept_id(IN p_deptId INT)
BEGIN
    SELECT c.id, c.name
    FROM course c
    WHERE c.department_id = p_deptId;
END$$

DELIMITER ;

-- ============================================================
-- 4. VIEWS
-- ============================================================

CREATE OR REPLACE VIEW learner_view AS
SELECT l.id AS learner_id, l.name AS learner_name, u.username AS username, u.is_active,
       c.primary_contact AS contact, c.main_email AS email, COALESCE(a.city, 'Not given') AS City
FROM learner l
LEFT JOIN user u ON l.user_id = u.id
LEFT JOIN contact c ON l.contact_id = c.id
LEFT JOIN address a ON l.address_id = a.id;

CREATE OR REPLACE VIEW active_learner_view AS
SELECT l.id AS learner_id, l.name AS learner_name, u.username AS username, u.is_active,
       c.primary_contact AS contact, c.main_email AS email, COALESCE(a.city, 'Not given') AS City
FROM learner l
LEFT JOIN user u ON l.user_id = u.id
LEFT JOIN contact c ON l.contact_id = c.id
LEFT JOIN address a ON l.address_id = a.id
WHERE u.is_active = TRUE;

CREATE OR REPLACE VIEW course_learner_stats AS
SELECT c.name AS course_name, i.name AS instructor_name, COUNT(l.id) AS number_of_learners
FROM learner l
JOIN learner_course lc ON l.id = lc.learner_id
JOIN course c ON lc.course_id = c.id
JOIN instructor i ON i.id = c.instructor_id
GROUP BY c.id, c.name, i.name;

-- ============================================================
-- 5. TRIGGERS
-- ============================================================

DROP TRIGGER IF EXISTS trg_enroll_audit_logs;
DROP TRIGGER IF EXISTS trg_unenroll_audit_logs;
DROP TRIGGER IF EXISTS trg_review_check;

DELIMITER $$

CREATE TRIGGER trg_enroll_audit_logs
AFTER INSERT ON learner_course
FOR EACH ROW
BEGIN
    INSERT INTO enrollment_audit_log (action, performed_by, performed_at, learner_id, course_id)
    VALUES ('ENROLL', USER(), CURRENT_DATE(), NEW.learner_id, NEW.course_id);
END$$

CREATE TRIGGER trg_unenroll_audit_logs
AFTER DELETE ON learner_course
FOR EACH ROW
BEGIN
    INSERT INTO enrollment_audit_log (action, performed_by, performed_at, learner_id, course_id)
    VALUES ('UN_ENROLL', USER(), CURRENT_DATE(), OLD.learner_id, OLD.course_id);
END$$

CREATE TRIGGER trg_review_check
BEFORE INSERT ON review
FOR EACH ROW
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM learner_course lc
        WHERE lc.learner_id = NEW.learner_id AND lc.course_id = NEW.course_id
    ) THEN
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Learner has not enrolled in this course so not allowed to review it';
    END IF;
END$$

DELIMITER ;
