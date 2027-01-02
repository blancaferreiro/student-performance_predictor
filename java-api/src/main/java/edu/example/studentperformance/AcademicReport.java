
package edu.example.studentperformance;

import java.util.List;

// Clase abstracta que representa un informe académico. Contiene la información común a todos los formatos.
public abstract class AcademicReport {

    private int studentId;
    private String studentName;
    private List<ReportEnrollment> enrollments;

    public AcademicReport(
            int studentId,
            String studentName,
            List<ReportEnrollment> enrollments) {

        this.studentId = studentId;
        this.studentName = studentName;
        this.enrollments = enrollments;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public List<ReportEnrollment> getEnrollments() {
        return enrollments;
    }

    // Cada tipo de informe debe indicar su formato.
    public abstract String getFormat();
}
