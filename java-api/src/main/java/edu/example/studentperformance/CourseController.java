package edu.example.studentperformance;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLIntegrityConstraintViolationException;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class CourseController implements HttpHandler{
    
    private final CourseService service;
    private final Gson gson;
    private final CourseSubjectController courseSubjectController;
    
    public CourseController(CourseService service, CourseSubjectController courseSubjectController) {
    this.service = service;
        this.gson = new Gson();
        this.courseSubjectController = courseSubjectController;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            routeRequest(exchange);

        } catch (JsonParseException exception) {
            sendError(exchange, 400, "Invalid JSON input");

        } catch (NumberFormatException exception) {
            sendError(exchange, 400, "Invalid course identifier");

        } catch (IllegalStateException exception) {
            sendError(exchange, 409, exception.getMessage());
        }
    }

    // Identifica la ruta y decide qué operación ejecutar.
    private void routeRequest(HttpExchange exchange) throws IOException {

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        // Eliminamos la barra final para normalizar la ruta.
        if (path.endsWith("/") && path.length() > 1) {
            path = path.substring(0, path.length() - 1);
        }

        String[] parts = path.split("/");

        // Comprobamos que la ruta pertenece a /courses.
        if (parts.length < 2 || !"courses".equals(parts[1])) {
            sendError(exchange, 404, "Route not found");
            return;
        }

        // GET o POST /courses
        if (parts.length == 2) {
            handleCollection(exchange, method);
            return;
        }

        // Gestiona las rutas relacionadas con las asignaturas de un curso.
        if (parts.length == 4 && "subjects".equals(parts[3])) {
            courseSubjectController.handle(exchange);
            return;
        }

        if (parts.length == 5 && "subjects".equals(parts[3])) {
            courseSubjectController.handle(exchange);
            return;
        }

        // GET, PUT o DELETE /courses/{id}
        if (parts.length == 3 && !parts[2].isEmpty()) {

            int id = Integer.parseInt(parts[2]);

            if (id <= 0) {
                sendError(exchange, 400, "Invalid course identifier");
                return;
            }

            handleCourse(exchange, method, id);
            return;
        }

        sendError(exchange, 404, "Route not found");
    }

    // Operaciones sobre la colección de cursos.
    private void handleCollection(
            HttpExchange exchange,
            String method) throws IOException {

        if ("GET".equals(method)) {

            sendJson(
                    exchange,
                    200,
                    gson.toJson(service.getAllCourses())
            );
            return;
        }

        if ("POST".equals(method)) {

            Course input = readCourse(exchange);

            Course createdCourse = service.createCourse(input);

            if (createdCourse == null) {
                sendError(exchange, 400, "Invalid course data");
                return;
            }

            sendJson(exchange, 201, gson.toJson(createdCourse));
            return;
        }

        sendError(exchange, 405, "Method not allowed");
    }

    // Operaciones sobre un curso concreto.
    private void handleCourse(
            HttpExchange exchange,
            String method,
            int id) throws IOException {

        if ("GET".equals(method)) {

            Course course = service.getCourse(id);

            if (course == null) {
                sendError(exchange, 404, "Course not found");
                return;
            }

            sendJson(exchange, 200, gson.toJson(course));
            return;
        }

        if ("PUT".equals(method)) {

            Course existingCourse = service.getCourse(id);

            if (existingCourse == null) {
                sendError(exchange, 404, "Course not found");
                return;
            }

            Course input = readCourse(exchange);

            Course updatedCourse = service.updateCourse(id, input);

            if (updatedCourse == null) {
                sendError(exchange, 400, "Invalid course data");
                return;
            }

            sendJson(exchange, 200, gson.toJson(updatedCourse));
            return;
        }

        if ("DELETE".equals(method)) {

            try {

                if (!service.deleteCourse(id)) {
                    sendError(exchange, 404, "Course not found");
                    return;
                }

            } catch (RuntimeException exception) {

                // MySQL impide borrar cursos que tienen matrículas asociadas.
                if (exception.getCause() instanceof SQLIntegrityConstraintViolationException
                        || exception.getMessage().contains("Error deleting course")) {

                    sendError(exchange, 409, "Cannot delete a course with associated enrollments");
                    return;
                }

                throw exception;
            }

            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }

        sendError(exchange, 405, "Method not allowed");
    }

    // Lee el JSON recibido y lo convierte en un objeto Course.
    private Course readCourse(HttpExchange exchange) throws IOException {

        try (InputStreamReader reader = new InputStreamReader(
                exchange.getRequestBody(),
                StandardCharsets.UTF_8)) {

            return gson.fromJson(reader, Course.class);
        }
    }

    // Construye una respuesta de error en formato JSON.
    private void sendError(
            HttpExchange exchange,
            int status,
            String message) throws IOException {

        JsonObject error = new JsonObject();
        error.addProperty("error", message);

        sendJson(exchange, status, gson.toJson(error));
    }

    // Envía una respuesta JSON al cliente.
    private void sendJson(
            HttpExchange exchange,
            int status,
            String json) throws IOException {

        byte[] body = json.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json; charset=utf-8"
        );

        exchange.sendResponseHeaders(status, body.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }
}
