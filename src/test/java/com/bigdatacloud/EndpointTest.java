package com.bigdatacloud;

import com.bigdatacloud.models.HazardReport;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Mocked HTTP coverage for all 26 keyed endpoints. */
class EndpointTest extends MockSupport {
    @BeforeEach
    void setUp() throws Exception {
        start();
    }

    @AfterEach
    void tearDown() throws Exception {
        stop();
    }

    @Test
    void ipGeolocation() throws Exception {
        enqueue("ip-geolocation");
        var geo = client.ipGeolocation().get(Examples.IP, "en");
        take("/data/ip-geolocation", Map.of("ip", Examples.IP, "localityLanguage", "en"));
        assertFixture("ip-geolocation", geo);

        enqueue("ip-geolocation");
        client.ipGeolocation().get();
        take("/data/ip-geolocation", Map.of(), "ip", "localityLanguage");
    }

    @Test
    void ipGeolocationFull() throws Exception {
        enqueue("ip-geolocation-full");
        var full = client.ipGeolocation().getFull(Examples.IP, "fr");
        take("/data/ip-geolocation-full", Map.of("ip", Examples.IP, "localityLanguage", "fr"));
        assertFixture("ip-geolocation-full", full);
        assertNotNullHazard(full.hazardReport);
    }

    @Test
    void ipGeolocationWithConfidence() throws Exception {
        enqueue("ip-geolocation-with-confidence");
        var geo = client.ipGeolocation().getWithConfidenceArea(Examples.IP, "en");
        take(
                "/data/ip-geolocation-with-confidence",
                Map.of("ip", Examples.IP, "localityLanguage", "en"));
        assertFixture("ip-geolocation-with-confidence", geo);
    }

    @Test
    void countryByIp() throws Exception {
        enqueue("country-by-ip");
        var country = client.ipGeolocation().getCountryByIp(Examples.IP, "en");
        take("/data/country-by-ip", Map.of("ip", Examples.IP, "localityLanguage", "en"));
        assertFixture("country-by-ip", country);

        enqueue("country-by-ip");
        client.ipGeolocation().getCountryByIp(null, null);
        take("/data/country-by-ip", Map.of(), "ip", "localityLanguage");
    }

    @Test
    void countryInfo() throws Exception {
        enqueue("country-info");
        var info = client.ipGeolocation().getCountryInfo("AU", "en");
        take("/data/country-info", Map.of("code", "AU", "localityLanguage", "en"));
        assertFixture("country-info", info);
    }

    @Test
    void hazardReport() throws Exception {
        enqueue("hazard-report");
        var hazard = client.ipGeolocation().getHazardReport(Examples.IP);
        take("/data/hazard-report", Map.of("ip", Examples.IP));
        assertFixture("hazard-report", hazard);
        assertNotNullHazard(hazard);

        enqueue("hazard-report");
        client.ipGeolocation().getHazardReport(null);
        take("/data/hazard-report", Map.of(), "ip");
    }

    @Test
    void userRisk() throws Exception {
        enqueue("user-risk");
        var risk = client.ipGeolocation().getUserRiskAsync(Examples.IP).get(5, TimeUnit.SECONDS);
        take("/data/user-risk", Map.of("ip", Examples.IP));
        assertFixture("user-risk", risk);

        enqueue("user-risk");
        client.ipGeolocation().getUserRisk();
        take("/data/user-risk", Map.of(), "ip");
    }

    @Test
    void networkByIp() throws Exception {
        enqueue("network-by-ip");
        var network = client.ipGeolocation().getNetworkByIp(Examples.IP, "en");
        take("/data/network-by-ip", Map.of("ip", Examples.IP, "localityLanguage", "en"));
        assertFixture("network-by-ip", network);
    }

    @Test
    void timezoneByIp() throws Exception {
        enqueue("timezone-by-ip");
        var zone = client.ipGeolocation().getTimezoneByIp(Examples.IP, 1_700_000_000L);
        take("/data/timezone-by-ip", Map.of("ip", Examples.IP, "utcReference", "1700000000"));
        assertFixture("timezone-by-ip", zone);

        enqueue("timezone-by-ip");
        client.ipGeolocation().getTimezoneByIp(null);
        take("/data/timezone-by-ip", Map.of(), "ip", "utcReference");
    }

