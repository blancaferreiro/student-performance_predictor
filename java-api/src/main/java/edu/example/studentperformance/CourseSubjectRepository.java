package edu.example.studentperformance;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Gestiona las relaciones entre cursos académicos y asignaturasa en MySQL
public class CourseSubjectRepository {

    // Devuelve las asignaturas asociadas a un curso.
    public List<CourseSubject> findByCourseId(int courseId) {

        String sql = "SELECT course_id, subject_id FROM course_subjects WHERE course_id = ?";

        List<CourseSubject> relations = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, courseId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    relations.add(new CourseSubject(
                            result.getInt("course_id"),
                            result.getInt("subject_id")
                    ));
                }
            }

            return relations;

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving course subjects", e);
        }
    }
    // Devuelve las relaciones entre cursos académicos y asignaturas en MySQL
    public boolean exists(int courseId, int subjectId) {

        String sql = "SELECT 1 FROM course_subjects WHERE course_id = ? AND subject_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, courseId);
            statement.setInt(2, subjectId);

            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error checking course subject", e);
        }
    }

    // Asocia una asignatura a un curso
     public CourseSubject create(int courseId, int subjectId) {

        String sql = "INSERT INTO course_subjects (course_id, subject_id) VALUES (?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, courseId);
            statement.setInt(2, subjectId);

            statement.executeUpdate();

            return new CourseSubject(courseId, subjectId);

        } catch (SQLException e) {
            throw new RuntimeException("Error associating subject with course", e);
        }

    }
    
    // Elimina la relación entre un curso y una asignatura
    public boolean delete(int courseId, int subjectId) {

        String sql = "DELETE FROM course_subjects WHERE course_id = ? AND subject_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, courseId);
            statement.setInt(2, subjectId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error removing subject from course", e);
        }
    }
}
