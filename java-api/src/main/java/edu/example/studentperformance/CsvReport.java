package edu.example.studentperformance;

import java.util.List;

// Representa una solicitud de infomre académico en formato CSV.
// extends AcademicReport: hereda los datos comunes.
public class CsvReport extends AcademicReport{
    
    public CsvReport(
            int studentId,
            String studentName,
            List<ReportEnrollment> enrollments) {

        super(studentId, studentName, enrollments);
    }

    @Override
    public String getFormat() {
        return "CSV";
    }
}
