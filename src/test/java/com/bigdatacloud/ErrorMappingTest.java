package com.bigdatacloud;

import java.io.IOException;
import java.net.ServerSocket;
import java.time.Duration;
import okhttp3.mockwebserver.MockResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Maps HTTP failures onto the stable error kinds, including retry behaviour. */
class ErrorMappingTest extends MockSupport {
    @BeforeEach
    void setUp() throws Exception {
        start(2);
    }

    @AfterEach
    void tearDown() throws Exception {
        stop();
    }

    @Test
    void invalidKeyDescription() {
        String description = "access denied or your quota limit has been exceeded";
        BigDataCloudException error = expect(403, description);
        assertEquals(BigDataCloudException.Kind.InvalidKey, error.getKind());
        assertEquals(403, error.getStatusCode());
        assertEquals(description, error.getApiDescription());
        assertEquals("/data/user-risk", error.getPath());
        assertTrue(error.getMessage().contains(description));
        assertEquals(1, server.getRequestCount());
    }

    @Test
    void quotaFromMonthlyCapSentence() {
        String description =
                "the maximum allowed amount of monthly api requests has been reached. please try again after later";
        BigDataCloudException error = expect(403, description);
        assertEquals(BigDataCloudException.Kind.QuotaExceeded, error.getKind());
        assertEquals(1, server.getRequestCount());
    }

    @Test
    void quotaWordAloneIsAccessDenied() {
        BigDataCloudException error = expect(403, "quota limit exceeded");
        assertEquals(BigDataCloudException.Kind.AccessDenied, error.getKind());
        assertEquals(1, server.getRequestCount());
    }

    @Test
    void http401IsInvalidRequest() {
        BigDataCloudException error =
                expect(401, "access denied or your quota limit has been exceeded");
        assertEquals(BigDataCloudException.Kind.InvalidRequest, error.getKind());
        assertEquals(401, error.getStatusCode());
        assertEquals(1, server.getRequestCount());
    }

