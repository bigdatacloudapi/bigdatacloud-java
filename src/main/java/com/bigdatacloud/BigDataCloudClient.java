package com.bigdatacloud;

import com.bigdatacloud.api.IpGeolocationApi;
import com.bigdatacloud.api.NetworkEngineeringApi;
import com.bigdatacloud.api.ReverseGeocodingApi;
import com.bigdatacloud.api.VerificationApi;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Official Java client for the BigDataCloud REST APIs.
 *
 * <p>Thread-safe. Create one client and reuse it. The API key is read from {@code
 * BIGDATACLOUD_API_KEY} or passed to the constructor, and is sent only in the {@code x-bdc-key}
 * header.
 *
 * <pre>{@code
 * BigDataCloudClient client = BigDataCloudClient.fromEnvironment();
 * IpGeolocationResponse geo = client.ipGeolocation().get(Examples.IP);
 * System.out.println(geo.country.name + ", " + geo.location.city);
 * }</pre>
 */
public class BigDataCloudClient {
    /** Version taken from the Maven project version. There is no second hard-coded copy. */
    public static final String VERSION = loadVersion();

    /** For example {@code bigdatacloud-java/2.0.0 (Java 21.0.2)}. */
    public static final String USER_AGENT =
            "bigdatacloud-java/" + VERSION + " (Java " + System.getProperty("java.version") + ")";

    private final BdcHttpClient http;
    private final IpGeolocationApi ipGeolocation;
    private final ReverseGeocodingApi reverseGeocoding;
    private final VerificationApi verification;
    private final NetworkEngineeringApi networkEngineering;

    public BigDataCloudClient(String apiKey) {
        this(apiKey, ClientOptions.builder().build());
    }

    public BigDataCloudClient(String apiKey, ClientOptions options) {
        this.http = new BdcHttpClient(apiKey, options);
        this.ipGeolocation = new IpGeolocationApi(http);
        this.reverseGeocoding = new ReverseGeocodingApi(http);
        this.verification = new VerificationApi(http);
        this.networkEngineering = new NetworkEngineeringApi(http);
    }

    /**
     * Creates a client using the {@code BIGDATACLOUD_API_KEY} environment variable.
     *
     * @throws BigDataCloudException kind {@code Configuration} when the variable is missing
     */
    public static BigDataCloudClient fromEnvironment() {
        return fromEnvironment(ClientOptions.builder().build());
    }

    public static BigDataCloudClient fromEnvironment(ClientOptions options) {
        String key = System.getenv("BIGDATACLOUD_API_KEY");
        if (key != null) {
            key = key.trim();
        }
        if (key == null || key.isEmpty()) {
            throw BigDataCloudException.configuration(
                    "BIGDATACLOUD_API_KEY environment variable is not set.");
        }
        return new BigDataCloudClient(key, options);
    }

    /** IP geolocation, 12 endpoints. */
    public IpGeolocationApi ipGeolocation() {
        return ipGeolocation;
    }

    /** Reverse geocoding, 3 endpoints. */
    public ReverseGeocodingApi reverseGeocoding() {
        return reverseGeocoding;
    }

    /** Phone and email verification, 3 endpoints. */
    public VerificationApi verification() {
        return verification;
    }

    /** Network engineering, 8 endpoints. */
    public NetworkEngineeringApi networkEngineering() {
        return networkEngineering;
    }

    @Override
    public String toString() {
        return "BigDataCloudClient";
    }

    private static String loadVersion() {
        try (InputStream in =
                BigDataCloudClient.class.getResourceAsStream("/com/bigdatacloud/version.properties")) {
            if (in == null) {
                return "unknown";
            }
            Properties properties = new Properties();
            properties.load(in);
            String version = properties.getProperty("version", "").trim();
            if (version.isEmpty() || version.contains("${")) {
                return "unknown";
            }
            return version;
        } catch (IOException exception) {
            return "unknown";
        }
    }
}
