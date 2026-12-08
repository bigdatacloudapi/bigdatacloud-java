package com.bigdatacloud;

import com.bigdatacloud.models.GeoPoint;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Construction, validation, confidence-area splitting and the raw request escape hatch. */
class SdkTest extends MockSupport {
    @BeforeEach
    void setUp() throws Exception {
        start();
    }

    @AfterEach
    void tearDown() throws Exception {
        stop();
    }

    @Test
    void emptyApiKeyThrowsConfiguration() {
        BigDataCloudException error =
                assertThrows(BigDataCloudException.class, () -> new BigDataCloudClient(""));
        assertEquals(BigDataCloudException.Kind.Configuration, error.getKind());
        assertThrows(BigDataCloudException.class, () -> new BigDataCloudClient("   "));
        assertThrows(BigDataCloudException.class, () -> new BigDataCloudClient(null));
    }

    @Test
    void missingEnvironmentVariableThrowsConfiguration() {
        String existing = System.getenv("BIGDATACLOUD_API_KEY");
        Assumptions.assumeTrue(existing == null || existing.isBlank());
        BigDataCloudException error =
                assertThrows(BigDataCloudException.class, BigDataCloudClient::fromEnvironment);
        assertEquals(BigDataCloudException.Kind.Configuration, error.getKind());
        assertTrue(error.getMessage().contains("BIGDATACLOUD_API_KEY"));
    }

    @Test
    void clientExposesFourGroups() {
        assertNotNull(client.ipGeolocation());
        assertNotNull(client.reverseGeocoding());
        assertNotNull(client.verification());
        assertNotNull(client.networkEngineering());
    }

    @Test
    void userAgentReadsTheMavenVersion() {
        assertTrue(BigDataCloudClient.VERSION.matches("\\d+\\.\\d+\\.\\d+"), BigDataCloudClient.VERSION);
        assertEquals("1.1.0", BigDataCloudClient.VERSION);
        assertTrue(BigDataCloudClient.USER_AGENT.startsWith("bigdatacloud-java/1.1.0"));
        assertTrue(BigDataCloudClient.USER_AGENT.contains("Java"));
    }

    @Test
    void legacyConstructorDerivesKind() {
        BigDataCloudException error =
                new BigDataCloudException(
                        "BigDataCloud API error 403",
                        403,
                        "{}",
                        "access denied or your quota limit has been exceeded");
        assertEquals(BigDataCloudException.Kind.InvalidKey, error.getKind());
        assertEquals(403, error.getStatusCode());
    }

    @Test
    void rejectsEmptyRequiredValuesAndOutOfRangeCoordinatesBeforeAnyRequest() {
        assertEquals(
                BigDataCloudException.Kind.Configuration,
                assertThrows(BigDataCloudException.class, () -> client.ipGeolocation().getAsnInfo(" "))
                        .getKind());
        assertEquals(
                BigDataCloudException.Kind.Configuration,
                assertThrows(BigDataCloudException.class, () -> client.ipGeolocation().getCountryInfo(""))
                        .getKind());
        assertEquals(
                BigDataCloudException.Kind.Configuration,
                assertThrows(BigDataCloudException.class, () -> client.ipGeolocation().parseUserAgent(""))
                        .getKind());
        assertEquals(
                BigDataCloudException.Kind.Configuration,
                assertThrows(BigDataCloudException.class, () -> client.verification().verifyEmail("  "))
                        .getKind());
        assertEquals(
                BigDataCloudException.Kind.Configuration,
                assertThrows(
                                BigDataCloudException.class,
                                () -> client.verification().validatePhone("", Examples.COUNTRY_CODE))
                        .getKind());
        assertEquals(
                BigDataCloudException.Kind.Configuration,
                assertThrows(BigDataCloudException.class, () -> client.verification().validatePhone("1", ""))
                        .getKind());
        assertEquals(
                BigDataCloudException.Kind.Configuration,
                assertThrows(
                                BigDataCloudException.class,
                                () -> client.reverseGeocoding().reverseGeocode(91, Examples.LONGITUDE))
                        .getKind());
        assertEquals(
                BigDataCloudException.Kind.Configuration,
                assertThrows(
                                BigDataCloudException.class,
                                () -> client.reverseGeocoding().reverseGeocode(Examples.LATITUDE, 181))
                        .getKind());
        assertEquals(
                BigDataCloudException.Kind.Configuration,
                assertThrows(
                                BigDataCloudException.class,
                                () -> client.networkEngineering().getReceivingFrom(Examples.ASN, 51, 0))
                        .getKind());
        assertEquals(
                BigDataCloudException.Kind.Configuration,
                assertThrows(
                                BigDataCloudException.class,
                                () -> client.networkEngineering().getAsnRankList(1001, 0))
                        .getKind());
        assertEquals(
                BigDataCloudException.Kind.Configuration,
                assertThrows(
                                BigDataCloudException.class,
                                () -> client.networkEngineering().getAsnInfoFull(Examples.ASN, "en", 51))
                        .getKind());
        assertEquals(
                BigDataCloudException.Kind.Configuration,
                assertThrows(
                                BigDataCloudException.class,
                                () -> client.networkEngineering().getNetworksByCidr(Examples.CIDR, null, null, 21, 0))
                        .getKind());
        assertEquals(0, server.getRequestCount());
    }

