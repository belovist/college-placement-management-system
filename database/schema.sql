-- ============================================================
-- College Placement Management System (CPMS)
-- Complete MySQL Database File
-- Symbiosis Institute of Technology, Pune
-- DBMS Lab — Project Phase 2
-- ============================================================

-- ============================================================
-- SECTION 1: DATABASE
-- ============================================================

CREATE DATABASE IF NOT EXISTS college_placement_cell
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE college_placement_cell;


-- ============================================================
-- SECTION 2: TABLE DEFINITIONS
-- ============================================================

DROP TABLE IF EXISTS applications;
DROP TABLE IF EXISTS placement_drives;
DROP TABLE IF EXISTS companies;
DROP TABLE IF EXISTS students;


CREATE TABLE students (
    id               BIGINT        NOT NULL AUTO_INCREMENT,
    registration_no  VARCHAR(30)   NOT NULL,
    full_name        VARCHAR(120)  NOT NULL,
    email            VARCHAR(120)  NOT NULL,
    phone            VARCHAR(20)   NOT NULL,
    department       VARCHAR(80)   NOT NULL,
    cgpa             DECIMAL(4,2)  NOT NULL,
    backlogs         INT           NOT NULL DEFAULT 0,
    gender           VARCHAR(20)   NOT NULL,
    skills           VARCHAR(255)  NOT NULL,
    resume_url       VARCHAR(255)  NULL,
    placement_status VARCHAR(30)   NOT NULL DEFAULT 'AVAILABLE',
    created_at       TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_students           PRIMARY KEY (id),
    CONSTRAINT uq_students_reg_no    UNIQUE  (registration_no),
    CONSTRAINT uq_students_email     UNIQUE  (email),
    CONSTRAINT chk_students_cgpa     CHECK   (cgpa    BETWEEN 0.00 AND 10.00),
    CONSTRAINT chk_students_backlogs CHECK   (backlogs >= 0),
    CONSTRAINT chk_students_status   CHECK   (placement_status IN ('AVAILABLE','IN PROCESS','PLACED'))
);


CREATE TABLE companies (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    company_name    VARCHAR(140)  NOT NULL,
    location        VARCHAR(120)  NOT NULL,
    branch          VARCHAR(120)  NULL,
    job_role        VARCHAR(140)  NOT NULL,
    package_lpa     DECIMAL(6,2)  NOT NULL,
    min_cgpa        DECIMAL(4,2)  NOT NULL DEFAULT 0.00,
    max_backlogs    INT           NOT NULL DEFAULT 0,
    allowed_gender  VARCHAR(20)   NOT NULL DEFAULT 'Any',
    status          VARCHAR(30)   NOT NULL DEFAULT 'ACTIVE',
    created_at      TIMESTAMP     NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_companies           PRIMARY KEY (id),
    CONSTRAINT chk_companies_pkg      CHECK (package_lpa  >  0),
    CONSTRAINT chk_companies_cgpa     CHECK (min_cgpa     >= 0),
    CONSTRAINT chk_companies_backlogs CHECK (max_backlogs >= 0),
    CONSTRAINT chk_companies_gender   CHECK (allowed_gender IN ('Any','Male','Female')),
    CONSTRAINT chk_companies_status   CHECK (status IN ('ACTIVE','PAUSED','CLOSED'))
);


CREATE TABLE placement_drives (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    company_id    BIGINT       NOT NULL,
    title         VARCHAR(160) NOT NULL,
    drive_date    DATE         NOT NULL,
    duration_days INT          NOT NULL DEFAULT 1,
    mode          VARCHAR(30)  NOT NULL,
    venue         VARCHAR(160) NOT NULL,
    status        VARCHAR(30)  NOT NULL DEFAULT 'OPEN',
    created_at    TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_drives           PRIMARY KEY (id),
    CONSTRAINT fk_drives_company   FOREIGN KEY (company_id)
                                   REFERENCES companies (id)
                                   ON DELETE CASCADE
                                   ON UPDATE CASCADE,
    CONSTRAINT chk_drives_duration CHECK (duration_days > 0),
    CONSTRAINT chk_drives_mode     CHECK (mode IN ('On Campus','Hybrid','Online')),
    CONSTRAINT chk_drives_status   CHECK (status IN ('OPEN','SCHEDULED','ACTIVE','CLOSED'))
);


