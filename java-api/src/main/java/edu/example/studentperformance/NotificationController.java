
package edu.example.studentperformance;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSerializer;
import java.time.LocalDateTime;

import java.io.IOException;
import java.io.OutputStream;
import java.util.List;

// Controlador REST para consultar las notificaciones académicas.
public class NotificationController implements HttpHandler {

    private final NotificationRepository notificationRepository;
    private final Gson gson = new GsonBuilder()
        .registerTypeAdapter(
                LocalDateTime.class,
                (JsonSerializer<LocalDateTime>) (date, type, context) ->
                        new JsonPrimitive(date.toString())
        )
        .create();

    public NotificationController(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            sendResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        try {
            List<AcademicEvent> notifications = notificationRepository.findAll();

            sendResponse(exchange, 200, gson.toJson(notifications));

        } catch (RuntimeException e) {
            sendResponse(exchange, 500, "{\"error\":\"Error retrieving notifications\"}");
        }
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String response)
            throws IOException {

        exchange.getResponseHeaders().set(
                "Content-Type", "application/json; charset=utf-8"
        );

        byte[] responseBytes = response.getBytes("UTF-8");

        exchange.sendResponseHeaders(statusCode, responseBytes.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(responseBytes);
        }
    }
}
