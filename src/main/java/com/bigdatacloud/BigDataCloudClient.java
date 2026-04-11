package com.bigdatacloud;

import com.bigdatacloud.api.*;

/**
 * Official Java client for BigDataCloud APIs.
 *
 * <p>Thread-safe — create once and reuse across your application.
 *
 * <pre>{@code
 * // Reads BIGDATACLOUD_API_KEY from environment
 * BigDataCloudClient client = BigDataCloudClient.fromEnvironment();
 *
 * // Or pass the key directly
 * BigDataCloudClient client = new BigDataCloudClient("your-api-key");
 *
 * // IP Geolocation
 * IpGeolocationResponse geo = client.ipGeolocation().get("1.1.1.1", "en");
 * System.out.println(geo.location.city + ", " + geo.country.name);
 * }</pre>
 */
public class BigDataCloudClient {
    private static final String BASE_URL = "https://api-bdc.net/data/";

    private final IpGeolocationApi ipGeolocation;
    private final ReverseGeocodingApi reverseGeocoding;
    private final VerificationApi verification;
    private final NetworkEngineeringApi networkEngineering;

    public BigDataCloudClient(String apiKey) {
        if (apiKey == null || apiKey.isBlank())
            throw new IllegalArgumentException("BigDataCloud API key must not be empty.");
        HttpClient http = new HttpClient(BASE_URL);
        this.ipGeolocation = new IpGeolocationApi(http, apiKey);
        this.reverseGeocoding = new ReverseGeocodingApi(http, apiKey);
        this.verification = new VerificationApi(http, apiKey);
        this.networkEngineering = new NetworkEngineeringApi(http, apiKey);
    }

    /**
     * Creates a client reading the API key from the {@code BIGDATACLOUD_API_KEY} environment variable.
     *
     * @throws IllegalStateException if the environment variable is not set.
     */
    public static BigDataCloudClient fromEnvironment() {
        String key = System.getenv("BIGDATACLOUD_API_KEY");
        if (key == null || key.isBlank())
            throw new IllegalStateException(
                "BIGDATACLOUD_API_KEY environment variable is not set. " +
                "Set it with: export BIGDATACLOUD_API_KEY=your-key-here");
        return new BigDataCloudClient(key);
    }

    /** IP Geolocation package — 13 endpoints. */
    public IpGeolocationApi ipGeolocation() { return ipGeolocation; }

    /** Reverse Geocoding package — 3 endpoints. */
    public ReverseGeocodingApi reverseGeocoding() { return reverseGeocoding; }

    /** Phone &amp; Email Verification package — 3 endpoints. */
    public VerificationApi verification() { return verification; }

    /** Network Engineering package — 7 endpoints. */
    public NetworkEngineeringApi networkEngineering() { return networkEngineering; }
}
