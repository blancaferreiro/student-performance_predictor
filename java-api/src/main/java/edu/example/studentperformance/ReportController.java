package edu.example.studentperformance;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;

// Controlador encargado de gestionar las petiviones de informes académicos.
public class ReportController implements HttpHandler{
    
    private final ReportService reportService;
    private final Gson gson;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
        this.gson = new Gson();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            sendResponse(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }

        String[] parts = exchange.getRequestURI()
                .getPath()
                .split("/");

        if (parts.length != 4) {
            sendResponse(exchange, 400, "{\"error\":\"Invalid report URL\"}");
            return;
        }

        try {
            int studentId = Integer.parseInt(parts[2]);
            String format = parts[3];

            AcademicReport report =
                    reportService.createReport(studentId, format);

            if (report == null) {
                sendResponse(exchange, 404, "{\"error\":\"Student not found\"}");
                return;
            }

            JsonObject response = new JsonObject();
            response.addProperty("format", report.getFormat());
            response.add("report", gson.toJsonTree(report));

            sendResponse(exchange, 200, gson.toJson(response));

        } catch (NumberFormatException e) {
            sendResponse(exchange, 400, "{\"error\":\"Invalid student ID\"}");

        } catch (IllegalArgumentException e) {
            sendResponse(exchange, 400,
                    gson.toJson(errorMessage(e.getMessage())));
        }
    }

    private JsonObject errorMessage(String message) {
        JsonObject error = new JsonObject();
        error.addProperty("error", message);
        return error;
    }

    private void sendResponse(
            HttpExchange exchange,
            int statusCode,
            String response) throws IOException {

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json; charset=utf-8"
        );

        byte[] responseBytes = response.getBytes("UTF-8");

        exchange.sendResponseHeaders(statusCode, responseBytes.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(responseBytes);
        }
    }
}
