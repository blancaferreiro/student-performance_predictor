
package edu.example.studentperformance;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

// Gestiona el almacenamiento de las notificaciones académicas
public class NotificationRepository {
    
    // Guarda una notificación en la BD.
    public void create(AcademicEvent event) {

        String sql = "INSERT INTO notifications "
                + "(event_type, student_id, description, timestamp, subject_id, academic_year, grade) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, event.type());
            statement.setInt(2, event.studentId());
            statement.setString(3, event.description());
            statement.setTimestamp(4, Timestamp.valueOf(event.timestamp()));

            if (event.subjectId() == null) {
                statement.setNull(5, java.sql.Types.INTEGER);
            } else {
                statement.setInt(5, event.subjectId());
            }

            statement.setString(6, event.academicYear());

            if (event.grade() == null) {
                statement.setNull(7, java.sql.Types.DOUBLE);
            } else {
                statement.setDouble(7, event.grade());
            }

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error creating notification", e);
        }
    }

    // Recupera todas las notificaciones, de más reciente a más antigua.
    public List<AcademicEvent> findAll() {

        List<AcademicEvent> notifications = new ArrayList<>();

        String sql = "SELECT * FROM notifications ORDER BY timestamp DESC, id DESC";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Integer subjectId = result.getObject("subject_id", Integer.class);
                Double grade = result.getObject("grade", Double.class);

                AcademicEvent event = new AcademicEvent(
                        result.getString("event_type"),
                        result.getInt("student_id"),
                        result.getString("description"),
                        result.getTimestamp("timestamp").toLocalDateTime(),
                        subjectId,
                        result.getString("academic_year"),
                        grade
                );

                notifications.add(event);
            }

            return notifications;

        } catch (SQLException e) {
            throw new RuntimeException("Error retrieving notifications", e);
        }
    }
}

