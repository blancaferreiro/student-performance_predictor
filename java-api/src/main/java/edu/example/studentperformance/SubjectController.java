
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

public class SubjectController implements HttpHandler {

    private final SubjectService service;
    private final Gson gson;

    public SubjectController(SubjectService service) {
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
            sendError(exchange, 400, "Invalid subject identifier");
        }
    }

    // Identifica la ruta y decide qué operación ejecutar.
    private void routeRequest(HttpExchange exchange) throws IOException {

        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();

        // Eliminamos la barra final para normalizar la ruta
        if (path.endsWith("/") && path.length() > 1){
            path = path.substring(0, path.length() - 1);
        }
        String[] parts = path.split("/");

        // Comprobamos que la ruta pertenece a /subjects.
        if (parts.length < 2 || !"subjects".equals(parts[1])) {
            sendError(exchange, 404, "Route not found");
            return;
        }

        // GET o POST /subjects
        if (parts.length == 2) {
            handleCollection(exchange, method);
            return;
        }

        // GET, PUT o DELETE /subjects/{id}
        if (parts.length == 3 && !parts[2].isEmpty()) {
            int id = Integer.parseInt(parts[2]);
            if (id <= 0){
                sendError(exchange, 400, "Invalid subject identifier");
                return;
            }
            handleSubject(exchange, method, id);
            return;
        }

        sendError(exchange, 404, "Route not found");
    }

    // Operaciones sobre la colección de asignaturas.
    private void handleCollection(
            HttpExchange exchange,
            String method) throws IOException {

        if ("GET".equals(method)) {
            sendJson(
                    exchange,
                    200,
                    gson.toJson(service.getAllSubjects())
            );
            return;
        }

        if ("POST".equals(method)) {

            Subject input = readSubject(exchange);

            Subject createdSubject = service.createSubject(input);

            if (createdSubject == null) {
                sendError(
                        exchange,
                        400,
                        "Invalid subject data or subject name already exists"
                );
                return;
            }

            sendJson(exchange, 201, gson.toJson(createdSubject));
            return;
        }

        sendError(exchange, 405, "Method not allowed");
    }

    // Operaciones sobre una asignatura concreta.
    private void handleSubject(
            HttpExchange exchange,
            String method,
            int id) throws IOException {

        if ("GET".equals(method)) {

            Subject subject = service.getSubject(id);

            if (subject == null) {
                sendError(exchange, 404, "Subject not found");
                return;
            }

            sendJson(exchange, 200, gson.toJson(subject));
            return;
        }

        if ("PUT".equals(method)) {

            Subject existingSubject = service.getSubject(id);

            if (existingSubject == null) {
                sendError(exchange, 404, "Subject not found");
                return;
            }

            Subject input = readSubject(exchange);
            Subject updatedSubject = service.updateSubject(id, input);

            if (updatedSubject == null) {
                sendError(
                        exchange,
                        400,
                        "Invalid subject data or subject name already exists"
                );
                return;
            }

            sendJson(exchange, 200, gson.toJson(updatedSubject));
            return;
        }

        if ("DELETE".equals(method)) {

            if (!service.deleteSubject(id)) {
                sendError(exchange, 404, "Subject not found");
                return;
            }

            exchange.sendResponseHeaders(204, -1);
            exchange.close();
            return;
        }

        sendError(exchange, 405, "Method not allowed");
    }

    // Lee el JSON recibido y lo convierte en un objeto Subject.
    private Subject readSubject(HttpExchange exchange) throws IOException{
        try (InputStreamReader reader = new InputStreamReader(
                exchange.getRequestBody(),
                StandardCharsets.UTF_8)){
            return gson.fromJson(reader, Subject.class);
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

        try(OutputStream output = exchange.getResponseBody()){
            output.write(body);
        }
        
    }
}
