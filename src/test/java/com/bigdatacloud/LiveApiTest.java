package com.bigdatacloud;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Live calls. Skipped unless {@code BIGDATACLOUD_API_KEY} is set. They prove the {@code x-bdc-key}
 * header is accepted. The hazard-report test logs {@code isAnycast} for the example IP.
 */
@Tag("live")
@EnabledIfEnvironmentVariable(named = "BIGDATACLOUD_API_KEY", matches = ".+")
class LiveApiTest {
    private BigDataCloudClient client() {
        return BigDataCloudClient.fromEnvironment();
    }

    @Test
    void ipGeolocation() {
        var geo = client().ipGeolocation().get(Examples.IP);
        assertEquals(Examples.IP, geo.ip);
        assertNotNull(geo.country);
        assertNotNull(geo.getRaw());
        assertFalse(geo.getRaw().toString().contains(System.getenv("BIGDATACLOUD_API_KEY")));
    }

    @Test
    void hazardReportLogsAnycast() {
        var hazard = client().ipGeolocation().getHazardReport(Examples.IP);
        System.out.println("hazardReport.isAnycast=" + hazard.isAnycast);
        assertNotNull(hazard.getRaw());
    }

    @Test
    void reverseGeocode() {
        var place = client().reverseGeocoding().reverseGeocode(Examples.LATITUDE, Examples.LONGITUDE);
        assertNotNull(place.countryCode);
        assertNotNull(place.localityLanguageRequested);
    }

    @Test
    void asnInfo() {
        var asn = client().ipGeolocation().getAsnInfo(Examples.ASN);
        assertEquals(Examples.ASN, asn.asn);
        assertNotNull(asn.organisation);
    }

    @Test
    void countryInfo() {
        var country = client().ipGeolocation().getCountryInfo("AU");
        assertEquals("AU", country.isoAlpha2);
        assertNotNull(country.name);
    }
}
