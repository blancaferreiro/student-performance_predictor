package edu.example.studentperformance;


// Representa la relación entre un curso académico y una asignatura
public class CourseSubject {
    
    private int courseId;
    private int subjectId;

    // Constructor vacío necesario para Gson
    public CourseSubject(){

    }

    // Constructor para crear una relación entre curso y asigantura
    public CourseSubject(int courseId, int subjectId) {
        this.courseId = courseId;
        this.subjectId = subjectId;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }
}
