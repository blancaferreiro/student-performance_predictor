CREATE TABLE IF NOT EXISTS students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    study_hours DOUBLE NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS subjects (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    difficulty ENUM('FACIL', 'MEDIA', 'DIFICIL') NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS enrollments (
    student_id INT NOT NULL,
    subject_id INT NOT NULL,
    academic_year VARCHAR(20) NOT NULL,
    study_hours DOUBLE NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,

    PRIMARY KEY (student_id, subject_id, academic_year),

    CONSTRAINT fk_enrollment_student
        FOREIGN KEY (student_id) REFERENCES students(id),

    CONSTRAINT fk_enrollment_subject
        FOREIGN KEY (subject_id) REFERENCES subjects(id)
);