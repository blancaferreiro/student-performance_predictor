package edu.example.studentperformance;

public class Enrollment {
    private int studentId;
    private int subjectId;
    private String academicYear;
    private double studyHours;
    private boolean active = true;
    private Double grade;

    // Constructor vacío, así uso Gson en mis controladores y facilito la deserialización de objetos JSON    
    public Enrollment() {
    }
        
    public Enrollment(int studentId, int subjectId, String academicYear, double studyHours) {
        this.studentId = studentId;
        this.subjectId = subjectId;
        this.academicYear = academicYear;
        this.studyHours = studyHours;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    public double getStudyHours() {
        return studyHours;
    }

    public void setStudyHours(double studyHours) {
        this.studyHours = studyHours;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public Double getGrade() {
        return grade;
    }

    public void setGrade(Double grade) {
        this.grade = grade;
    }

    public EnrollmentId getId() {
        return new EnrollmentId(studentId, subjectId, academicYear);
    }
}
