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
     * {@link #QuotaExceeded}. {@link #InvalidKey} is only the generic sentence "access denied or
     * your quota limit has been exceeded", compared after lower-casing, collapsing whitespace and
     * dropping one trailing full stop. Every other 403 is {@link #AccessDenied}. The word quota on
     * its own is not enough. HTTP 401 is {@link #InvalidRequest}; the API does not send that
     * status. Any other 4xx, including 408 and 429, is also {@link #InvalidRequest}. An unexpected
     * redirect (HTTP 3xx) is {@link #Server}.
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
        if (status >= 400 && status < 500) {
            return Kind.InvalidRequest;
        }
        return Kind.Server;
    }

    static Kind classify403(String description) {
        String text = normalise(description);
        if (text.contains("monthly") && text.contains("reached")) {
            return Kind.QuotaExceeded;
        }
        if (text.equals("access denied or your quota limit has been exceeded")) {
            return Kind.InvalidKey;
        }
        return Kind.AccessDenied;
    }

    /** Lower-case, collapse whitespace, and drop one trailing full stop. */
    private static String normalise(String description) {
        if (description == null) {
            return "";
        }
        String text = description.toLowerCase(java.util.Locale.ROOT).trim().replaceAll("\\s+", " ");
        if (text.endsWith(".")) {
            text = text.substring(0, text.length() - 1).trim();
        }
        return text;
    }
}
