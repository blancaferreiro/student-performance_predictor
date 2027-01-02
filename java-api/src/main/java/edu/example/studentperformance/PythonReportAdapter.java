package edu.example.studentperformance;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.Gson;

// Adaptador que transforma los informes Java al formato esperado por Python
public class PythonReportAdapter implements ReportGenerator {
    
    private final PythonReportClient reportClient;
    private final Gson gson;

    public PythonReportAdapter(PythonReportClient reportClient) {
        this.reportClient = reportClient;
        this.gson = new Gson();
    }

    @Override
    public String generateReport(AcademicReport report) {

        // Creamos la estructura que espera Python.
        JsonObject data = new JsonObject();

        // Datos del estudiante.
        JsonObject student = new JsonObject();
        student.addProperty("id", report.getStudentId());
        student.addProperty("name", report.getStudentName());

        data.add("student", student);

        // Matrículas del estudiante.
        JsonArray records = new JsonArray();

        for (ReportEnrollment enrollment : report.getEnrollments()) {

            JsonObject record = new JsonObject();

            record.addProperty("name", enrollment.getSubjectName());
            record.addProperty("academic_year", enrollment.getAcademicYear());
            record.addProperty("study_hours", enrollment.getStudyHours());
            record.addProperty("score", enrollment.getGrade());

            records.add(record);
        }

        data.add("records", records);

        // Enviamos los datos transformados al microservicio Python.
        try {
            return reportClient.generateReport(
                    report.getFormat(),
                    gson.toJson(data)
            );

        } catch (Exception e) {
            throw new RuntimeException(
                    "Could not generate academic report",
                    e
            );
        }
    }
}