CREATE TABLE applications (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    student_id       BIGINT       NOT NULL,
    drive_id         BIGINT       NOT NULL,
    applied_on       DATE         NOT NULL,
    status           VARCHAR(30)  NOT NULL DEFAULT 'Applied',
    interview_round  VARCHAR(60)  NOT NULL DEFAULT 'Screening',
    result_notes     VARCHAR(255) NULL,
    created_at       TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_applications   PRIMARY KEY (id),
    CONSTRAINT uq_application    UNIQUE      (student_id, drive_id),
    CONSTRAINT fk_app_student    FOREIGN KEY (student_id)
                                 REFERENCES students (id)
                                 ON DELETE CASCADE
                                 ON UPDATE CASCADE,
    CONSTRAINT fk_app_drive      FOREIGN KEY (drive_id)
                                 REFERENCES placement_drives (id)
                                 ON DELETE CASCADE
                                 ON UPDATE CASCADE,
    CONSTRAINT chk_app_status    CHECK (status IN ('Applied','Shortlisted','Selected','Rejected')),
    CONSTRAINT chk_app_round     CHECK (interview_round <> '')
);


-- ============================================================
-- SECTION 3: SAMPLE DATA
-- ============================================================

INSERT INTO students
    (registration_no, full_name, email, phone, department,
     cgpa, backlogs, gender, skills, resume_url, placement_status)
VALUES
    ('24070122231','Vidhi Gupta','vidhi.gupta@sitpune.edu.in','9876543210','Computer Science',
     9.10,0,'Female','Java, SQL, DSA, Communication','https://example.com/resume/vidhi','AVAILABLE'),

    ('24070122234','Vineet Kumar','vineet.kumar@sitpune.edu.in','9876501234','Computer Science',
     8.70,0,'Male','Java, JDBC, MySQL, Swing, DSA','https://example.com/resume/vineet','AVAILABLE'),

    ('24070122237','Yash Samtani','yash.samtani@sitpune.edu.in','9876509999','Computer Science',
     7.90,1,'Male','Python, SQL, Power BI, Excel','https://example.com/resume/yash','AVAILABLE'),

    ('24070122241','Priya Mehta','priya.mehta@sitpune.edu.in','9823456789','Computer Science',
     9.50,0,'Female','Machine Learning, Python, TensorFlow, Statistics','https://example.com/resume/priya','AVAILABLE'),

    ('24070122245','Rohan Desai','rohan.desai@sitpune.edu.in','9812345678','Computer Science',
     6.80,2,'Male','HTML, CSS, JavaScript, React','https://example.com/resume/rohan','AVAILABLE');


INSERT INTO companies
    (company_name, location, branch, job_role, package_lpa, min_cgpa, max_backlogs, allowed_gender, status)
VALUES
    ('TechVista Labs','Pune','Engineering','Backend Developer Intern',8.50,8.50,0,'Any','ACTIVE'),
    ('FinAxis Analytics','Bengaluru','Analytics','Data Analyst Trainee',7.50,7.50,1,'Any','ACTIVE'),
    ('Nexora Systems','Hyderabad','Product','Software Engineer',12.00,8.00,0,'Any','ACTIVE'),
    ('DataSphere AI','Mumbai','AI/ML','ML Engineer Intern',9.00,9.00,0,'Any','ACTIVE');


INSERT INTO placement_drives
    (company_id, title, drive_date, duration_days, mode, venue, status)
VALUES
    (1,'TechVista April Hiring Drive',DATE_ADD(CURDATE(), INTERVAL 10 DAY),2,'On Campus','Seminar Hall A','OPEN'),
    (2,'FinAxis Screening Day',DATE_ADD(CURDATE(), INTERVAL 14 DAY),1,'Hybrid','Placement Cell Lab','SCHEDULED'),
    (3,'Nexora Campus Connect 2025',DATE_ADD(CURDATE(), INTERVAL 20 DAY),3,'On Campus','Main Auditorium','OPEN'),
    (4,'DataSphere AI Summer Internship',DATE_ADD(CURDATE(), INTERVAL 7 DAY),1,'Online','Microsoft Teams','SCHEDULED');


INSERT INTO applications
    (student_id, drive_id, applied_on, status, interview_round, result_notes)
VALUES
    (1,1,DATE_SUB(CURDATE(), INTERVAL 2 DAY),'Selected','Final HR','Offer released at 8.5 LPA. Joining date: June 1, 2025.'),
    (2,1,DATE_SUB(CURDATE(), INTERVAL 1 DAY),'Shortlisted','Technical Round 1','Cleared online screening test. Technical interview scheduled.'),
    (3,2,CURDATE(),'Applied','Aptitude Test','Waiting for aptitude test slot confirmation.'),
    (4,4,CURDATE(),'Applied','Screening','Resume shortlisted. Online screening pending.'),
    (4,3,CURDATE(),'Shortlisted','Technical Round 1','Cleared resume screening. Technical round scheduled.');

