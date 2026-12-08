package com.bigdatacloud;

import com.bigdatacloud.models.ApiModel;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import okhttp3.HttpUrl;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Shared MockWebServer client for the mocked HTTP tests. */
abstract class MockSupport {
    static final String API_KEY = "test-key-value";

    final ObjectMapper json = new ObjectMapper();
    MockWebServer server;
    BigDataCloudClient client;

    void start() throws IOException {
        start(0);
    }

    void start(int maxRetries) throws IOException {
        server = new MockWebServer();
        server.start();
        String base = server.url("/").toString();
        if (base.endsWith("/")) {
            base = base.substring(0, base.length() - 1);
        }
        client =
                new BigDataCloudClient(
                        API_KEY,
                        ClientOptions.builder()
                                .baseUrl(base)
                                .maxRetries(maxRetries)
                                .timeout(Duration.ofSeconds(5))
                                .build());
    }

    void stop() throws IOException {
        if (server != null) {
            server.shutdown();
        }
    }

    void enqueue(String id) throws IOException {
        server.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .addHeader("Content-Type", "application/json")
                        .setBody(fixture(id)));
    }

    void enqueueStatus(int status, String body) {
        server.enqueue(
                new MockResponse()
                        .setResponseCode(status)
                        .addHeader("Content-Type", "application/json")
                        .setBody(body));
    }

    static String fixture(String id) throws IOException {
        String path = "/fixtures/" + id + ".json";
        try (InputStream in = MockSupport.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("Missing fixture " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    RecordedRequest take(String path, Map<String, String> expected, String... absent)
            throws InterruptedException {
        RecordedRequest request = server.takeRequest();
        HttpUrl url = request.getRequestUrl();
        assertNotNull(url);
        assertEquals("GET", request.getMethod());
        assertEquals(path, url.encodedPath());
        assertEquals(API_KEY, request.getHeader("x-bdc-key"));
        assertEquals("application/json", request.getHeader("Accept"));
        assertNotNull(request.getHeader("User-Agent"));
        assertTrue(request.getHeader("User-Agent").startsWith("bigdatacloud-java/"));
        assertTrue(request.getHeader("User-Agent").contains(BigDataCloudClient.VERSION));
        assertNull(url.queryParameter("key"));
        assertFalse(request.getPath().contains("key="), request.getPath());
        assertFalse(request.getPath().contains(API_KEY), request.getPath());
        for (Map.Entry<String, String> entry : expected.entrySet()) {
            assertEquals(entry.getValue(), url.queryParameter(entry.getKey()), entry.getKey());
        }
        for (String name : absent) {
            assertNull(url.queryParameter(name), name + " should be omitted");
        }
        return request;
    }

    void assertFixture(String id, Object model) throws IOException, ReflectiveOperationException {
        assertBound(json.readTree(fixture(id)), model, true);
    }

    private void assertBound(JsonNode node, Object bean, boolean top) throws ReflectiveOperationException {
        assertInstanceOf(ApiModel.class, bean);
        ApiModel model = (ApiModel) bean;
        if (top) {
            assertNotNull(model.getRaw());
            assertEquals("kept-by-passthrough", model.getRaw().get("zzUnknownFutureField").asText());
            assertNotNull(model.extra("zzUnknownFutureField"));
            assertEquals("kept-by-passthrough", model.extra("zzUnknownFutureField").asText());
        }
        var fields = node.fields();
        while (fields.hasNext()) {
            var entry = fields.next();
            String name = entry.getKey();
            JsonNode child = entry.getValue();
            Field field = findField(bean.getClass(), name);
            if (field == null) {
                assertNotNull(model.extra(name), "dropped field " + name);
                assertEquals(child, model.extra(name), name);
                continue;
            }
            field.setAccessible(true);
            Object value = field.get(bean);
            if (child.isNull()) {
                assertNull(value, name);
                continue;
            }
            assertNotNull(value, name);
            if (child.isObject()) {
                assertBound(child, value, false);
            } else if (child.isArray()) {
                List<?> list = (List<?>) value;
                assertEquals(child.size(), list.size(), name);
                for (int i = 0; i < child.size(); i++) {
                    JsonNode item = child.get(i);
                    Object element = list.get(i);
                    if (item.isObject()) {
                        assertBound(item, element, false);
                    } else if (element instanceof JsonNode jsonNode) {
                        assertEquals(item, jsonNode, name);
                    } else {
                        assertNotNull(element, name);
                    }
                }
            }
        }
    }

    private static Field findField(Class<?> type, String name) {
        Class<?> current = type;
        while (current != null && current != Object.class) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
