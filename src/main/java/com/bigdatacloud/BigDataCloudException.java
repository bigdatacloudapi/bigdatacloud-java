package com.bigdatacloud;

/** Thrown when the BigDataCloud API returns an error response. */
public class BigDataCloudException extends RuntimeException {
    private final int statusCode;
    private final String responseBody;

    public BigDataCloudException(String message, int statusCode, String responseBody) {
        super(message);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public BigDataCloudException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 0;
        this.responseBody = "";
    }

    public int getStatusCode() { return statusCode; }
    public String getResponseBody() { return responseBody; }
}
