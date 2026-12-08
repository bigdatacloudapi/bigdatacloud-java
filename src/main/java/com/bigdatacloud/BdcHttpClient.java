package com.bigdatacloud;

import com.bigdatacloud.models.ApiModel;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

/**
 * GET transport for {@code /data/*}. The API key is sent only in the {@code x-bdc-key} header.
 * Redirects are not followed, so the header stays on the original host. Retries idempotent GETs
 * on network errors and HTTP 500, 502, 503 and 504.
 */
public final class BdcHttpClient {
    private final String apiKey;
    private final ClientOptions options;
    private final HttpClient javaHttp;
    private final ObjectMapper mapper;

    public BdcHttpClient(String apiKey, ClientOptions options) {
        if (apiKey == null || apiKey.isBlank()) {
            throw BigDataCloudException.configuration("BigDataCloud API key must not be empty.");
        }
        if (options == null) {
            throw BigDataCloudException.configuration("Client options must not be null.");
        }
        this.apiKey = apiKey;
        this.options = options;
        this.javaHttp =
                options.httpClient() != null
                        ? options.httpClient()
                        : HttpClient.newBuilder()
                                .connectTimeout(options.timeout())
                                .followRedirects(HttpClient.Redirect.NEVER)
                                .build();
        this.mapper =
                new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, true);
    }

    public JsonNode request(String path, Map<String, String> params) {
        return join(requestAsync(path, params));
    }

    public <T extends ApiModel> T get(String path, Map<String, String> params, Class<T> type) {
        return join(getAsync(path, params, type));
    }

    public <T extends ApiModel> CompletableFuture<T> getAsync(
            String path, Map<String, String> params, Class<T> type) {
        return requestAsync(path, params).thenApply(tree -> decode(tree, type, path));
    }

    public CompletableFuture<JsonNode> requestAsync(String path, Map<String, String> params) {
        validatePath(path);
        Map<String, String> query = params == null ? Map.of() : params;
        if (query.containsKey("key")) {
            throw BigDataCloudException.configuration(
                    "The API key is sent in the x-bdc-key header and cannot be passed as a parameter.");
        }
        HttpRequest request =
                HttpRequest.newBuilder(buildUri(path, query))
                        .GET()
                        .header("Accept", "application/json")
                        .header("User-Agent", BigDataCloudClient.USER_AGENT)
                        .header("x-bdc-key", apiKey)
                        .timeout(options.timeout())
                        .build();
        return send(request, path, 0);
    }

    private CompletableFuture<JsonNode> send(HttpRequest request, String path, int attempt) {
        return javaHttp
                .sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .handle((response, error) -> new Attempt(response, error))
                .thenCompose(
                        result -> {
                            if (result.error != null) {
                                Throwable cause = unwrap(result.error);
                                if (cause instanceof InterruptedException) {
                                    Thread.currentThread().interrupt();
                                    return failed(network(path, cause));
                                }
                                if (attempt < options.maxRetries()) {
                                    return sleepAsync(attempt).thenCompose(ignored -> send(request, path, attempt + 1));
                                }
                                return failed(network(path, cause));
                            }
                            int status = result.response.statusCode();
                            String body = result.response.body() == null ? "" : result.response.body();
                            if (retryable(status) && attempt < options.maxRetries()) {
                                return sleepAsync(attempt).thenCompose(ignored -> send(request, path, attempt + 1));
                            }
                            if (status < 200 || status >= 300) {
                                return failed(httpError(path, status, body));
                            }
                            try {
                                return CompletableFuture.completedFuture(mapper.readTree(body));
                            } catch (IOException exception) {
                                return failed(decodeError(path, status, body, exception));
                            }
                        });
    }

    private <T extends ApiModel> T decode(JsonNode tree, Class<T> type, String path) {
        try {
            T value = mapper.treeToValue(tree, type);
            value.setRaw(tree);
            return value;
        } catch (JsonProcessingException exception) {
            throw decodeError(path, 200, tree == null ? "" : tree.toString(), exception);
        }
    }

    private URI buildUri(String path, Map<String, String> params) {
        StringBuilder query = new StringBuilder();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (entry.getValue() == null) {
                continue;
            }
            if (query.length() > 0) {
                query.append('&');
            }
            query.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8));
            query.append('=');
            query.append(URLEncoder.encode(entry.getValue(), StandardCharsets.UTF_8));
        }
        String url = options.baseUrl() + path;
        if (query.length() > 0) {
            url = url + "?" + query;
        }
        return URI.create(url);
    }

    private static void validatePath(String path) {
        if (path == null
                || !path.startsWith("/data/")
                || path.length() <= "/data/".length()
                || path.contains("..")
                || path.contains("?")
                || path.contains("#")
                || path.contains("\\")
                || path.contains("://")
                || path.chars().anyMatch(Character::isWhitespace)) {
            throw BigDataCloudException.configuration("path must be a relative path under /data/.");
        }
    }

    private BigDataCloudException httpError(String path, int status, String body) {
        String safeBody = redact(body);
        String description = describe(safeBody);
        String message =
                description != null
                        ? "BigDataCloud API error " + status + " on '" + path + "': " + description
                        : "BigDataCloud API error " + status + " on '" + path + "'.";
        return new BigDataCloudException(
                BigDataCloudException.classify(status, description),
                message,
                status,
                safeBody,
                description,
                path,
                null);
    }

    private BigDataCloudException network(String path, Throwable cause) {
        String detail = cause.getMessage() == null ? cause.getClass().getSimpleName() : cause.getMessage();
        return new BigDataCloudException(
                BigDataCloudException.Kind.Network,
                "BigDataCloud network error on '" + path + "': " + redact(detail),
                0,
                "",
                null,
                path,
                cause);
    }

    private BigDataCloudException decodeError(String path, int status, String body, Exception cause) {
        return new BigDataCloudException(
                BigDataCloudException.Kind.Server,
                "Could not decode the response from '" + path + "'.",
                status,
                redact(body),
                null,
                path,
                cause);
    }

    private String describe(String body) {
        if (body == null || body.isEmpty()) {
            return null;
        }
        try {
            JsonNode node = mapper.readTree(body);
            if (node != null && node.isObject()) {
                JsonNode description = node.get("description");
                if (description != null && description.isTextual() && !description.asText().isEmpty()) {
                    return description.asText();
                }
            }
        } catch (IOException ignored) {
            return null;
        }
        return null;
    }

    private String redact(String text) {
        if (text == null || text.isEmpty() || !text.contains(apiKey)) {
            return text;
        }
        String shown = apiKey.length() <= 4 ? "…" : apiKey.substring(0, 4) + "…";
        return text.replace(apiKey, shown);
    }

    private static boolean retryable(int status) {
        return status == 500 || status == 502 || status == 503 || status == 504;
    }

    private CompletableFuture<Void> sleepAsync(int attempt) {
        long base = 100L << Math.min(attempt, 6);
        long jitter = ThreadLocalRandom.current().nextLong(base / 2 + 1);
        long delay = base / 2 + jitter;
        return CompletableFuture.runAsync(
                () -> {}, CompletableFuture.delayedExecutor(delay, TimeUnit.MILLISECONDS));
    }

    private static Throwable unwrap(Throwable error) {
        Throwable current = error;
        while (current instanceof CompletionException && current.getCause() != null) {
            current = current.getCause();
        }
        return current;
    }

    private static <T> CompletableFuture<T> failed(BigDataCloudException exception) {
        CompletableFuture<T> future = new CompletableFuture<>();
        future.completeExceptionally(exception);
        return future;
    }

    public static <T> T join(CompletableFuture<T> future) {
        try {
            return future.join();
        } catch (CompletionException exception) {
            Throwable cause = exception.getCause() == null ? exception : exception.getCause();
            if (cause instanceof RuntimeException runtime) {
                throw runtime;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw exception;
        }
    }

    private static final class Attempt {
        private final HttpResponse<String> response;
        private final Throwable error;

        private Attempt(HttpResponse<String> response, Throwable error) {
            this.response = response;
            this.error = error;
        }
    }
}
