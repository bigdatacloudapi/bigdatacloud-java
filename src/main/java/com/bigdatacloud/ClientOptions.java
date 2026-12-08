package com.bigdatacloud;

import java.time.Duration;

/** Timeouts, retries and the optional HTTP client used by {@link BigDataCloudClient}. */
public final class ClientOptions {
    private final String baseUrl;
    private final Duration timeout;
    private final int maxRetries;
    private final java.net.http.HttpClient httpClient;

    private ClientOptions(
            String baseUrl, Duration timeout, int maxRetries, java.net.http.HttpClient httpClient) {
        this.baseUrl = baseUrl;
        this.timeout = timeout;
        this.maxRetries = maxRetries;
        this.httpClient = httpClient;
    }

    public static Builder builder() {
        return new Builder();
    }

    public String baseUrl() {
        return baseUrl;
    }

    public Duration timeout() {
        return timeout;
    }

    /** Extra attempts after the first, only for network errors and HTTP 500, 502, 503 and 504. */
    public int maxRetries() {
        return maxRetries;
    }

    public java.net.http.HttpClient httpClient() {
        return httpClient;
    }

    public static final class Builder {
        private String baseUrl = "https://api-bdc.net";
        private Duration timeout = Duration.ofSeconds(30);
        private int maxRetries = 2;
        private java.net.http.HttpClient httpClient;

        public Builder baseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
            return this;
        }

        public Builder timeout(Duration timeout) {
            this.timeout = timeout;
            return this;
        }

        public Builder maxRetries(int maxRetries) {
            this.maxRetries = maxRetries;
            return this;
        }

        /**
         * Replaces the JDK HTTP client. Useful in tests. Timeouts on this client are the caller's.
         * Use {@link java.net.http.HttpClient.Redirect#NEVER} so {@code x-bdc-key} is not sent to a
         * redirect target. The client this SDK builds already does that.
         */
        public Builder httpClient(java.net.http.HttpClient httpClient) {
            this.httpClient = httpClient;
            return this;
        }

        public ClientOptions build() {
            if (baseUrl == null || baseUrl.isBlank()) {
                throw BigDataCloudException.configuration("baseUrl must not be empty.");
            }
            if (timeout == null || timeout.isZero() || timeout.isNegative()) {
                throw BigDataCloudException.configuration("timeout must be positive.");
            }
            if (maxRetries < 0) {
                throw BigDataCloudException.configuration("maxRetries must not be negative.");
            }
            String normalised = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
            return new ClientOptions(normalised, timeout, maxRetries, httpClient);
        }
    }
}
