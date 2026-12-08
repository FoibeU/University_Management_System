-- Run once:  psql -U postgres -c "CREATE DATABASE university_db;"
-- Then:      psql -U postgres -d university_db -f sql/schema.sql

DROP TABLE IF EXISTS enrollments;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS students;

CREATE TABLE students (
    id            SERIAL PRIMARY KEY,
    first_name    VARCHAR(50)  NOT NULL,
    last_name     VARCHAR(50)  NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    student_type  VARCHAR(20)  NOT NULL CHECK (student_type IN ('UNDERGRADUATE', 'GRADUATE')),
    year_level    INT CHECK (year_level BETWEEN 1 AND 4),   -- undergraduates only
    thesis_topic  VARCHAR(200)                              -- graduates only
);

CREATE TABLE courses (
    id        SERIAL PRIMARY KEY,
    code      VARCHAR(10)  NOT NULL UNIQUE,
    title     VARCHAR(100) NOT NULL,
    credits   INT NOT NULL CHECK (credits BETWEEN 1 AND 10),
    capacity  INT NOT NULL CHECK (capacity > 0)
);

CREATE TABLE enrollments (
    id          SERIAL PRIMARY KEY,
    student_id  INT NOT NULL REFERENCES students(id) ON DELETE CASCADE,
    course_id   INT NOT NULL REFERENCES courses(id)  ON DELETE CASCADE,
    grade       NUMERIC(3, 2) CHECK (grade BETWEEN 0 AND 4),   -- NULL = not graded yet
    UNIQUE (student_id, course_id)
);

-- Sample data
INSERT INTO students (first_name, last_name, email, student_type, year_level, thesis_topic) VALUES
    ('Aline',   'Uwase',    'aline@student.rw',   'UNDERGRADUATE', 2, NULL),
    ('Patrick', 'Mugisha',  'patrick@student.rw', 'UNDERGRADUATE', 3, NULL),
    ('Diane',   'Ingabire', 'diane@student.rw',   'GRADUATE',      NULL, 'Machine learning');

INSERT INTO courses (code, title, credits, capacity) VALUES
    ('CS101', 'Introduction to Java',  4, 30),
    ('MA110', 'Discrete Mathematics',  3, 30),
    ('IS301', 'Database Systems',      3, 25),
    ('CS201', 'Data Structures',       4, 30);

INSERT INTO enrollments (student_id, course_id, grade) VALUES
    (1, 1, 4.0), (1, 2, 3.3),
    (2, 3, NULL),
    (3, 1, 4.0), (3, 3, 2.3);
