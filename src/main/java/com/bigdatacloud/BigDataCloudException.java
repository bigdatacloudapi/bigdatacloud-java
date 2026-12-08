package com.bigdatacloud;

/**
 * Failure from the BigDataCloud client. {@link #getKind()} is stable across languages. The API key
 * is never included in the message, the description or the stored body.
 */
public class BigDataCloudException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /**
     * Stable error kind. Names match the shared SDK standard.
     *
     * <p>A 403 whose description matches {@code key}, {@code unauthori} or {@code access denied} is
     * {@link #InvalidKey}, even when that sentence also contains quota words. The published
     * authentication docs use "access denied or your quota limit has been exceeded" for a missing
     * or invalid key, and a separate "monthly … has been reached" sentence for quota. Other
     * {@code quota}, {@code limit} or {@code exceed} descriptions, and the documented monthly-cap
     * sentence, are {@link #QuotaExceeded}. Anything else on 403 is {@link #AccessDenied}.
     */
    public enum Kind {
        Configuration,
        InvalidKey,
        QuotaExceeded,
        AccessDenied,
        NotFound,
        InvalidRequest,
        Server,
        Network
    }

    private final Kind kind;
    private final int statusCode;
    private final String responseBody;
    private final String apiDescription;
    private final String path;

    public BigDataCloudException(
            Kind kind,
            String message,
            int statusCode,
            String responseBody,
            String apiDescription,
            String path,
            Throwable cause) {
        super(message, cause);
        this.kind = kind;
        this.statusCode = statusCode;
        this.responseBody = responseBody == null ? "" : responseBody;
        this.apiDescription = apiDescription;
        this.path = path;
    }

    /** Kept for callers that constructed the 1.0 exception. The kind is derived from the status. */
    public BigDataCloudException(String message, int statusCode, String responseBody) {
        this(message, statusCode, responseBody, null);
    }

    /** Kept for callers that constructed the 1.0 exception. The kind is derived from the status. */
    public BigDataCloudException(
            String message, int statusCode, String responseBody, String apiDescription) {
        this(
                classify(statusCode, apiDescription),
                message,
                statusCode,
                responseBody,
                apiDescription,
                null,
                null);
    }

    /** Kept for callers that constructed the 1.0 transport exception. */
    public BigDataCloudException(String message, Throwable cause) {
        this(Kind.Network, message, 0, "", null, null, cause);
    }

    public static BigDataCloudException configuration(String message) {
        return new BigDataCloudException(Kind.Configuration, message, 0, "", null, null, null);
    }

    public Kind getKind() {
        return kind;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getResponseBody() {
        return responseBody;
    }

    /**
     * The API {@code description} field, when the error body supplied one.
     *
     * @return the description, or null when the API did not supply one
     */
    public String getApiDescription() {
        return apiDescription;
    }

    /** Request path such as {@code /data/ip-geolocation}, or null for a configuration error. */
    public String getPath() {
        return path;
    }

    static Kind classify(int status, String description) {
        if (status == 403) {
            return classify403(description);
        }
        if (status == 404) {
            return Kind.NotFound;
        }
        if (status == 400 || status == 405 || (status >= 400 && status < 500)) {
            return Kind.InvalidRequest;
        }
        if (status >= 500 || status == 0) {
            return Kind.Server;
        }
        return Kind.Server;
    }

    static Kind classify403(String description) {
        String text = description == null ? "" : description.toLowerCase(java.util.Locale.ROOT);
        boolean keyOrAccess =
                text.contains("key") || text.contains("unauthori") || text.contains("access denied");
        boolean quotaWords =
                text.contains("quota") || text.contains("limit") || text.contains("exceed");
        boolean documentedMonthlyCap =
                text.contains("monthly") && (text.contains("reached") || text.contains("maximum allowed"));
        if (documentedMonthlyCap && !text.contains("key") && !text.contains("unauthori")) {
            return Kind.QuotaExceeded;
        }
        if (keyOrAccess) {
            return Kind.InvalidKey;
        }
        if (quotaWords) {
            return Kind.QuotaExceeded;
        }
        return Kind.AccessDenied;
    }
}
