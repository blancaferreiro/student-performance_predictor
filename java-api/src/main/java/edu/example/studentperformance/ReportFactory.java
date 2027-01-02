package edu.example.studentperformance;

import java.util.List;

// Factoría encargada de crear informes académicos según el formato solicitado.
public class ReportFactory {
    
    public static AcademicReport createReport(
            String format,
            int studentId,
            String studentName,
            List<ReportEnrollment> enrollments) {

        if (format == null) {
            throw new IllegalArgumentException("Report format cannot be null");
        }

        String normalizedFormat = format.trim().toUpperCase();

        switch (normalizedFormat) {
            case "CSV":
                return new CsvReport(studentId, studentName, enrollments);

            case "JSON":
                return new JsonReport(studentId, studentName, enrollments);

            default:
                throw new IllegalArgumentException(
                    "Unsupported report format: " + format
                );
        }
    }
}
