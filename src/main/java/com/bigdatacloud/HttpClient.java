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

    /** SDK version. Bump alongside the pom.xml version when releasing. */
    public static final String VERSION = "1.0.1";

    /**
     * User-Agent identifying official SDK traffic to BigDataCloud,
     * e.g. {@code bigdatacloud-java/1.0.1 (Java 21.0.1)}.
     */
    public static final String USER_AGENT =
            "bigdatacloud-java/" + VERSION + " (Java " + System.getProperty("java.version") + ")";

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

    /**
     * Extracts the API's own {@code description} field from an error payload.
     * BigDataCloud REST errors are shaped {@code {"status":403,"description":"..."}}.
     *
     * @return the description, or null when absent or the body is not JSON.
     */
    private String describeError(String body) {
        if (body == null || body.isEmpty()) {
            return null;
        }
        try {
            com.fasterxml.jackson.databind.JsonNode node = mapper.readTree(body);
            if (node != null && node.isObject()) {
                com.fasterxml.jackson.databind.JsonNode description = node.get("description");
                if (description != null && description.isTextual() && !description.asText().isEmpty()) {
                    return description.asText();
                }
            }
        } catch (IOException e) {
            // Non-JSON error body — fall back to the generic message.
        }
        return null;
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
                .header("User-Agent", USER_AGENT)
                // NOTE: do NOT set Accept-Encoding here. java.net.http.HttpClient does
                // not decompress responses automatically, so requesting gzip would
                // hand us a raw compressed body that Jackson cannot parse.
                .timeout(TIMEOUT)
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            int status = response.statusCode();
            String body = response.body();

            if (status < 200 || status >= 300) {
                String description = describeError(body);
                String message = description != null
                        ? "BigDataCloud API error " + status + " on '" + endpoint + "': " + description
                        : "BigDataCloud API error " + status + " on '" + endpoint + "'.";
                throw new BigDataCloudException(message, status, body, description);
            }
            try {
                return mapper.readValue(body, responseType);
            } catch (IOException e) {
                throw new BigDataCloudException(
                        "Could not decode the response from '" + endpoint + "'. "
                                + "The API returned a payload that did not match the expected shape.",
                        status, body);
            }
        } catch (IOException | InterruptedException e) {
            throw new BigDataCloudException("HTTP request failed: " + e.getMessage(), e);
        }
    }

    private static String encode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
