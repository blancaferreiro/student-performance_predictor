
package edu.example.studentperformance;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentRepository implements Repository<Student, Integer> {

    @Override
    public List<Student> findAll() {
        List<Student> students = new ArrayList<>();

        String sql = "SELECT * FROM students";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                Student student = new Student(
                    result.getInt("id"),
                    result.getString("name"),
                    result.getDouble("study_hours")
                );

                student.setActive(result.getBoolean("active"));
                students.add(student);
            }

            return students;

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving students", e);
        }
    }

    @Override
    public Student findById(Integer id) {
        String sql = "SELECT * FROM students WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    Student student = new Student(
                        result.getInt("id"),
                        result.getString("name"),
                        result.getDouble("study_hours")
                    );

                    student.setActive(result.getBoolean("active"));
                    return student;
                }
            }

            return null;

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving student", e);
        }
    }

    @Override
    public Student create(Student student) {
        String sql = "INSERT INTO students (name, study_hours, active) VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, student.getName());
            statement.setDouble(2, student.getStudyHours());
            statement.setBoolean(3, student.isActive());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    student.setId(keys.getInt(1));
                }
            }

            return student;

        } catch (SQLException e) {
            throw new RuntimeException("Error creating student", e);
        }
    }

    @Override
    public Student update(Integer id, Student student) {
        String sql = "UPDATE students SET name = ?, study_hours = ?, active = ? WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, student.getName());
            statement.setDouble(2, student.getStudyHours());
            statement.setBoolean(3, student.isActive());
            statement.setInt(4, id);

            statement.executeUpdate();

            student.setId(id);
            return student;

        } catch (SQLException e) {
            throw new RuntimeException("Error updating student", e);
        }
    }

    @Override
    public boolean delete(Integer id) {
        String sql = "UPDATE students SET active = FALSE WHERE id = ? AND active = TRUE";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting student", e);
        }
    }
}
