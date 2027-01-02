package edu.example.studentperformance;

import java.sql.Connection;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Clase encargada de acceder a la BD, gestiona los cursos académicos
public class CourseRepository implements Repository<Course, Integer> {
    
    // Obtiene todos los cursos académicos.
    @Override
    public List<Course> findAll() {

        String sql = "SELECT * FROM courses";
        List<Course> courses = new ArrayList<>();
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Course course = new Course(resultSet.getInt("id"), resultSet.getString("name"), resultSet.getDate("start_date").toString(), resultSet.getDate("end_date").toString());
                courses.add(course);
            }
            return courses;
        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving courses", e);
        }
    }

    // Busca un curso académico por su identificador.
    @Override
    public Course findById(Integer id) {
        String sql = "SELECT * FROM courses WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new Course( resultSet.getInt("id"), resultSet.getString("name"), resultSet.getDate("start_date").toString(), resultSet.getDate("end_date").toString());
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving course", e);
        }
    }

    // Busca un curso por su nombre.
    public Course findByName(String name) {
        String sql = "SELECT * FROM courses WHERE LOWER(TRIM(name)) = LOWER(TRIM(?))";
        try (Connection connection = DatabaseConnection.getConnection(); PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return new Course(resultSet.getInt("id"), resultSet.getString("name"), resultSet.getDate("start_date").toString(), resultSet.getDate("end_date").toString());
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error searching course", e);
        }
    }

    // Registra un nuevo curso académico. MySQL genera automáticamente su identificador.
    @Override
    public Course create(Course course) {
        String sql = "INSERT INTO courses (name, start_date, end_date) VALUES (?, ?, ?)";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, course.getName());
            statement.setDate(2, java.sql.Date.valueOf(course.getStartDate()));
            statement.setDate(3, java.sql.Date.valueOf(course.getEndDate()));
            statement.executeUpdate();
            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    course.setId(generatedKeys.getInt(1));
                }
            }
            return course;
        } catch (SQLException e) {
            throw new RuntimeException("Error creating course", e);
        }
    }

    // Modifica los datos de un curso académico.
    @Override
    public Course update(Integer id, Course course) {
        String sql = "UPDATE courses SET name = ?, start_date = ?, end_date = ? WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, course.getName());
            statement.setDate(2, java.sql.Date.valueOf(course.getStartDate()));
            statement.setDate(3, java.sql.Date.valueOf(course.getEndDate()));
            statement.setInt(4, id);
            int rowsUpdated = statement.executeUpdate();
            if (rowsUpdated == 0) {
                return null;
            }
            course.setId(id);
            return course;
        } catch (SQLException e) {
            throw new RuntimeException("Error updating course", e);
        }
    }

    // Elimina un curso académico. MySQL impedirá eliminarlo si tiene matrículas asociadas.
    @Override
    public boolean delete(Integer id) {
        String sql = "DELETE FROM courses WHERE id = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting course", e);
        }
    }
}
