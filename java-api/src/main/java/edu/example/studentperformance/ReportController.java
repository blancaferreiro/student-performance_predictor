package edu.example.studentperformance;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;

// Controlador encargado de gestionar las peticiones de informes académicos.
public class ReportController implements HttpHandler {

    private final ReportService reportService;
    private final Gson gson;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
        this.gson = new Gson();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            sendError(exchange, 405, "Method not allowed");
            return;
        }

        String[] parts = exchange.getRequestURI()
                .getPath()
                .split("/");

        if (parts.length != 4) {
            sendError(exchange, 400, "Invalid report URL");
            return;
        }

        try {
            int studentId = Integer.parseInt(parts[2]);
            String format = parts[3].trim().toUpperCase();

            String report = reportService.createReport(studentId, format);

            if (report == null) {
                sendError(exchange, 404, "Student not found");
                return;
            }

            String contentType;

            if (format.equals("CSV")) {
                contentType = "text/csv; charset=utf-8";
            } else {
                contentType = "application/json; charset=utf-8";
            }

            exchange.getResponseHeaders().set(
                    "Content-Type",
                    contentType
            );

            exchange.getResponseHeaders().set(
                    "Content-Disposition",
                    "attachment; filename=\"academic-report." +
                            format.toLowerCase() + "\""
            );

            sendResponse(exchange, 200, report, contentType);

        } catch (NumberFormatException e) {
            sendError(exchange, 400, "Invalid student ID");

        } catch (IllegalArgumentException e) {
            sendError(exchange, 400, e.getMessage());

        } catch (RuntimeException e) {
            sendError(exchange, 503, "Report service unavailable");
        }
    }

    private void sendError(
            HttpExchange exchange,
            int statusCode,
            String message) throws IOException {

        JsonObject error = new JsonObject();
        error.addProperty("error", message);

        sendResponse(
                exchange,
                statusCode,
                gson.toJson(error),
                "application/json; charset=utf-8"
        );
    }

    private void sendResponse(
            HttpExchange exchange,
            int statusCode,
            String response,
            String contentType) throws IOException {

        exchange.getResponseHeaders().set(
                "Content-Type",
                contentType
        );

        byte[] responseBytes = response.getBytes(java.nio.charset.StandardCharsets.UTF_8);

        exchange.sendResponseHeaders(statusCode, responseBytes.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(responseBytes);
        }
    }
}