package edu.example.studentperformance;

import java.time.LocalDateTime;

// Representa un acontecimiento académico de la app.
public record AcademicEvent(
        String type,
        int studentId,
        String description,
        LocalDateTime timestamp,
        Integer subjectId,
        String academicYear,
        Double grade
) {
}
