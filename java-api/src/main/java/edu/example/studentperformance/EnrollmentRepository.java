
package edu.example.studentperformance;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Mantiene las matrículas y concentra las operaciones de almacenamiento
 * mediante consultas a la base de datos MySQL.
 */
public class EnrollmentRepository {

    /**
     * Busca una matrícula concreta mediante el estudiante,
     * la asignatura y el curso académico.
     */
    public Enrollment findByStudentAndSubjectAndYear(
            int studentId, int subjectId, String academicYear) {

        String sql = "SELECT * FROM enrollments "
                   + "WHERE student_id = ? AND subject_id = ? AND academic_year = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);
            statement.setInt(2, subjectId);
            statement.setString(3, academicYear);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    Enrollment enrollment = new Enrollment(
                        result.getInt("student_id"),
                        result.getInt("subject_id"),
                        result.getString("academic_year"),
                        result.getDouble("study_hours")
                    );

                    enrollment.setActive(result.getBoolean("active"));
                    enrollment.setGrade(result.getObject("grade", Double.class));
                    return enrollment;
                }
            }

            return null;

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving enrollment", e);
        }
    }

    /**
     * Devuelve todas las matrículas de un estudiante,
     * tanto activas como inactivas.
     */
    public List<Enrollment> findByStudentId(int studentId) {
        List<Enrollment> enrollments = new ArrayList<>();

        String sql = "SELECT * FROM enrollments WHERE student_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);

            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    Enrollment enrollment = new Enrollment(
                        result.getInt("student_id"),
                        result.getInt("subject_id"),
                        result.getString("academic_year"),
                        result.getDouble("study_hours")
                    );

                    enrollment.setActive(result.getBoolean("active"));
                    enrollment.setGrade(result.getObject("grade", Double.class));
                    enrollments.add(enrollment);
                }
            }

            return enrollments;

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving student enrollments", e);
        }
    }

    /**
     * Crea una matrícula o actualiza las horas si ya existe.
     * No permite modificar una matrícula que esté inactiva.
     */
    public Enrollment assignHours(
            int studentId, int subjectId, String academicYear, double studyHours) {

        Enrollment enrollment = findByStudentAndSubjectAndYear(
            studentId, subjectId, academicYear
        );

        if (enrollment == null) {
            String sql = "INSERT INTO enrollments "
                       + "(student_id, subject_id, academic_year, study_hours, active) "
                       + "VALUES (?, ?, ?, ?, TRUE)";

            try (Connection connection = DatabaseConnection.getConnection();
                 PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, studentId);
                statement.setInt(2, subjectId);
                statement.setString(3, academicYear);
                statement.setDouble(4, studyHours);

                statement.executeUpdate();

                return new Enrollment(studentId, subjectId, academicYear, studyHours);

            } catch (SQLException e) {
                throw new RuntimeException("Error creating enrollment", e);
            }
        }

        if (!enrollment.isActive()) {
            return null;
        }

        String sql = "UPDATE enrollments SET study_hours = ? "
                   + "WHERE student_id = ? AND subject_id = ? AND academic_year = ? "
                   + "AND active = TRUE";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setDouble(1, studyHours);
            statement.setInt(2, studentId);
            statement.setInt(3, subjectId);
            statement.setString(4, academicYear);

            statement.executeUpdate();

            enrollment.setStudyHours(studyHours);
            return enrollment;

        } catch (SQLException e) {
            throw new RuntimeException("Error updating enrollment hours", e);
        }
    }

    /**
     * Añade o modifica la nota de una matrícula concreta.
     */
    public boolean updateGrade(
            int studentId, int subjectId, String academicYear, Double grade) {

        String sql = "UPDATE enrollments SET grade = ? "
                + "WHERE student_id = ? AND subject_id = ? "
                + "AND academic_year = ?";

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            if (grade == null) {
                statement.setNull(1, java.sql.Types.DOUBLE);
            } else {
                statement.setDouble(1, grade);
            }

            statement.setInt(2, studentId);
            statement.setInt(3, subjectId);
            statement.setString(4, academicYear);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error updating enrollment grade", e);
        }
    }

    /**
     * Da de baja una matrícula sin eliminarla de la base de datos.
     */
    public boolean delete(int studentId, int subjectId, String academicYear) {
        String sql = "UPDATE enrollments SET active = FALSE "
                   + "WHERE student_id = ? AND subject_id = ? "
                   + "AND academic_year = ? AND active = TRUE";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);
            statement.setInt(2, subjectId);
            statement.setString(3, academicYear);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting enrollment", e);
        }
    }

    /**
     * Da de baja todas las matrículas de un estudiante
     * sin eliminar sus registros históricos.
     */
    public void deactivateByStudentId(int studentId) {
        String sql = "UPDATE enrollments SET active = FALSE WHERE student_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, studentId);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error deactivating student enrollments", e);
        }
    }

    /**
     * Da de baja todas las matrículas de una asignatura
     * sin eliminar sus registros históricos.
     */
    public void deactivateBySubjectId(int subjectId) {
        String sql = "UPDATE enrollments SET active = FALSE WHERE subject_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, subjectId);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error deactivating subject enrollments", e);
        }
    }
}
