CREATE TABLE IF NOT EXISTS students (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    registration_no VARCHAR(30) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    department VARCHAR(80) NOT NULL,
    cgpa DECIMAL(4,2) NOT NULL,
    backlogs INT NOT NULL DEFAULT 0,
    gender VARCHAR(20) NOT NULL,
    skills VARCHAR(255) NOT NULL,
    resume_url VARCHAR(255),
    placement_status VARCHAR(30) NOT NULL DEFAULT 'AVAILABLE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS companies (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    company_name VARCHAR(140) NOT NULL,
    location VARCHAR(120) NOT NULL,
    branch VARCHAR(120),
    job_role VARCHAR(140) NOT NULL,
    package_lpa DECIMAL(6,2) NOT NULL,
    min_cgpa DECIMAL(4,2) NOT NULL DEFAULT 0.00,
    max_backlogs INT NOT NULL DEFAULT 0,
    allowed_gender VARCHAR(20) NOT NULL DEFAULT 'Any',
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS placement_drives (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    company_id BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    drive_date DATE NOT NULL,
    duration_days INT NOT NULL DEFAULT 1,
    mode VARCHAR(30) NOT NULL,
    venue VARCHAR(160) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_drive_company
        FOREIGN KEY (company_id) REFERENCES companies (id)
        ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS applications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    drive_id BIGINT NOT NULL,
    applied_on DATE NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'Applied',
    interview_round VARCHAR(60) NOT NULL DEFAULT 'Screening',
    result_notes VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_application UNIQUE (student_id, drive_id),
    CONSTRAINT fk_application_student
        FOREIGN KEY (student_id) REFERENCES students (id)
        ON DELETE CASCADE,
    CONSTRAINT fk_application_drive
        FOREIGN KEY (drive_id) REFERENCES placement_drives (id)
        ON DELETE CASCADE
);
