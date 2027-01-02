
package edu.example.studentperformance;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    public static Connection getConnection() throws SQLException {

        AppConfig config = AppConfig.getInstance();

        String url = config.getJdbcUrl();
        String user = config.getDbUser();
        String password = config.getDbPassword();

        return DriverManager.getConnection(url, user, password);
    }
}
