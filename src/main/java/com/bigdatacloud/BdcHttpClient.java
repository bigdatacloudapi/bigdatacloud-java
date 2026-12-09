package com.bigdatacloud;

import com.bigdatacloud.models.ApiModel;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.cfg.JsonNodeFeature;
import tools.jackson.databind.json.JsonMapper;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;

/**
 * Internal HTTP transport. Not part of the supported API; it may change without notice.
 *
 * <p>The API key is sent only in the {@code x-bdc-key} header. Redirects are not followed, so the
 * header stays on the original host. Idempotent GETs are retried on network errors, timeouts and
 * any HTTP 5xx. The JDK client may also retry a dropped connection once on its own.
 */
public final class BdcHttpClient {
    private final String apiKey;
    private final ClientOptions options;
    private final HttpClient javaHttp;
    private final ObjectMapper mapper;

    public BdcHttpClient(String apiKey, ClientOptions options) {
        if (options == null) {
            throw BigDataCloudException.configuration("Client options must not be null.");
        }
        this.apiKey = requireKey(apiKey);
        this.options = options;
        this.javaHttp =
                options.httpClient() != null
                        ? options.httpClient()
                        : HttpClient.newBuilder()
                                .connectTimeout(options.timeout())
                                .followRedirects(HttpClient.Redirect.NEVER)
                                .build();
        this.mapper =
                JsonMapper.builder()
                        .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                        .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                        .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                        .enable(JsonNodeFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                        .build();
    }

    static String requireKey(String apiKey) {
        if (apiKey == null) {
            throw BigDataCloudException.configuration("BigDataCloud API key must not be empty.");
        }
        String trimmed = apiKey.trim();
        if (trimmed.isEmpty()) {
            throw BigDataCloudException.configuration("BigDataCloud API key must not be empty.");
        }
        for (int i = 0; i < trimmed.length(); i++) {
            char character = trimmed.charAt(i);
            if (character < 0x21 || character > 0x7E) {
                throw BigDataCloudException.configuration(
                        "BigDataCloud API key contains a character that cannot be sent in a header.");
            }
        }
        return trimmed;
    }

    public <T extends ApiModel> T get(String path, Map<String, String> params, Class<T> type) {
        return join(getAsync(path, params, type));
    }

    public <T extends ApiModel> CompletableFuture<T> getAsync(
            String path, Map<String, String> params, Class<T> type) {
        return requestAsync(path, params).thenApply(tree -> decode(tree, type, path));
    }

    CompletableFuture<JsonNode> requestAsync(String path, Map<String, String> params) {
        try {
            validatePath(path);
            Map<String, String> query = params == null ? Map.of() : params;
            for (String name : query.keySet()) {
                if ("key".equalsIgnoreCase(name)) {
                    throw BigDataCloudException.configuration(
                            "The API key is sent in the x-bdc-key header and cannot be passed as a parameter.");
                }
            }
            HttpRequest request;
            try {
                request =
                        HttpRequest.newBuilder(buildUri(path, query))
                                .GET()
                                .header("Accept", "application/json")
                                .header("User-Agent", BigDataCloudClient.USER_AGENT)
                                .header("x-bdc-key", apiKey)
                                .timeout(options.timeout())
                                .build();
            } catch (IllegalArgumentException exception) {
                throw BigDataCloudException.configuration("The API key cannot be sent as an HTTP header.");
            }
            return send(request, path, 0);
        } catch (BigDataCloudException exception) {
            return failed(exception);
        }
    }

    /** Turns a validation failure into a failed future instead of throwing on the caller thread. */
    public static <T> CompletableFuture<T> guard(Supplier<CompletableFuture<T>> action) {
        try {
            return action.get();
        } catch (BigDataCloudException exception) {
            return failed(exception);
        }
    }

    private CompletableFuture<JsonNode> send(HttpRequest request, String path, int attempt) {
        return javaHttp
                .sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .orTimeout(options.timeout().toMillis(), TimeUnit.MILLISECONDS)
                .handle((response, error) -> new Attempt(response, error))
                .thenCompose(
                        result -> {
                            if (result.error != null) {
                                Throwable cause = unwrap(result.error);
                                if (attempt < options.maxRetries()) {
                                    return sleepAsync(attempt).thenCompose(ignored -> send(request, path, attempt + 1));
                                }
                                return failed(network(path, cause));
                            }
                            int status = result.response.statusCode();
                            String body = result.response.body() == null ? "" : result.response.body();
                            if (status >= 300 && status < 400) {
                                return failed(redirect(path, status, body));
                            }
                            if (retryable(status) && attempt < options.maxRetries()) {
                                return sleepAsync(attempt).thenCompose(ignored -> send(request, path, attempt + 1));
                            }
                            if (status < 200 || status >= 300) {
                                return failed(httpError(path, status, body));
                            }
                            try {
                                if (body.isBlank()) {
                                    return failed(decodeError(path, status, body, null));
                                }
                                JsonNode tree = mapper.readTree(body);
                                if (undecodable(tree)) {
                                    return failed(decodeError(path, status, body, null));
                                }
                                return CompletableFuture.completedFuture(tree);
                            } catch (JacksonException exception) {
                                return failed(decodeError(path, status, body, exception));
                            }
                        });
    }

    private <T extends ApiModel> T decode(JsonNode tree, Class<T> type, String path) {
        try {
            if (undecodable(tree)) {
                throw decodeError(path, 200, tree == null ? "" : tree.toString(), null);
            }
            T value = mapper.treeToValue(tree, type);
            if (value == null) {
                throw decodeError(path, 200, tree.toString(), null);
            }
            value.setRaw(tree);
            return value;
        } catch (BigDataCloudException exception) {
            throw exception;
        } catch (JacksonException exception) {
            throw decodeError(path, 200, tree == null ? "" : tree.toString(), exception);
        }
    }

    private static boolean undecodable(JsonNode tree) {
        return tree == null || tree.isMissingNode() || tree.isNull();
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
                || path.contains("%2e")
                || path.contains("%2E")
                || path.contains("?")
                || path.contains("#")
                || path.contains("\\")
                || path.contains("://")
                || path.chars().anyMatch(Character::isWhitespace)) {
            throw BigDataCloudException.configuration("path must be a relative path under /data/.");
        }
    }

