CREATE DATABASE IF NOT EXISTS lms_db_nov_2026;

USE lms_db_nov_2026;

SELECT VERSION();

SHOW DATABASES;

SHOW ENGINES;

CREATE TABLE `user` (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(50),
    is_active BOOLEAN DEFAULT TRUE
);

CREATE TABLE contact (
    id INT PRIMARY KEY AUTO_INCREMENT,
    primary_contact VARCHAR(20),
    alternate_contact VARCHAR(20),
    main_email VARCHAR(255)
);

CREATE TABLE address (
    id INT PRIMARY KEY AUTO_INCREMENT,
    city VARCHAR(255),
    pincode VARCHAR(20)
);

CREATE TABLE learner (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    user_id INT UNIQUE,
    contact_id INT,
    address_id INT,
    CONSTRAINT fk_learner_user
        FOREIGN KEY (user_id) REFERENCES `user`(id)
        ON DELETE CASCADE,
    CONSTRAINT fk_learner_contact
        FOREIGN KEY (contact_id) REFERENCES contact(id),
    CONSTRAINT fk_learner_address
        FOREIGN KEY (address_id) REFERENCES address(id)
        ON DELETE SET NULL
);

CREATE TABLE instructor (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    salary DOUBLE,
    contact_id INT,
    user_id INT UNIQUE,
    address_id INT,
    FOREIGN KEY (contact_id) REFERENCES contact(id),
    FOREIGN KEY (user_id) REFERENCES `user`(id),
    FOREIGN KEY (address_id) REFERENCES address(id)
);

CREATE TABLE department (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL
);

CREATE TABLE course (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    fee DOUBLE,
    instructor_id INT,
    department_id INT,
    FOREIGN KEY (instructor_id) REFERENCES instructor(id),
    FOREIGN KEY (department_id) REFERENCES department(id)
);

CREATE TABLE enrollment (
    id INT PRIMARY KEY AUTO_INCREMENT,
    learner_id INT,
    course_id INT,
    FOREIGN KEY (learner_id) REFERENCES learner(id),
    FOREIGN KEY (course_id) REFERENCES course(id),
    UNIQUE (learner_id, course_id)
);

CREATE TABLE enrollment_audit_log (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    action VARCHAR(45),
    performed_by VARCHAR(255),
    performed_at DATE,
    learner_id INT,
    course_id INT
);

DELIMITER $$

CREATE TRIGGER trg_enroll_audit_logs
AFTER INSERT ON enrollment
FOR EACH ROW
BEGIN
    INSERT INTO enrollment_audit_log
        (action, performed_by, performed_at, learner_id, course_id)
    VALUES
        ('ENROLL', USER(), CURRENT_DATE(), NEW.learner_id, NEW.course_id);
END$$

CREATE TRIGGER trg_unenroll_audit_logs
AFTER DELETE ON enrollment
FOR EACH ROW
BEGIN
    INSERT INTO enrollment_audit_log
        (action, performed_by, performed_at, learner_id, course_id)
    VALUES
        ('UN_ENROLL', USER(), CURRENT_DATE(), OLD.learner_id, OLD.course_id);
END$$

DELIMITER ;

DESCRIBE `user`;
DESCRIBE contact;
DESCRIBE address;
DESCRIBE learner;
DESCRIBE instructor;
DESCRIBE department;
DESCRIBE course;
DESCRIBE enrollment;

ALTER TABLE course
ADD COLUMN rating DOUBLE DEFAULT 1;

ALTER TABLE course
MODIFY COLUMN name VARCHAR(255) NOT NULL;

ALTER TABLE course
RENAME COLUMN rating TO course_rating;

ALTER TABLE course
CHANGE COLUMN course_rating rating DOUBLE DEFAULT 2;

ALTER TABLE course
DROP COLUMN rating;

INSERT INTO `user` (username, password, role)
VALUES
('harry', 'harry123', 'LEARNER'),
('ron', 'ron123', 'LEARNER'),
('hermione', 'hermione123', 'LEARNER'),
('albus', 'albus123', 'INSTRUCTOR'),
('severus', 'severus123', 'INSTRUCTOR'),
('jack', 'jack123', 'INSTRUCTOR');

