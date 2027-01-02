package edu.example.studentperformance;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse;
import java.util.List;

/**
 * Encapsula la comunicación HTTP con el servicio de predicción escrito en
 * Python.
 */
public class PredictionClient {
    private final String serviceUrl;
    private final HttpClient httpClient;
    private final Gson gson;

    public PredictionClient() {
        AppConfig config = AppConfig.getInstance();

        this.serviceUrl = config.getPredictionServiceUrl();
        httpClient = HttpClient.newHttpClient();
        gson = new Gson();
    }

    // Añado al método la dificultad
    public JsonObject requestPrediction(
        double studyHours,
        Difficulty difficulty,
        String strategy,
        List<Double> historicalGrades) throws IOException, InterruptedException {
        // El nombre study_hours forma parte del contrato JSON de la API de Python.
        JsonObject requestData = new JsonObject();
        requestData.addProperty("study_hours", studyHours);
        // Añadimos la dificultad al JSON (ponemos .name() porque Difficulty es un enum)
        requestData.addProperty("difficulty", difficulty.name());
        requestData.addProperty("strategy", strategy);
        requestData.add("historical_grades", gson.toJsonTree(historicalGrades));

        // El constructor se configura paso a paso para que cada parte sea visible.
        URI predictionUri = URI.create(serviceUrl + "/predict");
        String requestBody = gson.toJson(requestData);
        Builder requestBuilder = HttpRequest.newBuilder();
        requestBuilder.uri(predictionUri);
        requestBuilder.header("Content-Type", "application/json");
        requestBuilder.POST(HttpRequest.BodyPublishers.ofString(requestBody));
        HttpRequest request = requestBuilder.build();

        // send realiza la llamada de forma síncrona y devuelve la respuesta completa.
        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() == 400 || response.statusCode() == 422) {
            throw new IllegalArgumentException(response.body());
        }

        if (response.statusCode() != 200) {
            throw new IOException("Prediction service returned an error");
        }

        // Gson transforma la respuesta JSON para poder obtener predicted_grade.
        JsonObject responseData = gson.fromJson(response.body(), JsonObject.class);
        return responseData;
    }
}
