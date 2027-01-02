package edu.example.studentperformance;


// Centraliza la configuación de la app. Implementa el patrón Singleton para garantizar que existe una única instancia
public class AppConfig {
    
    private static final AppConfig INSTANCE = new AppConfig();

    private final String jdbcUrl;
    private final String dbUser;
    private final String dbPassword;
    private final String predictionServiceUrl;
    private final String reportServiceUrl;

    // Constructor privado: impide crear instancias desde otras clases.
    private AppConfig() {

        jdbcUrl = System.getenv("JDBC_URL");
        dbUser = System.getenv("DB_USER");
        dbPassword = System.getenv("DB_PASSWORD");

        predictionServiceUrl = getEnvOrDefault(
                "PYTHON_SERVICE_URL",
                "http://localhost:8000"
        );

        reportServiceUrl = getEnvOrDefault(
                "REPORT_SERVICE_URL",
                "http://localhost:8001"
        );
    }

    // Devuelve la única instancia de AppConfig.
    public static AppConfig getInstance() {
        return INSTANCE;
    }

    private String getEnvOrDefault(String variable, String defaultValue) {
        String value = System.getenv(variable);

        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }

        return value;
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }

    public String getDbUser() {
        return dbUser;
    }

    public String getDbPassword() {
        return dbPassword;
    }

    public String getPredictionServiceUrl() {
        return predictionServiceUrl;
    }

    public String getReportServiceUrl() {
        return reportServiceUrl;
    }
}
