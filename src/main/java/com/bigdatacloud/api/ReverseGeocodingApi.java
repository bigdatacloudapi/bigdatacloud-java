package com.bigdatacloud.api;

import com.bigdatacloud.BdcHttpClient;
import com.bigdatacloud.models.ReverseGeocodeResponse;
import com.bigdatacloud.models.ReverseGeocodeWithTimezoneResponse;
import com.bigdatacloud.models.TimezoneResponse;
import java.util.concurrent.CompletableFuture;

/** Reverse geocoding package. Three endpoints. */
public class ReverseGeocodingApi {
    private final BdcHttpClient http;

    public ReverseGeocodingApi(BdcHttpClient http) {
        this.http = http;
    }

    public ReverseGeocodeResponse reverseGeocode(double latitude, double longitude) {
        return reverseGeocode(latitude, longitude, null);
    }

    public ReverseGeocodeResponse reverseGeocode(double latitude, double longitude, String localityLanguage) {
        return BdcHttpClient.join(reverseGeocodeAsync(latitude, longitude, localityLanguage));
    }

    public CompletableFuture<ReverseGeocodeResponse> reverseGeocodeAsync(
            double latitude, double longitude, String localityLanguage) {
        return BdcHttpClient.guard(() -> {
        Checks.latitude(latitude);
        Checks.longitude(longitude);
        return http.getAsync(
                "/data/reverse-geocode",
                Checks.query(
                        "latitude", latitude, "longitude", longitude, "localityLanguage", localityLanguage),
                ReverseGeocodeResponse.class);
        });
    }

    public ReverseGeocodeWithTimezoneResponse reverseGeocodeWithTimezone(double latitude, double longitude) {
        return reverseGeocodeWithTimezone(latitude, longitude, null);
    }

    public ReverseGeocodeWithTimezoneResponse reverseGeocodeWithTimezone(
            double latitude, double longitude, String localityLanguage) {
        return BdcHttpClient.join(reverseGeocodeWithTimezoneAsync(latitude, longitude, localityLanguage));
    }

    public CompletableFuture<ReverseGeocodeWithTimezoneResponse> reverseGeocodeWithTimezoneAsync(
            double latitude, double longitude, String localityLanguage) {
        return BdcHttpClient.guard(() -> {
        Checks.latitude(latitude);
        Checks.longitude(longitude);
        return http.getAsync(
                "/data/reverse-geocode-with-timezone",
                Checks.query(
                        "latitude", latitude, "longitude", longitude, "localityLanguage", localityLanguage),
                ReverseGeocodeWithTimezoneResponse.class);
        });
    }

    public TimezoneResponse getTimezoneByLocation(double latitude, double longitude) {
        return getTimezoneByLocation(latitude, longitude, null);
    }

    public TimezoneResponse getTimezoneByLocation(double latitude, double longitude, Long utcReference) {
        return BdcHttpClient.join(getTimezoneByLocationAsync(latitude, longitude, utcReference));
    }

    public CompletableFuture<TimezoneResponse> getTimezoneByLocationAsync(
            double latitude, double longitude, Long utcReference) {
        return BdcHttpClient.guard(() -> {
        Checks.latitude(latitude);
        Checks.longitude(longitude);
        return http.getAsync(
                "/data/timezone-by-location",
                Checks.query("latitude", latitude, "longitude", longitude, "utcReference", utcReference),
                TimezoneResponse.class);
        });
    }
}
