
package edu.example.studentperformance;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Controlador HTTP que gestiona las operaciones relacionadas con las matrículas.
 */
public class EnrollmentController implements HttpHandler {

    private final EnrollmentService service;
    private final Gson gson;

    public EnrollmentController(EnrollmentService service) {
        this.service = service;
        this.gson = new Gson();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            routeRequest(exchange);
        } catch (JsonParseException exception) {
            sendError(exchange, 400, "Invalid JSON input");
        } catch (NumberFormatException exception) {
            sendError(exchange, 400, "Invalid enrollment identifier");
        }
    }

    /**
     * Determina qué operación debe ejecutarse según la ruta y el método HTTP.
     */
    private void routeRequest(HttpExchange exchange) throws IOException {

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        String[] parts = path.split("/");

        // POST /enrollments
        if (parts.length == 2) {
            handleCollection(exchange, method);
            return;
        }

        // GET /enrollments/{studentId}
        if (parts.length == 3) {
            int studentId = Integer.parseInt(parts[2]);
            handleStudentEnrollments(exchange, method, studentId);
            return;
        }

        // GET /enrollments/{studentId}/history
        if (parts.length == 4 && "history".equals(parts[3])) {
            int studentId = Integer.parseInt(parts[2]);
            handleStudentHistory(exchange, method, studentId);
            return;
        }

        // PUT /enrollments/{studentId}/{subjectId}/{academicYear}/grade
        if (parts.length == 6 && "grade".equals(parts[5])) {
            int studentId = Integer.parseInt(parts[2]);
            int subjectId = Integer.parseInt(parts[3]);
            String academicYear = parts[4];

            handleGrade(exchange, method, studentId, subjectId, academicYear);
            return;
        }

        // DELETE /enrollments/{studentId}/{subjectId}/{academicYear}
        if (parts.length == 5) {
            int studentId = Integer.parseInt(parts[2]);
            int subjectId = Integer.parseInt(parts[3]);
            String academicYear = parts[4];

            handleEnrollment(exchange, method, studentId, subjectId, academicYear);
            return;
        }

        sendError(exchange, 404, "Route not found");
    }

    /**
     * Gestiona las operaciones sobre la colección de matrículas.
     *
     * POST /enrollments -> Crear una matrícula o actualizar sus horas.
     */
    private void handleCollection(HttpExchange exchange, String method) throws IOException {

        if ("POST".equals(method)) {

            Enrollment input = readEnrollment(exchange);

            if (input == null) {
                sendError(exchange, 400, "Invalid enrollment data");
                return;
            }

            Enrollment enrollment = service.assignHours(
                    input.getStudentId(),
                    input.getSubjectId(),
                    input.getAcademicYear(),
                    input.getStudyHours()
            );

            if (enrollment == null) {
                sendError(exchange, 400, "Invalid enrollment data");
                return;
            }

            sendJson(exchange, 200, gson.toJson(enrollment));
            return;
        }

        sendError(exchange, 405, "Method not allowed");
    }

    /**
     * Consulta las matrículas activas de un estudiante.
     *
     * GET /enrollments/{studentId}
     */
    private void handleStudentEnrollments(
            HttpExchange exchange, String method, int studentId) throws IOException {

        if ("GET".equals(method)) {

            List<Enrollment> enrollments = service.getActiveEnrollments(studentId);

            sendJson(exchange, 200, gson.toJson(enrollments));
            return;
        }

        sendError(exchange, 405, "Method not allowed");
    }

    /**
     * Consulta todo el historial académico de un estudiante.
     *
     * GET /enrollments/{studentId}/history
     */
    private void handleStudentHistory(
            HttpExchange exchange, String method, int studentId) throws IOException {

        if ("GET".equals(method)) {

            List<Enrollment> enrollments = service.getEnrollmentHistory(studentId);

            sendJson(exchange, 200, gson.toJson(enrollments));
            return;
        }

        sendError(exchange, 405, "Method not allowed");
    }

    /**
     * Añade o modifica la nota de una matrícula.
     *
     * PUT /enrollments/{studentId}/{subjectId}/{academicYear}/grade
     */
    private void handleGrade(
            HttpExchange exchange, String method,
            int studentId, int subjectId, String academicYear) throws IOException {

        if ("PUT".equals(method)) {

            JsonObject input = gson.fromJson(
                    new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8),
                    JsonObject.class
            );

            if (input == null || !input.has("grade")
                    || !input.get("grade").isJsonPrimitive()
                    || !input.getAsJsonPrimitive("grade").isNumber()) {
                sendError(exchange, 400, "Invalid grade");
                return;
            }

            double grade = input.get("grade").getAsDouble();

            boolean updated = service.updateGrade(
                    studentId, subjectId, academicYear, grade
            );

            if (!updated) {
                sendError(exchange, 400, "Invalid grade or enrollment");
                return;
            }

            sendJson(exchange, 200, "{\"message\":\"Grade updated successfully\"}");
            return;
        }

        sendError(exchange, 405, "Method not allowed");
    }

    /**
     * Da de baja una matrícula concreta.
     *
     * DELETE /enrollments/{studentId}/{subjectId}/{academicYear}
     */
    private void handleEnrollment(
            HttpExchange exchange, String method,
            int studentId, int subjectId, String academicYear) throws IOException {

        if ("DELETE".equals(method)) {

            boolean deleted = service.deleteEnrollment(
                    studentId, subjectId, academicYear
            );

            if (!deleted) {
                sendError(exchange, 404, "Enrollment not found");
                return;
            }

            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }

        sendError(exchange, 405, "Method not allowed");
    }

    /**
     * Lee los datos de una matrícula enviados en formato JSON.
     */
    private Enrollment readEnrollment(HttpExchange exchange) throws IOException {

        InputStreamReader reader = new InputStreamReader(
                exchange.getRequestBody(), StandardCharsets.UTF_8
        );

        return gson.fromJson(reader, Enrollment.class);
    }

    /**
     * Envía una respuesta de error en formato JSON.
     */
    private void sendError(HttpExchange exchange, int statusCode, String message)
            throws IOException {

        JsonObject error = new JsonObject();
        error.addProperty("error", message);

        sendJson(exchange, statusCode, gson.toJson(error));
    }

    /**
     * Envía una respuesta JSON con el código HTTP indicado.
     */
    private void sendJson(HttpExchange exchange, int statusCode, String json)
            throws IOException {

        byte[] response = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=utf-8"
        );

        exchange.sendResponseHeaders(statusCode, response.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(response);
        }
    }
}
