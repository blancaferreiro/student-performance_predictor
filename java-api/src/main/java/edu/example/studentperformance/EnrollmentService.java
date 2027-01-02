package edu.example.studentperformance;

import java.util.ArrayList;
import java.util.List;

/**
 * Contiene las reglas de negocio relacionadas con las matrículas.
 */
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final CourseRepository courseRepository;
    private final CourseSubjectRepository courseSubjectRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                            StudentRepository studentRepository,
                            SubjectRepository subjectRepository,
                            CourseRepository courseRepository,
                            CourseSubjectRepository courseSubjectRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.courseRepository = courseRepository;
        this.courseSubjectRepository = courseSubjectRepository;
    }

    /**
     * Asigna horas de estudio a un estudiante en una asignatura durante un curso académico.
     */
    public Enrollment assignHours(int studentId, int subjectId, String academicYear, double studyHours) {

        Student student = studentRepository.findById(studentId);
        Subject subject = subjectRepository.findById(subjectId);

        // Comprobamos que el estudiante exista y esté activo.
        if (student == null || !student.isActive()) {
            return null;
        }

        // Comprobamos que la asignatura exista y esté activa.
        if (subject == null || !subject.isActive()) {
            return null;
        }

        // Comprobamos que el curso académico sea válido
        if (academicYear == null || academicYear.trim().isEmpty()){
            return null;
        }
        academicYear = academicYear.trim();

        // Comprobamos que el curso académico exista.
        Course course = courseRepository.findByName(academicYear);

        if (course == null) {
            return null;
        }

        // Comprobamos que la asignatura esté asociada al curso.
        if (!courseSubjectRepository.exists(course.getId(), subjectId)) {
            return null;
        }

        // Las horas de estudio no pueden ser negativas.
        if (studyHours < 0) {
            return null;
        }

        Enrollment existingEnrollment =
                enrollmentRepository.findByStudentAndSubjectAndYear(studentId, subjectId, academicYear);

        // No permitimos modificar una matrícula que ya está inactiva.
        if (existingEnrollment != null && !existingEnrollment.isActive()) {
            return null;
        }

        return enrollmentRepository.assignHours(studentId, subjectId, academicYear, studyHours);
    }

    /**
     * Consulta las matrículas activas de un estudiante.
     */
    public List<Enrollment> getActiveEnrollments(int studentId) {

        List<Enrollment> enrollments =
                enrollmentRepository.findByStudentId(studentId);

        List<Enrollment> activeEnrollments = new ArrayList<Enrollment>();

        for (Enrollment enrollment : enrollments) {
            if (enrollment.isActive()) {
                activeEnrollments.add(enrollment);
            }
        }

        return activeEnrollments;
    }

    /**
     * Consulta todo el historial de matrículas de un estudiante,
     * tanto activas como inactivas.
     */
    public List<Enrollment> getEnrollmentHistory(int studentId) {
        return enrollmentRepository.findByStudentId(studentId);
    }

    /**
     * Añade o modifica la nota de una matrícula.
     */
    public boolean updateGrade(
            int studentId, int subjectId, String academicYear, Double grade) {

        // Comprobamos que el curso académico sea válido.
        if (academicYear == null || academicYear.trim().isEmpty()) {
            return false;
        }

        academicYear = academicYear.trim();

        // Comprobamos que la matrícula exista.
        Enrollment enrollment = enrollmentRepository.findByStudentAndSubjectAndYear(
                studentId, subjectId, academicYear
        );

        if (enrollment == null) {
            return false;
        }

        if (!enrollment.isActive()) {
            return false;
        }

        if (grade == null || grade < 0 || grade > 10) {
            return false;
        }

        return enrollmentRepository.updateGrade(
                studentId, subjectId, academicYear, grade
        );
    }

    /**
     * Da de baja una matrícula.
     */
    public boolean deleteEnrollment(int studentId, int subjectId, String academicYear){
        if (academicYear == null || academicYear.trim().isEmpty()) {
            return false;
        }

        return enrollmentRepository.delete(studentId, subjectId, academicYear.trim());
    }
}
