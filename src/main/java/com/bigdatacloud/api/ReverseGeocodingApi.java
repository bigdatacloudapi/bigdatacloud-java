package com.bigdatacloud.api;

import com.bigdatacloud.HttpClient;
import com.bigdatacloud.models.*;

import java.util.HashMap;
import java.util.Map;

/** Reverse Geocoding package — 3 endpoints. */
public class ReverseGeocodingApi {
    private final HttpClient http;
    private final String apiKey;

    public ReverseGeocodingApi(HttpClient http, String apiKey) {
        this.http = http;
        this.apiKey = apiKey;
    }

    /** Converts GPS coordinates to city, locality, subdivision, and country. */
    public ReverseGeocodeResponse reverseGeocode(double latitude, double longitude, String localityLanguage) {
        return http.get("reverse-geocode", params(latitude, longitude, localityLanguage), ReverseGeocodeResponse.class);
    }

    /** Converts GPS coordinates to locality and timezone in a single call. */
    public ReverseGeocodeWithTimezoneResponse reverseGeocodeWithTimezone(double latitude, double longitude, String localityLanguage) {
        return http.get("reverse-geocode-with-timezone", params(latitude, longitude, localityLanguage), ReverseGeocodeWithTimezoneResponse.class);
    }

    /** Returns timezone information for GPS coordinates. */
    public TimezoneResponse getTimezoneByLocation(double latitude, double longitude) {
        Map<String, String> p = new HashMap<>();
        p.put("key", apiKey);
        p.put("latitude", String.valueOf(latitude));
        p.put("longitude", String.valueOf(longitude));
        return http.get("timezone-by-location", p, TimezoneResponse.class);
    }

    private Map<String, String> params(double lat, double lng, String lang) {
        Map<String, String> p = new HashMap<>();
        p.put("key", apiKey);
        p.put("latitude", String.valueOf(lat));
        p.put("longitude", String.valueOf(lng));
        p.put("localityLanguage", (lang == null || lang.isBlank()) ? "en" : lang);
        return p;
    }
}