-- Sync placement_status for seed data (triggers handle this going forward)
UPDATE students SET placement_status = 'PLACED'     WHERE id = 1;
UPDATE students SET placement_status = 'IN PROCESS' WHERE id = 2;
UPDATE students SET placement_status = 'IN PROCESS' WHERE id = 3;
UPDATE students SET placement_status = 'IN PROCESS' WHERE id = 4;


-- ============================================================
-- SECTION 4: VIEWS
-- ============================================================

DROP VIEW IF EXISTS v_application_details;
DROP VIEW IF EXISTS v_drive_summary;
DROP VIEW IF EXISTS v_eligible_students;


CREATE VIEW v_application_details AS
SELECT
    a.id              AS application_id,
    s.registration_no,
    s.full_name,
    s.cgpa,
    s.backlogs,
    s.gender,
    s.placement_status,
    c.company_name,
    c.job_role,
    c.package_lpa,
    d.title           AS drive_title,
    DATE_FORMAT(d.drive_date, '%Y-%m-%d') AS drive_date,
    d.mode,
    d.venue,
    DATE_FORMAT(a.applied_on, '%Y-%m-%d') AS applied_on,
    a.status          AS application_status,
    a.interview_round,
    a.result_notes
FROM applications a
JOIN students s         ON s.id = a.student_id
JOIN placement_drives d ON d.id = a.drive_id
JOIN companies c        ON c.id = d.company_id
ORDER BY a.created_at DESC;


CREATE VIEW v_drive_summary AS
SELECT
    d.id             AS drive_id,
    d.title,
    c.company_name,
    c.job_role,
    c.package_lpa,
    DATE_FORMAT(d.drive_date, '%Y-%m-%d') AS drive_date,
    d.mode,
    d.venue,
    d.status         AS drive_status,
    COUNT(a.id)      AS total_applications,
    SUM(CASE WHEN UPPER(a.status) = 'SELECTED'    THEN 1 ELSE 0 END) AS selected_count,
    SUM(CASE WHEN UPPER(a.status) = 'SHORTLISTED' THEN 1 ELSE 0 END) AS shortlisted_count,
    SUM(CASE WHEN UPPER(a.status) = 'REJECTED'    THEN 1 ELSE 0 END) AS rejected_count
FROM placement_drives d
JOIN companies c  ON c.id  = d.company_id
LEFT JOIN applications a ON a.drive_id = d.id
GROUP BY d.id, d.title, c.company_name, c.job_role,
         c.package_lpa, d.drive_date, d.mode, d.venue, d.status;


CREATE VIEW v_eligible_students AS
SELECT
    d.id             AS drive_id,
    d.title          AS drive_title,
    c.company_name,
    c.min_cgpa,
    c.max_backlogs,
    c.allowed_gender,
    s.id             AS student_id,
    s.registration_no,
    s.full_name,
    s.cgpa,
    s.backlogs,
    s.gender,
    s.placement_status
FROM placement_drives d
JOIN companies c ON c.id = d.company_id
JOIN students  s ON s.cgpa     >= c.min_cgpa
                AND s.backlogs  <= c.max_backlogs
                AND (UPPER(c.allowed_gender) = 'ANY' OR c.allowed_gender = s.gender)
WHERE UPPER(d.status) IN ('OPEN','SCHEDULED','ACTIVE')
ORDER BY d.id, s.cgpa DESC;


-- ============================================================
-- SECTION 5: FUNCTIONS
-- ============================================================

DROP FUNCTION IF EXISTS getPlacementRate;
DROP FUNCTION IF EXISTS getEligibleCount;

DELIMITER //

CREATE FUNCTION getPlacementRate()
RETURNS DECIMAL(5,2)
READS SQL DATA
DETERMINISTIC
BEGIN
    DECLARE total_students  INT          DEFAULT 0;
    DECLARE placed_students INT          DEFAULT 0;
    DECLARE rate            DECIMAL(5,2) DEFAULT 0.00;

    SELECT COUNT(*) INTO total_students  FROM students;
    SELECT COUNT(*) INTO placed_students FROM students WHERE UPPER(placement_status) = 'PLACED';

    IF total_students = 0 THEN
        RETURN 0.00;
    END IF;

    SET rate = (placed_students * 100.0) / total_students;
    RETURN rate;
