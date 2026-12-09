package com.bigdatacloud;

import java.math.BigInteger;
import java.net.InetAddress;
import java.time.Duration;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.SocketPolicy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Bodies, timeouts, interrupts and redirects that the status-code tests do not cover. */
class TransportEdgeTest extends MockSupport {
    @BeforeEach
    void setUp() throws Exception {
        start(0);
    }

    @AfterEach
    void tearDown() throws Exception {
        stop();
    }

    @Test
    void emptyNullAndNoContentBodiesAreServerErrors() {
        server.enqueue(new MockResponse().setResponseCode(200).setBody(""));
        assertEquals(BigDataCloudException.Kind.Server, call().getKind());

        server.enqueue(new MockResponse().setResponseCode(200).setBody("null"));
        assertEquals(BigDataCloudException.Kind.Server, call().getKind());

        server.enqueue(new MockResponse().setResponseCode(204).setBody(""));
        assertEquals(BigDataCloudException.Kind.Server, call().getKind());
        assertEquals(3, server.getRequestCount());
    }

    @Test
    void trailingTokensAreRejected() {
        server.enqueue(new MockResponse().setResponseCode(200).setBody("{\"ip\":\"2001:db8::1\"} trailing"));
        assertEquals(BigDataCloudException.Kind.Server, call().getKind());
    }

    @Test
    void scientificNotationCountsStayExact() throws Exception {
        server.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .setBody(
                                "{\"ip\":\"2001:db8::1\",\"network\":{\"totalAddresses\":4.835703278458516698824704E24}}"));
        var geo = client.ipGeolocation().getWithConfidenceArea("2001:db8::1", null);
        assertEquals(new BigInteger("4835703278458516698824704"), geo.network.totalAddresses);
    }

    @Test
    void timeoutCoversASlowBody() {
        server.enqueue(
                new MockResponse()
                        .setResponseCode(200)
                        .setBody("{\"ip\":\"2001:db8::1\"}")
                        .setBodyDelay(5, TimeUnit.SECONDS));
        BigDataCloudClient slow =
                new BigDataCloudClient(
                        API_KEY,
                        ClientOptions.builder()
                                .baseUrl(baseUrl())
                                .maxRetries(0)
                                .timeout(Duration.ofMillis(300))
                                .build());
        BigDataCloudException error =
                assertTimeoutPreemptively(
                        Duration.ofSeconds(2),
                        () ->
                                assertThrows(
                                        BigDataCloudException.class,
                                        () -> slow.ipGeolocation().getUserRisk(Examples.IP)));
        assertEquals(BigDataCloudException.Kind.Network, error.getKind());
    }

    @Test
    void droppedConnectionWireCountIsPinned() throws Exception {
        for (int i = 0; i < 12; i++) {
            server.enqueue(new MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AT_START));
        }
        BigDataCloudClient retried =
                new BigDataCloudClient(
                        API_KEY,
                        ClientOptions.builder().baseUrl(baseUrl()).maxRetries(2).timeout(Duration.ofSeconds(2)).build());
        BigDataCloudException error =
                assertThrows(
                        BigDataCloudException.class, () -> retried.ipGeolocation().getUserRisk(Examples.IP));
        assertEquals(BigDataCloudException.Kind.Network, error.getKind());
        assertEquals(6, server.getRequestCount(), "JDK HttpClient retries a dropped GET once more");

        MockWebServer after = new MockWebServer();
        after.start();
        try {
            for (int i = 0; i < 12; i++) {
                after.enqueue(new MockResponse().setSocketPolicy(SocketPolicy.DISCONNECT_AFTER_REQUEST));
            }
            String afterBase = after.url("/").toString();
            if (afterBase.endsWith("/")) {
                afterBase = afterBase.substring(0, afterBase.length() - 1);
            }
            BigDataCloudClient second =
                    new BigDataCloudClient(
                            API_KEY,
                            ClientOptions.builder()
                                    .baseUrl(afterBase)
                                    .maxRetries(2)
                                    .timeout(Duration.ofSeconds(2))
                                    .build());
            assertThrows(
                    BigDataCloudException.class, () -> second.ipGeolocation().getUserRisk(Examples.IP));
            assertEquals(6, after.getRequestCount(), "JDK HttpClient retries a dropped GET once more");
        } finally {
            after.shutdown();
        }
    }

    @Test
    void callerInterruptStopsTheCall() throws Exception {
        server.enqueue(new MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE));
        BigDataCloudClient hanging =
                new BigDataCloudClient(
                        API_KEY,
                        ClientOptions.builder().baseUrl(baseUrl()).maxRetries(0).timeout(Duration.ofSeconds(5)).build());
        AtomicReference<BigDataCloudException> caught = new AtomicReference<>();
        Thread caller =
                new Thread(
                        () -> {
                            try {
                                hanging.ipGeolocation().getUserRisk(Examples.IP);
                            } catch (BigDataCloudException exception) {
                                caught.set(exception);
                            }
                        });
        caller.start();
        Thread.sleep(200);
        caller.interrupt();
        caller.join(2000);
        assertTrue(!caller.isAlive());
        assertEquals(BigDataCloudException.Kind.Network, caught.get().getKind());
        assertTrue(caught.get().getMessage().contains("interrupted"));
    }

    @Test
    void redirectTargetDoesNotReceiveTheKey() throws Exception {
        MockWebServer origin = new MockWebServer();
        MockWebServer other = new MockWebServer();
        origin.start(InetAddress.getByName("127.0.0.1"), 0);
        other.start(InetAddress.getByName("localhost"), 0);
        try {
            origin.enqueue(
                    new MockResponse()
                            .setResponseCode(302)
                            .addHeader("Location", "http://localhost:" + other.getPort() + "/data/user-risk"));
            other.enqueue(new MockResponse().setResponseCode(200).setBody("{\"ip\":\"2001:db8::1\"}"));
            String originBase = origin.url("/").toString();
            if (originBase.endsWith("/")) {
                originBase = originBase.substring(0, originBase.length() - 1);
            }
            BigDataCloudClient redirected =
                    new BigDataCloudClient(
                            API_KEY,
                            ClientOptions.builder()
                                    .baseUrl(originBase)
                                    .maxRetries(2)
                                    .timeout(Duration.ofSeconds(2))
                                    .build());
            BigDataCloudException error =
                    assertThrows(
                            BigDataCloudException.class,
                            () -> redirected.ipGeolocation().getUserRisk(Examples.IP));
            assertEquals("unexpected redirect", error.getMessage());
            assertEquals(1, origin.getRequestCount());
            assertEquals(API_KEY, origin.takeRequest().getHeader("x-bdc-key"));
            assertNull(other.takeRequest(200, TimeUnit.MILLISECONDS));
        } finally {
            origin.shutdown();
            other.shutdown();
        }
    }

    private BigDataCloudException call() {
        return assertThrows(
                BigDataCloudException.class, () -> client.ipGeolocation().getUserRisk(Examples.IP));
    }

    private String baseUrl() {
        String base = server.url("/").toString();
        return base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
    }
}
