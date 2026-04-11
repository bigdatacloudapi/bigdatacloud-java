package com.bigdatacloud;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;
import java.util.stream.Collectors;

/** Lightweight Java 11 HttpClient wrapper. Thread-safe — shares a single client instance. */
public class HttpClient {
    private static final Duration TIMEOUT = Duration.ofSeconds(30);

    private final java.net.http.HttpClient client;
    private final ObjectMapper mapper;
    private final String baseUrl;

    HttpClient(String baseUrl) {
        this.baseUrl = baseUrl;
        this.client = java.net.http.HttpClient.newBuilder()
                .connectTimeout(TIMEOUT)
                .build();
        this.mapper = new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public <T> T get(String endpoint, Map<String, String> params, Class<T> responseType) {
        String query = params.entrySet().stream()
                .filter(e -> e.getValue() != null && !e.getValue().isEmpty())
                .map(e -> encode(e.getKey()) + "=" + encode(e.getValue()))
                .collect(Collectors.joining("&"));

        URI uri = URI.create(baseUrl + endpoint + "?" + query);

        HttpRequest request = HttpRequest.newBuilder(uri)
                .GET()
                .header("Accept", "application/json")
                .timeout(TIMEOUT)
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            String body = response.body();

            if (status < 200 || status >= 300) {
                throw new BigDataCloudException(
                        "BigDataCloud API error " + status + " on '" + endpoint + "'.",
                        status, body);
            }
            return mapper.readValue(body, responseType);
        } catch (IOException | InterruptedException e) {
            throw new BigDataCloudException("HTTP request failed: " + e.getMessage(), e);
        }
    }

    private static String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