INSERT INTO contact (primary_contact, alternate_contact, main_email)
VALUES
('9876543210', '9876500001', 'harry@gmail.com'),
('9876543211', '9876500002', 'ron@gmail.com'),
('9876543212', '9876500003', 'hermione@gmail.com'),
('9876543213', NULL, 'albus@gmail.com'),
('9876543214', NULL, 'severus@gmail.com'),
('9876543215', NULL, 'jack@gmail.com');

INSERT INTO address (city, pincode)
VALUES
('London', '100001'),
('Chennai', '600001'),
('Mumbai', '400001'),
('Delhi', '110001'),
('Bangalore', '560001'),
('New York', '100002');

INSERT INTO learner (name, user_id, contact_id, address_id)
VALUES
('Harry Potter', 1, 1, 1),
('Ronald Weasley', 2, 2, 2),
('Hermione Granger', 3, 3, 3);

INSERT INTO instructor (name, salary, contact_id, user_id, address_id)
VALUES
('Albus Dumbledore', 250000, 4, 4, 4),
('Severus Snape', 230000, 5, 5, 5),
('Jack Reacher', 270000, 6, 6, 6);

INSERT INTO department (name)
VALUES
('Programming'),
('Product Management'),
('Data Science');

INSERT INTO course (name, fee, instructor_id, department_id)
VALUES
('SQL Programming', 3500, 1, 1),
('Java Programming', 6500, 1, 1),
('Spring Framework', 8500, 2, 1),
('Product Management', 9500, 3, 2),
('Python Programming', 5000, 2, 1),
('Data Analytics', 7000, 3, 3);

INSERT INTO enrollment (learner_id, course_id)
VALUES
(1, 1),
(1, 2),
(1, 3),
(2, 1),
(2, 4),
(3, 1),
(3, 2),
(3, 6);

SELECT * FROM `user`;

SELECT * FROM learner;

SELECT * FROM instructor;

SELECT * FROM course;

SELECT * FROM enrollment;

SELECT name, fee
FROM course;

SELECT *
FROM course
WHERE fee > 5000;

SELECT *
FROM course
WHERE fee > 3000 AND fee < 8000;

SELECT *
FROM course
WHERE instructor_id = 1 OR instructor_id = 2;

SELECT *
FROM course
ORDER BY fee ASC;

SELECT *
FROM course
ORDER BY fee DESC;

SELECT *
FROM course
LIMIT 3;

UPDATE course
SET fee = 4000
WHERE id = 1;

UPDATE learner
SET name = 'Harry James Potter'
WHERE id = 1;

UPDATE contact
SET alternate_contact = '9999999999'
WHERE id = 1;

SELECT
    l.id,
    l.name,
    u.username,
    c.primary_contact,
    a.city
FROM learner l
INNER JOIN `user` u ON l.user_id = u.id
INNER JOIN contact c ON l.contact_id = c.id
INNER JOIN address a ON l.address_id = a.id;

SELECT
    l.id,
    l.name,
    u.username,
    c.primary_contact,
    COALESCE(a.city, 'Not Provided') AS city
FROM learner l
INNER JOIN `user` u ON l.user_id = u.id
INNER JOIN contact c ON l.contact_id = c.id
LEFT JOIN address a ON l.address_id = a.id;

SELECT
    l.name,
    u.username,
    CASE
        WHEN u.is_active = 1 THEN 'ENABLED'
        WHEN u.is_active = 0 THEN 'DISABLED'
        ELSE 'UNKNOWN'
    END AS learner_status
FROM learner l
INNER JOIN `user` u ON l.user_id = u.id;

SELECT
    l.name,
    COALESCE(a.city, 'Not Provided') AS city
FROM learner l
LEFT JOIN address a ON l.address_id = a.id;

SELECT
    c.id AS course_id,
    c.name AS course_name,
    c.fee,
    i.name AS instructor_name,
    d.name AS department_name
