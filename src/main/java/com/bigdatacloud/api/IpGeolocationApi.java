package com.bigdatacloud.api;

import com.bigdatacloud.HttpClient;
import com.bigdatacloud.models.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** IP Geolocation package — 13 endpoints. */
public class IpGeolocationApi {
    private final HttpClient http;
    private final String apiKey;

    public IpGeolocationApi(HttpClient http, String apiKey) {
        this.http = http;
        this.apiKey = apiKey;
    }

    /** Returns geolocation data for an IP. Pass null to use the caller's IP. */
    public IpGeolocationResponse get(String ip, String localityLanguage) {
        return http.get("ip-geolocation", params(ip, localityLanguage), IpGeolocationResponse.class);
    }

    /** Returns geolocation including confidence area polygon(s). */
    public IpGeolocationWithConfidenceAreaResponse getWithConfidenceArea(String ip, String localityLanguage) {
        return http.get("ip-geolocation-with-confidence", params(ip, localityLanguage), IpGeolocationWithConfidenceAreaResponse.class);
    }

    /** Returns full geolocation including confidence area and hazard report. */
    public IpGeolocationFullResponse getFull(String ip, String localityLanguage) {
        return http.get("ip-geolocation-full", params(ip, localityLanguage), IpGeolocationFullResponse.class);
    }

    /** Returns country information for an IP address. */
    public CountryInfo getCountryByIp(String ip, String localityLanguage) {
        Map<String, String> p = params(ip, localityLanguage);
        // Response wraps country under a "country" key — use a wrapper
        CountryByIpWrapper w = http.get("country-by-ip", p, CountryByIpWrapper.class);
        return w.country;
    }

    /** Returns detailed information about a country by ISO code. */
    public CountryInfo getCountryInfo(String countryCode, String localityLanguage) {
        Map<String, String> p = auth(new HashMap<>());
        p.put("code", countryCode);
        p.put("localityLanguage", lang(localityLanguage));
        return http.get("country-info", p, CountryInfo.class);
    }

    /** Returns a list of all countries with full details. */
    public List<CountryInfo> getAllCountries(String localityLanguage) {
        Map<String, String> p = auth(new HashMap<>());
        p.put("localityLanguage", lang(localityLanguage));
        return http.get("countries", p, CountriesResponse.class);
    }

    /** Returns a detailed hazard and threat report for an IP address. */
    public HazardReport getHazardReport(String ip) {
        Map<String, String> p = auth(new HashMap<>());
        if (ip != null) p.put("ip", ip);
        return http.get("hazard-report", p, HazardReport.class);
    }

    /** Returns a risk assessment suitable for e-commerce and sign-up flows. */
    public UserRisk getUserRisk(String ip) {
        Map<String, String> p = auth(new HashMap<>());
        if (ip != null) p.put("ip", ip);
        return http.get("user-risk", p, UserRisk.class);
    }

    /** Returns short ASN information (no peers/transit lists). */
    public AsnInfoResponse getAsnInfo(String asn, String localityLanguage) {
        Map<String, String> p = auth(new HashMap<>());
        p.put("asn", asn);
        p.put("localityLanguage", lang(localityLanguage));
        return http.get("asn-info", p, AsnInfoResponse.class);
    }

    /** Returns detailed network information for an IP address. */
    public NetworkByIpResponse getNetworkByIp(String ip, String localityLanguage) {
        Map<String, String> p = auth(new HashMap<>());
        p.put("ip", ip);
        p.put("localityLanguage", lang(localityLanguage));
        return http.get("network-by-ip", p, NetworkByIpResponse.class);
    }

    /** Returns timezone information for an IANA timezone ID (e.g. "Australia/Sydney"). */
    public TimezoneResponse getTimezoneByIanaId(String ianaTimeZoneId) {
        Map<String, String> p = auth(new HashMap<>());
        p.put("timeZoneId", ianaTimeZoneId);
        return http.get("timezone-info", p, TimezoneResponse.class);
    }

    /** Returns timezone information for an IP address. */
    public TimezoneResponse getTimezoneByIp(String ip) {
        Map<String, String> p = auth(new HashMap<>());
        if (ip != null) p.put("ip", ip);
        return http.get("timezone-by-ip", p, TimezoneResponse.class);
    }

    /** Parses a User-Agent string into device, OS and browser info. */
    public UserAgentResponse parseUserAgent(String userAgentString) {
        if (userAgentString == null || userAgentString.isBlank())
            throw new IllegalArgumentException("userAgentString must not be empty.");
        Map<String, String> p = auth(new HashMap<>());
        p.put("userAgentRaw", userAgentString);
        return http.get("user-agent-info", p, UserAgentResponse.class);
    }

    private Map<String, String> params(String ip, String localityLanguage) {
        Map<String, String> p = auth(new HashMap<>());
        if (ip != null) p.put("ip", ip);
        p.put("localityLanguage", lang(localityLanguage));
        return p;
    }

    private Map<String, String> auth(Map<String, String> p) {
        p.put("key", apiKey);
        return p;
    }

    private String lang(String l) { return (l == null || l.isBlank()) ? "en" : l; }

    // Jackson needs concrete types for List deserialization
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    static class CountryByIpWrapper { public CountryInfo country; }

    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    static class CountriesResponse extends java.util.ArrayList<CountryInfo> {}
}
