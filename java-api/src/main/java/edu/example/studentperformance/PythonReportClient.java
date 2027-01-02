package edu.example.studentperformance;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

// Cliente HTTP que se comunica con el microservicio Pyhton de informes
public class PythonReportClient {

    private final HttpClient httpClient;
    private final String serviceUrl;
    
    public PythonReportClient() {
        this.httpClient = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .build();
        this.serviceUrl = AppConfig.getInstance().getReportServiceUrl();
    }

    // Envía los datos al micorservicio Pyhton y recibe el infomre generado
    public String generateReport(String format, String jsonData)
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(serviceUrl + "/reports/" + format))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonData))
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {

            System.out.println("Report service error: " + response.body());

            throw new IOException(
                    "Report service returned status: " + response.statusCode()
            );
        }

        return response.body();
    }
}