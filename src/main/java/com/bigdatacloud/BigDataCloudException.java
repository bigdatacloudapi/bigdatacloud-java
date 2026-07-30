package com.bigdatacloud;

/** Thrown when the BigDataCloud API returns an error response. */
public class BigDataCloudException extends RuntimeException {
    private final int statusCode;
    private final String responseBody;
    private final String apiDescription;

    public BigDataCloudException(String message, int statusCode, String responseBody) {
        this(message, statusCode, responseBody, null);
    }

    public BigDataCloudException(
            String message, int statusCode, String responseBody, String apiDescription) {
        super(message);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
        this.apiDescription = apiDescription;
    }

    public BigDataCloudException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 0;
        this.responseBody = "";
        this.apiDescription = null;
    }

    public int getStatusCode() { return statusCode; }
    public String getResponseBody() { return responseBody; }

    /**
     * The API's own {@code description} field, when present.
     * BigDataCloud REST errors are shaped {@code {"status":403,"description":"..."}} —
     * e.g. "access denied or your quota limit has been exceeded".
     *
     * @return the description, or null when the API did not supply one.
     */
    public String getApiDescription() { return apiDescription; }
}