    @Test
    void timezoneInfo() throws Exception {
        enqueue("timezone-info");
        var zone = client.ipGeolocation().getTimezoneByIanaId(Examples.TIME_ZONE, 0L);
        take(
                "/data/timezone-info",
                Map.of("timeZoneId", Examples.TIME_ZONE, "utcReference", "0"));
        assertFixture("timezone-info", zone);
    }

    @Test
    void userAgent() throws Exception {
        enqueue("user-agent-info");
        String agent = "Mozilla/5.0 (test)";
        var parsed = client.ipGeolocation().parseUserAgent(agent);
        take("/data/user-agent-info", Map.of("userAgentRaw", agent));
        assertFixture("user-agent-info", parsed);
    }

    @Test
    void asnInfo() throws Exception {
        enqueue("asn-info");
        var asn = client.ipGeolocation().getAsnInfo(Examples.ASN, "en");
        take("/data/asn-info", Map.of("asn", Examples.ASN, "localityLanguage", "en"));
        assertFixture("asn-info", asn);
    }

    @Test
    void asnInfoFull() throws Exception {
        enqueue("asn-info-full");
        var asn = client.networkEngineering().getAsnInfoFull(Examples.ASN, "en", 10);
        take(
                "/data/asn-info-full",
                Map.of("asn", Examples.ASN, "localityLanguage", "en", "peersCap", "10"));
        assertFixture("asn-info-full", asn);

        enqueue("asn-info-full");
        client.networkEngineering().getAsnInfoFull(Examples.ASN);
        take("/data/asn-info-full", Map.of("asn", Examples.ASN), "localityLanguage", "peersCap");
    }

    @Test
    void receivingFrom() throws Exception {
        enqueue("asn-info-receiving-from");
        var page = client.networkEngineering().getReceivingFrom(Examples.ASN, 10, 0, "en");
        take(
                "/data/asn-info-receiving-from",
                Map.of("asn", Examples.ASN, "batchSize", "10", "offset", "0", "localityLanguage", "en"));
        assertFixture("asn-info-receiving-from", page);

        enqueue("asn-info-receiving-from");
        client.networkEngineering().getReceivingFrom(Examples.ASN);
        take(
                "/data/asn-info-receiving-from",
                Map.of("asn", Examples.ASN, "batchSize", "10", "offset", "0"),
                "localityLanguage");
    }

    @Test
    void transitTo() throws Exception {
        enqueue("asn-info-transit-to");
        var page = client.networkEngineering().getTransitTo(Examples.ASN, 25, 50, "en");
        take(
                "/data/asn-info-transit-to",
                Map.of("asn", Examples.ASN, "batchSize", "25", "offset", "50", "localityLanguage", "en"));
        assertFixture("asn-info-transit-to", page);
    }

    @Test
    void asnRankList() throws Exception {
        enqueue("asn-rank-list");
        var page =
                client.networkEngineering()
                        .getAsnRankList(20, 5, "organisation", "desc", "en");
        take(
                "/data/asn-rank-list",
                Map.of(
                        "batchSize",
                        "20",
                        "offset",
                        "5",
                        "sort",
                        "organisation",
                        "order",
                        "desc",
                        "localityLanguage",
                        "en"));
        assertFixture("asn-rank-list", page);

        enqueue("asn-rank-list");
        client.networkEngineering().getAsnRankList();
        take("/data/asn-rank-list", Map.of(), "batchSize", "offset", "sort", "order", "localityLanguage");
    }

    @Test
    void prefixes() throws Exception {
        enqueue("prefixes-list");
        var page =
                client.networkEngineering()
                        .getBgpPrefixes(Examples.ASN, false, 15, 0, "bgpPrefix", "asc", true, "en");
        take(
                "/data/prefixes-list",
                Map.of(
                        "asn",
                        Examples.ASN,
                        "isv4",
                        "false",
                        "batchSize",
                        "15",
                        "offset",
                        "0",
                        "sort",
                        "bgpPrefix",
                        "order",
                        "asc",
                        "bogonsOnly",
                        "true",
                        "localityLanguage",
                        "en"));
        assertFixture("prefixes-list", page);

        enqueue("prefixes-list");
        client.networkEngineering().getBgpPrefixes();
        take(
                "/data/prefixes-list",
                Map.of(),
                "asn",
                "isv4",
                "batchSize",
                "offset",
                "sort",
                "order",
                "bogonsOnly",
                "localityLanguage");

        enqueue("prefixes-list");
        client.networkEngineering()
                .getBgpPrefixes(
                        com.bigdatacloud.api.BgpPrefixesOptions.builder()
                                .asn(Examples.ASN)
                                .isv4(true)
                                .batchSize(10)
                                .build());
        take("/data/prefixes-list", Map.of("asn", Examples.ASN, "isv4", "true", "batchSize", "10"), "offset");
    }

