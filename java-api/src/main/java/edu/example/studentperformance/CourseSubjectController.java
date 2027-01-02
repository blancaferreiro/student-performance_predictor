package edu.example.studentperformance;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.io.InputStreamReader;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

// Controladodr HTTP que gestiona las asiganturas asociadas a cada curso 
public class CourseSubjectController implements HttpHandler{

    private final CourseSubjectService service;
    private final Gson gson;
    
    public CourseSubjectController(CourseSubjectService service) {
        this.service = service;
        this.gson = new Gson();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        try {
            routeRequest(exchange);

        } catch (NumberFormatException exception) {
            sendError(exchange, 400, "Invalid identifier");

        } catch (IllegalStateException exception) {
            sendError(exchange, 409, exception.getMessage());
        }
    }

    // Identifica la ruta y decide qué operación ejecutar
    private void routeRequest(HttpExchange exchange) throws IOException {

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        String[] parts = path.split("/");

        // GET o POST /courses/{courseId}/subjects
        if (parts.length == 4 && "subjects".equals(parts[3])) {

            int courseId = Integer.parseInt(parts[2]);

            if (courseId <= 0) {
                sendError(exchange, 400, "Invalid course identifier");
                return;
            }

            handleCourseSubjects(exchange, method, courseId);
            return;
        }

        // DELETE /courses/{courseId}/subjects/{subjectId}
        if (parts.length == 5 && "subjects".equals(parts[3])) {

            int courseId = Integer.parseInt(parts[2]);
            int subjectId = Integer.parseInt(parts[4]);

            if (courseId <= 0 || subjectId <= 0) {
                sendError(exchange, 400, "Invalid identifier");
                return;
            }

            handleCourseSubject(exchange, method, courseId, subjectId);
            return;
        }

        sendError(exchange, 404, "Route not found");
    }

    // Consulta o añade asignatura a un curso
    private void handleCourseSubjects(
            HttpExchange exchange, String method, int courseId) throws IOException {

        if ("GET".equals(method)) {

            List<CourseSubject> relations = service.getSubjectByCourse(courseId);

            if (relations == null) {
                sendError(exchange, 404, "Course not found");
                return;
            }

            sendJson(exchange, 200, gson.toJson(relations));
            return;
        }

        if ("POST".equals(method)) {
            CourseSubject input;
            try (InputStreamReader reader = new InputStreamReader(
                    exchange.getRequestBody(), StandardCharsets.UTF_8)) {
                input = gson.fromJson(reader, CourseSubject.class);
            }
            if (input == null) {
                sendError(exchange, 400, "Invalid course subject data");
                return;
            }

            CourseSubject created = service.addSubjectToCourse(
                    courseId, input.getSubjectId());

            if (created == null) {
                sendError(exchange, 400, "Invalid course or subject");
                return;
            }

            sendJson(exchange, 201, gson.toJson(created));
            return;
        }

        sendError(exchange, 405, "Method not allowed");
    }

    // Elimina la asociación entre un curso y una asignatura
    private void handleCourseSubject(
            HttpExchange exchange, String method,
            int courseId, int subjectId) throws IOException {

        if ("DELETE".equals(method)) {

            boolean deleted = service.removeSubjectFromCourse(courseId, subjectId);

            if (!deleted) {
                sendError(exchange, 404, "Course subject relation not found");
                return;
            }

            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }

        sendError(exchange, 405, "Method not allowed");
    }

    private void sendError(
            HttpExchange exchange, int status, String message) throws IOException {

        JsonObject error = new JsonObject();
        error.addProperty("error", message);

        sendJson(exchange, status, gson.toJson(error));
    }

    private void sendJson(
            HttpExchange exchange, int status, String json) throws IOException {

        byte[] body = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=utf-8");

        exchange.sendResponseHeaders(status, body.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }
}
