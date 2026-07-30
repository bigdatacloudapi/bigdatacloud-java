package com.bigdatacloud;

import com.bigdatacloud.models.GeoPoint;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Test suite for the BigDataCloud Java SDK.
 *
 * <p>Mirrors the canonical suite in bigdatacloud-dotnet:
 * <ul>
 *   <li>construction / validation</li>
 *   <li>REST error handling (status, body, apiDescription)</li>
 *   <li>confidence-area multi-polygon splitting</li>
 *   <li>transport metadata (User-Agent)</li>
 *   <li>API key never leaked into errors</li>
 * </ul>
 *
 * <p>Run: {@code mvn test}. Live tests run only when BIGDATACLOUD_API_KEY is set.
 */
class SdkTest {

    // ── Construction ─────────────────────────────────────────────────────────

    @Test
    void emptyApiKeyThrows() {
        assertThrows(IllegalArgumentException.class, () -> new BigDataCloudClient(""));
    }

    @Test
    void whitespaceApiKeyThrows() {
        assertThrows(IllegalArgumentException.class, () -> new BigDataCloudClient("   "));
    }

    @Test
    void validApiKeyExposesAllGroups() {
        BigDataCloudClient c = new BigDataCloudClient("test-key");
        assertNotNull(c.ipGeolocation());
        assertNotNull(c.reverseGeocoding());
        assertNotNull(c.verification());
        assertNotNull(c.networkEngineering());
    }

    // ── Transport metadata ───────────────────────────────────────────────────

    @Test
    void userAgentIdentifiesSdkAndVersion() {
        assertTrue(HttpClient.USER_AGENT.startsWith("bigdatacloud-java/"),
                "got " + HttpClient.USER_AGENT);
        assertTrue(HttpClient.USER_AGENT.contains(HttpClient.VERSION));
        assertTrue(HttpClient.USER_AGENT.contains("Java"));
    }

    @Test
    void versionIsSemver() {
        assertTrue(HttpClient.VERSION.matches("\\d+\\.\\d+\\.\\d+"),
                "VERSION must be semver, got " + HttpClient.VERSION);
    }

    // ── Error handling ───────────────────────────────────────────────────────

    @Test
    void exceptionExposesDescriptionAndBody() {
        String body = "{\"status\":403,\"description\":\"access denied or your quota limit has been exceeded\"}";
        BigDataCloudException e = new BigDataCloudException(
                "BigDataCloud API error 403 on 'ip-geolocation': access denied or your quota limit has been exceeded",
                403, body, "access denied or your quota limit has been exceeded");

        assertEquals(403, e.getStatusCode());
        assertFalse(e.getResponseBody().isEmpty());
        assertEquals("access denied or your quota limit has been exceeded", e.getApiDescription());
        assertTrue(e.getMessage().contains("quota limit"));
    }

    @Test
    void exceptionDefaultsApiDescriptionToNull() {
        BigDataCloudException e = new BigDataCloudException("generic", 500, "<html>500</html>");
        assertNull(e.getApiDescription());
        assertEquals(500, e.getStatusCode());
    }

    // ── Confidence area ──────────────────────────────────────────────────────

    private static GeoPoint point(double lat, double lng) {
        GeoPoint p = new GeoPoint();
        p.latitude = lat;
        p.longitude = lng;
        return p;
    }

    @Test
    void splitIntoPolygonsEmptyInput() {
        assertTrue(ConfidenceAreaHelper.splitIntoPolygons(null).isEmpty());
        assertTrue(ConfidenceAreaHelper.splitIntoPolygons(new ArrayList<>()).isEmpty());
    }

    @Test
    void splitIntoPolygonsMultiPolygon() {
        List<GeoPoint> pts = new ArrayList<>();
        for (int poly = 0; poly < 3; poly++) {
            double base = poly * 10;
            pts.add(point(base, 0));
            pts.add(point(base, 1));
            pts.add(point(base + 1, 1));
            pts.add(point(base, 0)); // close
        }

        List<List<GeoPoint>> rings = ConfidenceAreaHelper.splitIntoPolygons(pts);
        assertEquals(3, rings.size());
        rings.forEach(r -> assertEquals(4, r.size()));
    }

    @Test
    void trailingUnclosedRingIsNotDropped() {
        List<GeoPoint> pts = new ArrayList<>(List.of(
                point(0, 0), point(0, 1), point(1, 1), point(0, 0), // closed
                point(5, 5), point(5, 6), point(6, 6)               // unclosed
        ));

        List<List<GeoPoint>> rings = ConfidenceAreaHelper.splitIntoPolygons(pts);
        assertEquals(2, rings.size(),
                "trailing unclosed ring must not be silently dropped");
    }

    // ── Live integration ─────────────────────────────────────────────────────

    @Test
    @EnabledIfEnvironmentVariable(named = "BIGDATACLOUD_API_KEY", matches = ".+")
    void liveIpGeolocationAndConfidenceArea() {
        BigDataCloudClient c = new BigDataCloudClient(System.getenv("BIGDATACLOUD_API_KEY"));
        var geo = c.ipGeolocation().getFull("1.1.1.1", "en");
        assertEquals("1.1.1.1", geo.ip);

        List<List<GeoPoint>> rings = ConfidenceAreaHelper.splitIntoPolygons(geo.confidenceArea);
        assertTrue(rings.size() >= 1);

        for (List<GeoPoint> ring : rings) {
            GeoPoint first = ring.get(0);
            GeoPoint last = ring.get(ring.size() - 1);
            assertEquals(first.latitude, last.latitude, 1e-5);
            assertEquals(first.longitude, last.longitude, 1e-5);
        }
    }

    @Test
    @EnabledIfEnvironmentVariable(named = "BIGDATACLOUD_API_KEY", matches = ".+")
    void liveInvalidKeySurfacesApiDescription() {
        BigDataCloudClient bad = new BigDataCloudClient("INVALID");

        BigDataCloudException e = assertThrows(BigDataCloudException.class,
                () -> bad.ipGeolocation().get("1.1.1.1", "en"));

        assertEquals(403, e.getStatusCode());
        assertNotNull(e.getApiDescription());
        assertFalse(e.getApiDescription().isEmpty());
        assertFalse(e.getMessage().contains("INVALID"),
                "the API key must never appear in an error message");
    }
}
