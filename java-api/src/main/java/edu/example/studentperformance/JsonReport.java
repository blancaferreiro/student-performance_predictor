package edu.example.studentperformance;

import java.util.List;

// Representa una solicitud de informe académico en formato JSON.
public class JsonReport extends AcademicReport {
    
    public JsonReport(
            int studentId,
            String studentName,
            List<ReportEnrollment> enrollments) {

        super(studentId, studentName, enrollments);
    }

    @Override
    public String getFormat() {
        return "JSON";
    }
}