FROM course c
INNER JOIN instructor i ON c.instructor_id = i.id
INNER JOIN department d ON c.department_id = d.id;

SELECT COUNT(*) AS total_courses
FROM course;

SELECT SUM(fee) AS total_fees
FROM course;

SELECT AVG(fee) AS average_fee
FROM course;

SELECT MAX(fee) AS highest_fee
FROM course;

SELECT MIN(fee) AS lowest_fee
FROM course;

SELECT
    i.name AS instructor_name,
    COUNT(c.id) AS total_courses
FROM instructor i
INNER JOIN course c ON i.id = c.instructor_id
GROUP BY i.id, i.name;

SELECT
    d.name AS department_name,
    AVG(x.salary) AS average_salary
FROM department d
INNER JOIN (
    SELECT DISTINCT
        c.department_id,
        i.id,
        i.salary
    FROM course c
    INNER JOIN instructor i ON c.instructor_id = i.id
) x ON d.id = x.department_id
GROUP BY d.id, d.name;

SELECT
    i.name,
    COUNT(c.id) AS total_courses
FROM instructor i
INNER JOIN course c ON i.id = c.instructor_id
GROUP BY i.id, i.name
HAVING COUNT(c.id) > 1;

SELECT
    d.name,
    AVG(c.fee) AS average_fee
FROM department d
INNER JOIN course c ON d.id = c.department_id
GROUP BY d.id, d.name
HAVING AVG(c.fee) > 5000;

SELECT
    c.name AS course_name,
    i.name AS instructor_name
FROM course c
INNER JOIN instructor i ON c.instructor_id = i.id;

SELECT
    c.id,
    c.name AS course_name,
    COUNT(e.id) AS total_learners
FROM course c
LEFT JOIN enrollment e ON c.id = e.course_id
GROUP BY c.id, c.name;

SELECT
    l.name AS learner_name,
    c.name AS course_name
FROM learner l
INNER JOIN enrollment e ON l.id = e.learner_id
INNER JOIN course c ON e.course_id = c.id;

SELECT
    l.id,
    l.name
FROM learner l
LEFT JOIN enrollment e ON l.id = e.learner_id
WHERE e.id IS NULL;

SELECT *
FROM course
WHERE fee = (
    SELECT MAX(fee)
    FROM course
);

SELECT
    d.name AS department_name,
    COUNT(c.id) AS total_courses
FROM department d
INNER JOIN course c ON d.id = c.department_id
GROUP BY d.id, d.name
ORDER BY total_courses DESC
LIMIT 1;

SELECT
    i.id,
    i.name
FROM instructor i
LEFT JOIN course c ON i.id = c.instructor_id
WHERE c.id IS NULL;

SELECT
    SUM(c.fee) AS total_revenue
FROM enrollment e
INNER JOIN course c ON e.course_id = c.id;

SELECT COUNT(*) AS total_learners
FROM learner;

SELECT COUNT(*) AS total_instructors
FROM instructor;

SELECT
    c.name AS course_name,
    d.name AS department_name
FROM course c
INNER JOIN department d ON c.department_id = d.id;

SELECT *
FROM instructor
WHERE salary > 200000;

SELECT *
FROM course
ORDER BY fee DESC;

SELECT
    c.name AS course_name,
    COUNT(e.learner_id) AS learner_count
FROM course c
LEFT JOIN enrollment e ON c.id = e.course_id
GROUP BY c.id, c.name;

SELECT
    l.name,
    COUNT(e.course_id) AS total_courses
FROM learner l
INNER JOIN enrollment e ON l.id = e.learner_id
GROUP BY l.id, l.name
HAVING COUNT(e.course_id) > 1;

SELECT
    c.name AS course_name,
    i.name AS instructor_name
FROM course c
INNER JOIN instructor i ON c.instructor_id = i.id;

SELECT *
FROM enrollment_audit_log;

SELECT *
FROM enrollment_audit_log
ORDER BY id DESC;
