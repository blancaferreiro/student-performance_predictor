package edu.example.studentperformance;

// Representa una matrícula de un informe académico
public class ReportEnrollment {

    private String subjectName;
    private String academicYear;
    private double studyHours;
    private Double grade;

    public ReportEnrollment(
            String subjectName,
            String academicYear,
            double studyHours,
            Double grade) {

        this.subjectName = subjectName;
        this.academicYear = academicYear;
        this.studyHours = studyHours;
        this.grade = grade;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public double getStudyHours() {
        return studyHours;
    }

    public Double getGrade() {
        return grade;
    }
}
