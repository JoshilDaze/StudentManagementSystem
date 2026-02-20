-- ============================================================
--  SIAS - Student Information & Administration System
--  Database Schema
-- ============================================================

CREATE DATABASE IF NOT EXISTS sias_db;
USE sias_db;

-- ── Departments ────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS departments (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    code        VARCHAR(10)  NOT NULL UNIQUE,
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT IGNORE INTO departments (name, code) VALUES
  ('Computer Science',        'CS'),
  ('Information Technology',  'IT'),
  ('Electronics & Comm.',     'EC'),
  ('Mechanical Engineering',  'ME'),
  ('Civil Engineering',       'CE'),
  ('Business Administration', 'BA'),
  ('Mathematics',             'MA'),
  ('Physics',                 'PH');

-- ── Students ───────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS students (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    student_id      VARCHAR(20)  NOT NULL UNIQUE,
    first_name      VARCHAR(50)  NOT NULL,
    last_name       VARCHAR(50)  NOT NULL,
    email           VARCHAR(100) NOT NULL UNIQUE,
    phone           VARCHAR(20),
    date_of_birth   DATE,
    gender          ENUM('Male','Female','Other') DEFAULT 'Male',
    address         TEXT,
    department_id   INT,
    course          VARCHAR(100),
    year_of_study   INT          DEFAULT 1,
    enrollment_date DATE         DEFAULT (CURDATE()),
    cgpa            DECIMAL(4,2) DEFAULT 0.00,
    status          ENUM('Active','Inactive','Graduated','Suspended') DEFAULT 'Active',
    photo_path      VARCHAR(255),
    created_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (department_id) REFERENCES departments(id) ON DELETE SET NULL,
    INDEX idx_student_id   (student_id),
    INDEX idx_name         (last_name, first_name),
    INDEX idx_department   (department_id),
    INDEX idx_status       (status)
);

-- ── Courses ────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS courses (
    id            INT AUTO_INCREMENT PRIMARY KEY,
    course_code   VARCHAR(20)  NOT NULL UNIQUE,
    course_name   VARCHAR(150) NOT NULL,
    credits       INT          DEFAULT 3,
    department_id INT,
    FOREIGN KEY (department_id) REFERENCES departments(id)
);

-- ── Grades ─────────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS grades (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id  INT NOT NULL,
    semester   VARCHAR(20),
    grade      VARCHAR(5),
    marks      DECIMAL(5,2),
    FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    FOREIGN KEY (course_id)  REFERENCES courses(id)  ON DELETE CASCADE
);

-- ── Audit Log ──────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS audit_log (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    action      VARCHAR(50),
    table_name  VARCHAR(50),
    record_id   INT,
    description TEXT,
    performed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