    @Test
    void redirectsAreNotFollowed() throws Exception {
        server.enqueue(
                new MockResponse()
                        .setResponseCode(302)
                        .addHeader("Location", server.url("/data/user-risk").toString()));
        server.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .addHeader("Content-Type", "application/json")
                        .setBody(fixture("user-risk")));
        BigDataCloudException error =
                assertThrows(
                        BigDataCloudException.class, () -> client.ipGeolocation().getUserRisk(Examples.IP));
        assertEquals(BigDataCloudException.Kind.Server, error.getKind());
        assertEquals("unexpected redirect", error.getMessage());
        assertEquals(302, error.getStatusCode());
        assertEquals(1, server.getRequestCount());
    }

    @Test
    void accessDeniedWhenDescriptionMatchesNeither() {
        BigDataCloudException error = expect(403, "forbidden");
        assertEquals(BigDataCloudException.Kind.AccessDenied, error.getKind());
        assertEquals(1, server.getRequestCount());
    }

    @Test
    void notFound() {
        BigDataCloudException error = expect(404, "Found no valid entry for the request");
        assertEquals(BigDataCloudException.Kind.NotFound, error.getKind());
        assertEquals(1, server.getRequestCount());
    }

    @Test
    void invalidIpIsInvalidRequest() {
        BigDataCloudException error = expect(405, "The requested IP address is not valid");
        assertEquals(BigDataCloudException.Kind.InvalidRequest, error.getKind());
        assertEquals(1, server.getRequestCount());
    }

    @Test
    void badRequestIsInvalidRequest() {
        BigDataCloudException error = expect(400, "bad request");
        assertEquals(BigDataCloudException.Kind.InvalidRequest, error.getKind());
        assertEquals(1, server.getRequestCount());
    }

    @Test
    void serverErrorRetriesThenSucceeds() throws Exception {
        enqueueStatus(500, "{\"status\":500,\"description\":\"try again\"}");
        enqueueStatus(503, "{\"status\":503,\"description\":\"unavailable\"}");
        enqueue("user-risk");
        var risk = client.ipGeolocation().getUserRisk(Examples.IP);
        assertEquals("kept-by-passthrough", risk.extra("zzUnknownFutureField").stringValue());
        assertEquals(3, server.getRequestCount());
    }

    @Test
    void serverErrorAfterRetriesIsServerKind() {
        enqueueStatus(500, "{\"status\":500,\"description\":\"still down\"}");
        enqueueStatus(502, "{\"status\":502,\"description\":\"still down\"}");
        enqueueStatus(504, "{\"status\":504,\"description\":\"still down\"}");
        BigDataCloudException error =
                assertThrows(
                        BigDataCloudException.class, () -> client.ipGeolocation().getUserRisk(Examples.IP));
        assertEquals(BigDataCloudException.Kind.Server, error.getKind());
        assertEquals(504, error.getStatusCode());
        assertEquals(3, server.getRequestCount());
        assertFalse(error.getMessage().contains(API_KEY));
    }

    @Test
    void networkFailureDoesNotIncludeTheKey() throws IOException {
        int closedPort;
        try (ServerSocket socket = new ServerSocket(0)) {
            closedPort = socket.getLocalPort();
        }
        BigDataCloudClient offline =
                new BigDataCloudClient(
                        API_KEY,
                        ClientOptions.builder()
                                .baseUrl("http://127.0.0.1:" + closedPort)
                                .maxRetries(0)
                                .timeout(Duration.ofSeconds(2))
                                .build());
        BigDataCloudException error =
                assertThrows(
                        BigDataCloudException.class, () -> offline.ipGeolocation().getUserRisk(Examples.IP));
        assertEquals(BigDataCloudException.Kind.Network, error.getKind());
        assertEquals("/data/user-risk", error.getPath());
        assertFalse(error.getMessage().contains(API_KEY));
        assertFalse(String.valueOf(error.getCause()).contains(API_KEY));
    }

    @Test
    void responseThatEchoesTheKeyIsRedacted() {
        String secret = "abcdSECRETVALUE";
        BigDataCloudClient keyed =
                new BigDataCloudClient(
                        secret,
                        ClientOptions.builder()
                                .baseUrl(baseUrl())
                                .maxRetries(0)
                                .timeout(Duration.ofSeconds(5))
                                .build());
        enqueueStatus(
                403,
                "{\"description\":\"Access denied or your quota limit has been exceeded.\",\"echo\":\""
                        + secret
                        + "\"}");
        BigDataCloudException error =
                assertThrows(BigDataCloudException.class, () -> keyed.ipGeolocation().get(Examples.IP));
        assertEquals(BigDataCloudException.Kind.InvalidKey, error.getKind());
        assertFalse(error.getMessage().contains(secret));
        assertFalse(error.getResponseBody().contains(secret));
        assertFalse(error.getResponseBody().contains("abcd"));
        assertTrue(error.getResponseBody().contains("[redacted]"));
        assertFalse(error.toString().contains(secret));
    }

    @Test
    void packageAndIpRestrictionsAreAccessDenied() {
        assertEquals(
                BigDataCloudException.Kind.AccessDenied,
                expect(403, "Your API key does not have access to this package").getKind());
        assertEquals(
                BigDataCloudException.Kind.AccessDenied,
                expect(403, "Unauthorised IP for this key").getKind());
        assertEquals(
                BigDataCloudException.Kind.InvalidKey,
                expect(403, "  Access   Denied or your quota limit has been exceeded. ").getKind());
    }

    @Test
    void tooManyRequestsIsInvalidRequestAndIsNotRetried() {
        BigDataCloudException error = expect(429, "slow down");
        assertEquals(BigDataCloudException.Kind.InvalidRequest, error.getKind());
        assertEquals(1, server.getRequestCount());
    }

    @Test
    void any5xxIsRetried() throws Exception {
        enqueueStatus(599, "{\"status\":599,\"description\":\"try again\"}");
        enqueue("user-risk");
        assertNotNull(client.ipGeolocation().getUserRisk(Examples.IP));
        assertEquals(2, server.getRequestCount());
    }

    private BigDataCloudException expect(int status, String description) {
        enqueueStatus(status, "{\"status\":" + status + ",\"description\":\"" + description + "\"}");
        return assertThrows(
                BigDataCloudException.class, () -> client.ipGeolocation().getUserRisk(Examples.IP));
    }

    private String baseUrl() {
        String base = server.url("/").toString();
        return base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
    }
}
