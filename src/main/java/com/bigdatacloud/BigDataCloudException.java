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
     * <p>On HTTP 403, a description that contains both {@code monthly} and {@code reached} is
     * {@link #QuotaExceeded}. The generic invalid-key sentence ("access denied or your quota limit
     * has been exceeded"), and any other description that names a key or says unauthorised or
     * access denied, is {@link #InvalidKey}. Any other 403 is {@link #AccessDenied}. The word
     * quota on its own is not enough. HTTP 401 is {@link #InvalidRequest}; the API does not send
     * that status.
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
        if (text.contains("monthly") && text.contains("reached")) {
            return Kind.QuotaExceeded;
        }
        if (text.contains("key") || text.contains("unauthori") || text.contains("access denied")) {
            return Kind.InvalidKey;
        }
        return Kind.AccessDenied;
    }
}