    @Test
    void addressSpaceStatsIpv4() throws Exception {
        enqueue("address-space-stats-ipv4");
        var stats = client.networkEngineering().getAddressSpaceStatsIpv4();
        take("/data/address-space-stats-ipv4", Map.of());
        assertFixture("address-space-stats-ipv4", stats);
    }

    @Test
    void networksByCidr() throws Exception {
        enqueue("network-by-cidr");
        var networks =
                client.networkEngineering().getNetworksByCidr(Examples.CIDR, 2, "en", 20, 0);
        take(
                "/data/network-by-cidr",
                Map.of(
                        "cidr",
                        Examples.CIDR,
                        "depthLimit",
                        "2",
                        "localityLanguage",
                        "en",
                        "subnetsBatchSize",
                        "20",
                        "subnetsOffset",
                        "0"));
        assertFixture("network-by-cidr", networks);

        enqueue("network-by-cidr");
        client.networkEngineering().getNetworksByCidr(Examples.CIDR);
        take(
                "/data/network-by-cidr",
                Map.of("cidr", Examples.CIDR),
                "depthLimit",
                "localityLanguage",
                "subnetsBatchSize",
                "subnetsOffset");
    }

    @Test
    void torExitNodes() throws Exception {
        enqueue("tor-exit-nodes-list");
        var nodes = client.networkEngineering().getTorExitNodes(10, 0, "countryCode", "asc", "en");
        take(
                "/data/tor-exit-nodes-list",
                Map.of(
                        "batchSize",
                        "10",
                        "offset",
                        "0",
                        "sort",
                        "countryCode",
                        "order",
                        "asc",
                        "localityLanguage",
                        "en"));
        assertFixture("tor-exit-nodes-list", nodes);

        enqueue("tor-exit-nodes-list");
        client.networkEngineering().getTorExitNodes();
        take("/data/tor-exit-nodes-list", Map.of(), "batchSize", "offset", "sort", "order", "localityLanguage");
    }

    @Test
    void email() throws Exception {
        enqueue("email-verify");
        var email = client.verification().verifyEmail(Examples.EMAIL);
        take("/data/email-verify", Map.of("emailAddress", Examples.EMAIL));
        assertFixture("email-verify", email);
    }

    @Test
    void phone() throws Exception {
        enqueue("phone-number-validate");
        var phone = client.verification().validatePhone(Examples.PHONE, Examples.COUNTRY_CODE, "en");
        take(
                "/data/phone-number-validate",
                Map.of("number", Examples.PHONE, "countryCode", Examples.COUNTRY_CODE, "localityLanguage", "en"));
        assertFixture("phone-number-validate", phone);

        enqueue("phone-number-validate");
        client.verification().validatePhone(Examples.PHONE, Examples.COUNTRY_CODE);
        take(
                "/data/phone-number-validate",
                Map.of("number", Examples.PHONE, "countryCode", Examples.COUNTRY_CODE),
                "localityLanguage");
    }

    @Test
    void phoneByIp() throws Exception {
        enqueue("phone-number-validate-by-ip");
        var phone = client.verification().validatePhoneByIp(Examples.PHONE, Examples.IP, "en");
        take(
                "/data/phone-number-validate-by-ip",
                Map.of("number", Examples.PHONE, "ip", Examples.IP, "localityLanguage", "en"));
        assertFixture("phone-number-validate-by-ip", phone);

        enqueue("phone-number-validate-by-ip");
        client.verification().validatePhoneByIp(Examples.PHONE);
        take("/data/phone-number-validate-by-ip", Map.of("number", Examples.PHONE), "ip", "localityLanguage");
    }

