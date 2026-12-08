package com.bigdatacloud;

import java.net.URI;
import java.time.Duration;
import java.util.Locale;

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

    /** Extra attempts after the first, only for network errors, timeouts and any HTTP 5xx. */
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
         * The client must use {@link java.net.http.HttpClient.Redirect#NEVER}. The client this SDK
         * builds already does that.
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
            if (httpClient != null && httpClient.followRedirects() != java.net.http.HttpClient.Redirect.NEVER) {
                throw BigDataCloudException.configuration(
                        "A supplied HTTP client must not follow redirects, or the API key could be sent to another host.");
            }
            String normalised = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
            parseBaseUrl(normalised);
            return new ClientOptions(normalised, timeout, maxRetries, httpClient);
        }

        private static void parseBaseUrl(String baseUrl) {
            URI uri;
            try {
                uri = URI.create(baseUrl);
            } catch (IllegalArgumentException exception) {
                throw BigDataCloudException.configuration("baseUrl must be an absolute https URI.");
            }
            if (!uri.isAbsolute()
                    || uri.getScheme() == null
                    || uri.getHost() == null
                    || uri.getRawQuery() != null
                    || uri.getRawFragment() != null) {
                throw BigDataCloudException.configuration(
                        "baseUrl must be an absolute URI with no query or fragment.");
            }
            String scheme = uri.getScheme().toLowerCase(Locale.ROOT);
            String host = uri.getHost();
            boolean loopback =
                    "localhost".equalsIgnoreCase(host)
                            || "127.0.0.1".equals(host)
                            || "::1".equals(host)
                            || "[::1]".equals(host);
            if (!"https".equals(scheme) && !("http".equals(scheme) && loopback)) {
                throw BigDataCloudException.configuration(
                        "baseUrl must use https, or http on localhost, 127.0.0.1 or ::1.");
            }
        }
    }

    @Override
    public String toString() {
        return "ClientOptions{baseUrl=" + baseUrl + ", timeout=" + timeout + ", maxRetries=" + maxRetries + "}";
    }
}
