
package edu.example.studentperformance;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Mantiene las matrículas en memoria y concentra las operaciones de almacenamiento.
 */
public class EnrollmentRepository {

    private final Map<String, Enrollment> enrollments;

    public EnrollmentRepository() {
        enrollments = new HashMap<String, Enrollment>();
    }

    // Genera una clave única para cada matrícula según estudiante, asignatura y curso académico.
    private String createKey(int studentId, int subjectId, String academicYear) {
        return studentId + "-" + subjectId + "-" + academicYear;
    }

    /**
     * Busca una matrícula concreta.
     */
    public Enrollment findByStudentAndSubjectAndYear(
            int studentId, int subjectId, String academicYear) {

        String key = createKey(studentId, subjectId, academicYear);
        return enrollments.get(key);
    }

    /**
     * Devuelve todas las matrículas de un estudiante.
     */
    public List<Enrollment> findByStudentId(int studentId) {
        List<Enrollment> result = new ArrayList<Enrollment>();

        for (Enrollment enrollment : enrollments.values()) {
            if (enrollment.getStudentId() == studentId) {
                result.add(enrollment);
            }
        }

        return result;
    }

    /**
     * Crea una matrícula o actualiza las horas si ya existe.
     */
    public Enrollment assignHours(
            int studentId, int subjectId, String academicYear, double studyHours) {

        String key = createKey(studentId, subjectId, academicYear);

        Enrollment enrollment = enrollments.get(key);

        if (enrollment == null) {
            enrollment = new Enrollment(studentId, subjectId, academicYear, studyHours);
            enrollments.put(key, enrollment);
        } else {
            if (!enrollment.isActive()) {
                return null;
            }

            enrollment.setStudyHours(studyHours);
        }

        return enrollment;
    }

    // Da de baja una matrícula sin eliminarla del repositorio
    public boolean delete(int studentId, int subjectId, String academicYear) {
        Enrollment enrollment = findByStudentAndSubjectAndYear(studentId, subjectId, academicYear);

        if (enrollment == null || !enrollment.isActive()) {
            return false;
        }

        enrollment.setActive(false);
        return true;
    }

    // Da de baja todas las matrículas de un estudiante
    public void deactivateByStudentId(int studentId) {
        for (Enrollment enrollment : enrollments.values()) {
            if (enrollment.getStudentId() == studentId) {
                enrollment.setActive(false);
            }
        }
    }

    // Da de baja todas las matrículas de una asigantura
    public void deactivateBySubjectId(int subjectId) {
        for (Enrollment enrollment : enrollments.values()){
            if (enrollment.getSubjectId() == subjectId){
                enrollment.setActive(false);
            }
        }
    }
}
