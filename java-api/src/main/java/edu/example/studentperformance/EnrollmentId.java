package edu.example.studentperformance;

// Identifica una matrícula mediante su clave primaria compuesta.
// Se utiliza un record para almacenar de forma sencilla los datos de identificación.
public record EnrollmentId(
        int studentId,
        int subjectId,
        String academicYear) {
    
}