    private BigDataCloudException redirect(String path, int status, String body) {
        return new BigDataCloudException(
                BigDataCloudException.Kind.Server,
                "unexpected redirect",
                status,
                redact(body),
                null,
                path,
                null);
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
                safeCause(cause));
    }

    private BigDataCloudException decodeError(String path, int status, String body, Exception cause) {
        return new BigDataCloudException(
                BigDataCloudException.Kind.Server,
                "Could not decode the response from '" + path + "'.",
                status,
                redact(body),
                null,
                path,
                safeCause(cause));
    }

    private String describe(String body) {
        if (body == null || body.isEmpty()) {
            return null;
        }
        try {
            JsonNode node = mapper.readTree(body);
            if (node != null && node.isObject()) {
                JsonNode description = node.get("description");
                if (description != null && description.isString()) {
                    String text = description.stringValue();
                    if (text != null && !text.isEmpty()) {
                        return text;
                    }
                }
            }
        } catch (JacksonException ignored) {
            return null;
        }
        return null;
    }

    private String redact(String text) {
        if (text == null || text.isEmpty() || apiKey == null || !text.contains(apiKey)) {
            return text;
        }
        return text.replace(apiKey, "[redacted]");
    }

    private Throwable safeCause(Throwable cause) {
        if (cause == null) {
            return null;
        }
        String rendered = String.valueOf(cause);
        if (apiKey != null && rendered.contains(apiKey)) {
            return new IOException(redact(rendered));
        }
        return cause;
    }

    private static boolean retryable(int status) {
        return status >= 500 && status <= 599;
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
        while ((current instanceof CompletionException || current instanceof ExecutionException)
                && current.getCause() != null) {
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
            return future.get();
        } catch (InterruptedException exception) {
            future.cancel(true);
            Thread.currentThread().interrupt();
            throw new BigDataCloudException(
                    BigDataCloudException.Kind.Network,
                    "The request was interrupted.",
                    0,
                    "",
                    null,
                    null,
                    exception);
        } catch (CancellationException exception) {
            throw new BigDataCloudException(
                    BigDataCloudException.Kind.Network,
                    "The request was cancelled.",
                    0,
                    "",
                    null,
                    null,
                    exception);
        } catch (ExecutionException exception) {
            Throwable cause = exception.getCause() == null ? exception : exception.getCause();
            if (cause instanceof RuntimeException runtime) {
                throw runtime;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new BigDataCloudException(
                    BigDataCloudException.Kind.Network,
                    "BigDataCloud network error: " + cause.getClass().getSimpleName(),
                    0,
                    "",
                    null,
                    null,
                    cause);
        }
    }

    @Override
    public String toString() {
        return "BdcHttpClient";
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
