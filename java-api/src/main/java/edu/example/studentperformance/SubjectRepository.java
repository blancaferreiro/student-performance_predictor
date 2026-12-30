
package edu.example.studentperformance;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Mantiene las asignaturas y concentra las operaciones de almacenamiento
 * mediante consultas a la base de datos MySQL.
 */
public class SubjectRepository {

    /**
     * Devuelve todas las asignaturas almacenadas en MySQL.
     */
    public List<Subject> findAll() {
        List<Subject> subjects = new ArrayList<>();

        String sql = "SELECT * FROM subjects";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                Subject subject = new Subject(
                    result.getInt("id"),
                    result.getString("name"),
                    Difficulty.valueOf(result.getString("difficulty"))
                );

                subject.setActive(result.getBoolean("active"));
                subjects.add(subject);
            }

            return subjects;

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving subjects", e);
        }
    }

    /**
     * Busca una asignatura por su identificador.
     * Devuelve null si no existe.
     */
    public Subject findById(int id) {
        String sql = "SELECT * FROM subjects WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    Subject subject = new Subject(
                        result.getInt("id"),
                        result.getString("name"),
                        Difficulty.valueOf(result.getString("difficulty"))
                    );

                    subject.setActive(result.getBoolean("active"));
                    return subject;
                }
            }

            return null;

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving subject", e);
        }
    }

    /**
     * Busca una asignatura por su nombre.
     * La comparación no distingue entre mayúsculas y minúsculas
     * y elimina los espacios exteriores.
     */
    public Subject findByName(String name) {
        String sql = "SELECT * FROM subjects WHERE LOWER(TRIM(name)) = LOWER(TRIM(?))";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    Subject subject = new Subject(
                        result.getInt("id"),
                        result.getString("name"),
                        Difficulty.valueOf(result.getString("difficulty"))
                    );

                    subject.setActive(result.getBoolean("active"));
                    return subject;
                }
            }

            return null;

        } catch (SQLException e) {
            throw new RuntimeException("Error searching subject by name", e);
        }
    }

    /**
     * Registra una nueva asignatura.
     * MySQL genera automáticamente su identificador.
     */
    public Subject create(Subject subject) {
        String sql = "INSERT INTO subjects (name, difficulty, active) VALUES (?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, subject.getName());
            statement.setString(2, subject.getDifficulty().name());
            statement.setBoolean(3, subject.isActive());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    subject.setId(keys.getInt(1));
                }
            }

            return subject;

        } catch (SQLException e) {
            throw new RuntimeException("Error creating subject", e);
        }
    }

    /**
     * Actualiza los datos de una asignatura existente.
     * El identificador de la URL prevalece sobre el recibido.
     */
    public Subject update(int id, Subject subject) {
        String sql = "UPDATE subjects SET name = ?, difficulty = ?, active = ? WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, subject.getName());
            statement.setString(2, subject.getDifficulty().name());
            statement.setBoolean(3, subject.isActive());
            statement.setInt(4, id);

            int rowsUpdated = statement.executeUpdate();

            if (rowsUpdated == 0) {
                return null;
            }

            subject.setId(id);
            return subject;

        } catch (SQLException e) {
            throw new RuntimeException("Error updating subject", e);
        }
    }

    /**
     * Da de baja una asignatura sin eliminarla de la base de datos.
     * De esta forma se conserva su historial de matrículas.
     */
    public boolean delete(int id) {
        String sql = "UPDATE subjects SET active = FALSE WHERE id = ? AND active = TRUE";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Error deleting subject", e);
        }
    }
}