    @Test
    void reverseGeocode() throws Exception {
        enqueue("reverse-geocode");
        var place =
                client.reverseGeocoding().reverseGeocode(Examples.LATITUDE, Examples.LONGITUDE, "en");
        take(
                "/data/reverse-geocode",
                Map.of(
                        "latitude",
                        Double.toString(Examples.LATITUDE),
                        "longitude",
                        Double.toString(Examples.LONGITUDE),
                        "localityLanguage",
                        "en"));
        assertFixture("reverse-geocode", place);

        enqueue("reverse-geocode");
        client.reverseGeocoding().reverseGeocode(Examples.LATITUDE, Examples.LONGITUDE);
        take(
                "/data/reverse-geocode",
                Map.of(
                        "latitude",
                        Double.toString(Examples.LATITUDE),
                        "longitude",
                        Double.toString(Examples.LONGITUDE)),
                "localityLanguage");
    }

    @Test
    void reverseGeocodeWithTimezone() throws Exception {
        enqueue("reverse-geocode-with-timezone");
        var place =
                client.reverseGeocoding()
                        .reverseGeocodeWithTimezone(Examples.LATITUDE, Examples.LONGITUDE, "en");
        take(
                "/data/reverse-geocode-with-timezone",
                Map.of(
                        "latitude",
                        Double.toString(Examples.LATITUDE),
                        "longitude",
                        Double.toString(Examples.LONGITUDE),
                        "localityLanguage",
                        "en"));
        assertFixture("reverse-geocode-with-timezone", place);
    }

    @Test
    void timezoneByLocation() throws Exception {
        enqueue("timezone-by-location");
        var zone =
                client.reverseGeocoding()
                        .getTimezoneByLocation(Examples.LATITUDE, Examples.LONGITUDE, 0L);
        take(
                "/data/timezone-by-location",
                Map.of(
                        "latitude",
                        Double.toString(Examples.LATITUDE),
                        "longitude",
                        Double.toString(Examples.LONGITUDE),
                        "utcReference",
                        "0"));
        assertFixture("timezone-by-location", zone);

        enqueue("timezone-by-location");
        client.reverseGeocoding().getTimezoneByLocation(Examples.LATITUDE, Examples.LONGITUDE);
        take(
                "/data/timezone-by-location",
                Map.of(
                        "latitude",
                        Double.toString(Examples.LATITUDE),
                        "longitude",
                        Double.toString(Examples.LONGITUDE)),
                "utcReference");
    }

    @Test
    void missingBooleansAndNumbersStayNull() throws Exception {
        server.enqueue(
                new okhttp3.mockwebserver.MockResponse()
                        .setResponseCode(200)
                        .addHeader("Content-Type", "application/json")
                        .setBody("{\"isKnownAsVpn\":false}"));
        HazardReport hazard = client.ipGeolocation().getHazardReport(Examples.IP);
        org.junit.jupiter.api.Assertions.assertEquals(Boolean.FALSE, hazard.isKnownAsVpn);
        org.junit.jupiter.api.Assertions.assertNull(hazard.isAnycast);
        org.junit.jupiter.api.Assertions.assertNull(hazard.isKnownAsTorServer);
        org.junit.jupiter.api.Assertions.assertNull(hazard.hostingLikelihood);
        org.junit.jupiter.api.Assertions.assertNull(hazard.mailServerDomain);
    }

    @Test
    void nestedUnknownFieldIsKept() throws Exception {
        server.enqueue(
                new okhttp3.mockwebserver.MockResponse()
                        .setResponseCode(200)
                        .addHeader("Content-Type", "application/json")
                        .setBody(
                                "{\"country\":{\"name\":\"Australia\",\"zzNested\":true},\"zzUnknownFutureField\":\"kept-by-passthrough\"}"));
        var geo = client.ipGeolocation().get(Examples.IP);
        org.junit.jupiter.api.Assertions.assertEquals("Australia", geo.country.name);
        org.junit.jupiter.api.Assertions.assertEquals(true, geo.country.extra("zzNested").asBoolean());
        org.junit.jupiter.api.Assertions.assertEquals(
                "kept-by-passthrough", geo.extra("zzUnknownFutureField").stringValue());
        org.junit.jupiter.api.Assertions.assertNull(geo.location);
        org.junit.jupiter.api.Assertions.assertNull(geo.isReachableGlobally);
    }

    private static void assertNotNullHazard(HazardReport hazard) {
        org.junit.jupiter.api.Assertions.assertNotNull(hazard);
        org.junit.jupiter.api.Assertions.assertNotNull(hazard.isAnycast);
    }
}