    @Test
    void requestEscapeHatchStaysUnderDataAndKeepsTheKeyOutOfTheUrl() throws Exception {
        enqueue("user-risk");
        JsonNode body = client.request("/data/user-risk", Map.of("ip", Examples.IP));
        take("/data/user-risk", Map.of("ip", Examples.IP));
        assertEquals("kept-by-passthrough", body.get("zzUnknownFutureField").asText());

        assertEquals(
                BigDataCloudException.Kind.Configuration,
                assertThrows(BigDataCloudException.class, () -> client.request("/other", Map.of())).getKind());
        assertEquals(
                BigDataCloudException.Kind.Configuration,
                assertThrows(BigDataCloudException.class, () -> client.request("/data/../secret", Map.of()))
                        .getKind());
        assertEquals(
                BigDataCloudException.Kind.Configuration,
                assertThrows(
                                BigDataCloudException.class,
                                () -> client.request("/data/user-risk", Map.of("key", "nope")))
                        .getKind());
        assertEquals(1, server.getRequestCount());
    }

    @Test
    void splitIntoPolygonsEmptyInput() {
        assertTrue(ConfidenceAreaHelper.splitIntoPolygons(null).isEmpty());
        assertTrue(ConfidenceAreaHelper.splitIntoPolygons(new ArrayList<>()).isEmpty());
    }

    @Test
    void splitIntoPolygonsMultiPolygon() {
        List<GeoPoint> points = new ArrayList<>();
        for (int polygon = 0; polygon < 3; polygon++) {
            double base = polygon * 10;
            points.add(point(base, 0));
            points.add(point(base, 1));
            points.add(point(base + 1, 1));
            points.add(point(base, 0));
        }
        List<List<GeoPoint>> rings = ConfidenceAreaHelper.splitIntoPolygons(points);
        assertEquals(3, rings.size());
        rings.forEach(ring -> assertEquals(4, ring.size()));
    }

    @Test
    void trailingUnclosedRingIsNotDropped() {
        List<GeoPoint> points =
                new ArrayList<>(
                        List.of(
                                point(0, 0),
                                point(0, 1),
                                point(1, 1),
                                point(0, 0),
                                point(5, 5),
                                point(5, 6),
                                point(6, 6)));
        List<List<GeoPoint>> rings = ConfidenceAreaHelper.splitIntoPolygons(points);
        assertEquals(2, rings.size());
    }

    private static GeoPoint point(double latitude, double longitude) {
        GeoPoint point = new GeoPoint();
        point.latitude = latitude;
        point.longitude = longitude;
        return point;
    }
}