END; //


CREATE FUNCTION getEligibleCount(p_drive_id BIGINT)
RETURNS INT
READS SQL DATA
DETERMINISTIC
BEGIN
    DECLARE v_min_cgpa     DECIMAL(4,2) DEFAULT 0.00;
    DECLARE v_max_backlogs INT          DEFAULT 0;
    DECLARE v_gender       VARCHAR(20)  DEFAULT 'Any';
    DECLARE eligible_count INT          DEFAULT 0;

    SELECT c.min_cgpa, c.max_backlogs, c.allowed_gender
    INTO   v_min_cgpa, v_max_backlogs, v_gender
    FROM   placement_drives d
    JOIN   companies c ON c.id = d.company_id
    WHERE  d.id = p_drive_id
    LIMIT  1;

    SELECT COUNT(*) INTO eligible_count
    FROM   students
    WHERE  cgpa     >= v_min_cgpa
      AND  backlogs <= v_max_backlogs
      AND  (UPPER(v_gender) = 'ANY' OR gender = v_gender);

    RETURN eligible_count;
END; //

DELIMITER ;


-- ============================================================
-- SECTION 6: STORED PROCEDURES
-- ============================================================

DROP PROCEDURE IF EXISTS getStudentApplicationHistory;
DROP PROCEDURE IF EXISTS getDriveEligibilityReport;
DROP PROCEDURE IF EXISTS getDashboardSummary;

DELIMITER //

CREATE PROCEDURE getStudentApplicationHistory(IN p_registration_no VARCHAR(30))
BEGIN
    SELECT
        s.registration_no,
        s.full_name,
        s.cgpa,
        s.placement_status,
        c.company_name,
        c.job_role,
        c.package_lpa,
        d.title                                       AS drive_title,
        DATE_FORMAT(d.drive_date, '%d %b %Y')         AS drive_date,
        DATE_FORMAT(a.applied_on,  '%d %b %Y')        AS applied_on,
        a.status                                      AS application_status,
        a.interview_round,
        COALESCE(a.result_notes, '—')                 AS result_notes
    FROM   applications a
    JOIN   students s         ON s.id  = a.student_id
    JOIN   placement_drives d ON d.id  = a.drive_id
    JOIN   companies c        ON c.id  = d.company_id
    WHERE  s.registration_no = p_registration_no
    ORDER BY a.applied_on DESC;
END; //


CREATE PROCEDURE getDriveEligibilityReport(IN p_drive_id BIGINT)
BEGIN
    SELECT
        s.registration_no,
        s.full_name,
        s.cgpa,
        s.backlogs,
        s.gender,
        c.company_name,
        c.min_cgpa,
        c.max_backlogs,
        c.allowed_gender,
        CASE
            WHEN s.cgpa < c.min_cgpa
                THEN CONCAT('Not Eligible — CGPA ', s.cgpa, ' is below required ', c.min_cgpa)
            WHEN s.backlogs > c.max_backlogs
                THEN CONCAT('Not Eligible — Backlogs ', s.backlogs, ' exceed limit of ', c.max_backlogs)
            WHEN UPPER(c.allowed_gender) <> 'ANY' AND c.allowed_gender <> s.gender
                THEN CONCAT('Not Eligible — Gender mismatch (requires ', c.allowed_gender, ')')
            ELSE 'Eligible'
        END AS eligibility_status
    FROM   students s
    JOIN   placement_drives d ON d.id = p_drive_id
    JOIN   companies c        ON c.id = d.company_id
    ORDER BY eligibility_status ASC, s.cgpa DESC;
END; //


CREATE PROCEDURE getDashboardSummary()
BEGIN
    SELECT
        (SELECT COUNT(*)          FROM students)                                          AS total_students,
        (SELECT COUNT(*)          FROM companies)                                         AS total_companies,
        (SELECT COUNT(*)          FROM placement_drives
         WHERE  UPPER(status) IN ('OPEN','SCHEDULED','ACTIVE'))                          AS active_drives,
        (SELECT COUNT(*)          FROM applications)                                      AS total_applications,
        (SELECT COUNT(*)          FROM students WHERE UPPER(placement_status) = 'PLACED') AS placed_students,
        (SELECT ROUND((COUNT(*) * 100.0) /
                NULLIF((SELECT COUNT(*) FROM students), 0), 2)
         FROM   students WHERE UPPER(placement_status) = 'PLACED')                       AS placement_rate_pct,
        (SELECT COALESCE(MAX(package_lpa), 0) FROM companies WHERE UPPER(status) = 'ACTIVE') AS highest_package_lpa,
        (SELECT COALESCE(MAX(cgpa), 0)        FROM students)                              AS highest_cgpa;
