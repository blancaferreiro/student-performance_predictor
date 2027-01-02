-- Tabla de estudiantes
CREATE TABLE IF NOT EXISTS students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    study_hours DOUBLE NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

-- Tabla de asignaturas
CREATE TABLE IF NOT EXISTS subjects (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    difficulty ENUM('FACIL', 'MEDIA', 'DIFICIL') NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

-- Tabla de cursos académicos
CREATE TABLE IF NOT EXISTS courses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(20) NOT NULL UNIQUE,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,

    CONSTRAINT chk_course_dates
        CHECK (end_date > start_date)
);

-- Tabla intermedia entre cursos y asignaturas
CREATE TABLE IF NOT EXISTS course_subjects (
    course_id INT NOT NULL,
    subject_id INT NOT NULL,

    PRIMARY KEY (course_id, subject_id),

    CONSTRAINT fk_course_subject_course
        FOREIGN KEY (course_id) REFERENCES courses(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_course_subject_subject
        FOREIGN KEY (subject_id) REFERENCES subjects(id)
        ON DELETE RESTRICT
);

-- Tabla de matrículas
CREATE TABLE IF NOT EXISTS enrollments (
    student_id INT NOT NULL,
    subject_id INT NOT NULL,
    academic_year VARCHAR(20) NOT NULL,
    study_hours DOUBLE NOT NULL,
    grade DOUBLE NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,

    PRIMARY KEY (student_id, subject_id, academic_year),

    CONSTRAINT fk_enrollment_student
        FOREIGN KEY (student_id) REFERENCES students(id),

    CONSTRAINT fk_enrollment_subject
        FOREIGN KEY (subject_id) REFERENCES subjects(id),

    CONSTRAINT fk_enrollment_course
        FOREIGN KEY (academic_year) REFERENCES courses(name)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

-- Tabla de notificaciones académicas
CREATE TABLE IF NOT EXISTS notifications (
    id INT AUTO_INCREMENT PRIMARY KEY,
    event_type VARCHAR(30) NOT NULL,
    student_id INT NOT NULL,
    description TEXT NOT NULL,
    timestamp DATETIME NOT NULL,
    subject_id INT NULL,
    academic_year VARCHAR(20) NULL,
    grade DOUBLE NULL
);