END; //

DELIMITER ;


-- ============================================================
-- SECTION 7: TRIGGERS
-- ============================================================

DROP TRIGGER IF EXISTS after_application_insert;
DROP TRIGGER IF EXISTS after_application_update;
DROP TRIGGER IF EXISTS after_application_delete;

DELIMITER //

CREATE TRIGGER after_application_insert
AFTER INSERT ON applications
FOR EACH ROW
BEGIN
    DECLARE v_selected INT DEFAULT 0;
    DECLARE v_active   INT DEFAULT 0;

    SELECT COUNT(*) INTO v_selected FROM applications
    WHERE  student_id = NEW.student_id AND UPPER(status) = 'SELECTED';

    SELECT COUNT(*) INTO v_active FROM applications
    WHERE  student_id = NEW.student_id AND UPPER(status) IN ('APPLIED','SHORTLISTED');

    IF v_selected > 0 THEN
        UPDATE students SET placement_status = 'PLACED'     WHERE id = NEW.student_id;
    ELSEIF v_active > 0 THEN
        UPDATE students SET placement_status = 'IN PROCESS' WHERE id = NEW.student_id;
    ELSE
        UPDATE students SET placement_status = 'AVAILABLE'  WHERE id = NEW.student_id;
    END IF;
END; //


CREATE TRIGGER after_application_update
AFTER UPDATE ON applications
FOR EACH ROW
BEGIN
    DECLARE v_selected INT DEFAULT 0;
    DECLARE v_active   INT DEFAULT 0;

    SELECT COUNT(*) INTO v_selected FROM applications
    WHERE  student_id = NEW.student_id AND UPPER(status) = 'SELECTED';

    SELECT COUNT(*) INTO v_active FROM applications
    WHERE  student_id = NEW.student_id AND UPPER(status) IN ('APPLIED','SHORTLISTED');

    IF v_selected > 0 THEN
        UPDATE students SET placement_status = 'PLACED'     WHERE id = NEW.student_id;
    ELSEIF v_active > 0 THEN
        UPDATE students SET placement_status = 'IN PROCESS' WHERE id = NEW.student_id;
    ELSE
        UPDATE students SET placement_status = 'AVAILABLE'  WHERE id = NEW.student_id;
    END IF;

    IF OLD.student_id <> NEW.student_id THEN
        SET v_selected = 0;
        SET v_active   = 0;

        SELECT COUNT(*) INTO v_selected FROM applications
        WHERE  student_id = OLD.student_id AND UPPER(status) = 'SELECTED';

        SELECT COUNT(*) INTO v_active FROM applications
        WHERE  student_id = OLD.student_id AND UPPER(status) IN ('APPLIED','SHORTLISTED');

        IF v_selected > 0 THEN
            UPDATE students SET placement_status = 'PLACED'     WHERE id = OLD.student_id;
        ELSEIF v_active > 0 THEN
            UPDATE students SET placement_status = 'IN PROCESS' WHERE id = OLD.student_id;
        ELSE
            UPDATE students SET placement_status = 'AVAILABLE'  WHERE id = OLD.student_id;
        END IF;
    END IF;
END; //


CREATE TRIGGER after_application_delete
AFTER DELETE ON applications
FOR EACH ROW
BEGIN
    DECLARE v_selected INT DEFAULT 0;
    DECLARE v_active   INT DEFAULT 0;

    SELECT COUNT(*) INTO v_selected FROM applications
    WHERE  student_id = OLD.student_id AND UPPER(status) = 'SELECTED';

    SELECT COUNT(*) INTO v_active FROM applications
    WHERE  student_id = OLD.student_id AND UPPER(status) IN ('APPLIED','SHORTLISTED');

    IF v_selected > 0 THEN
        UPDATE students SET placement_status = 'PLACED'     WHERE id = OLD.student_id;
    ELSEIF v_active > 0 THEN
        UPDATE students SET placement_status = 'IN PROCESS' WHERE id = OLD.student_id;
    ELSE
        UPDATE students SET placement_status = 'AVAILABLE'  WHERE id = OLD.student_id;
    END IF;
END; //

DELIMITER ;
