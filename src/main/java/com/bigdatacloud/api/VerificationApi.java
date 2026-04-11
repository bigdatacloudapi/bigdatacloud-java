package com.bigdatacloud.api;

import com.bigdatacloud.HttpClient;
import com.bigdatacloud.models.*;

import java.util.HashMap;
import java.util.Map;

/** Phone &amp; Email Verification package — 3 endpoints. */
public class VerificationApi {
    private final HttpClient http;
    private final String apiKey;

    public VerificationApi(HttpClient http, String apiKey) {
        this.http = http;
        this.apiKey = apiKey;
    }

    /**
     * Validates a phone number. {@code countryCode} (e.g. "AU") is required.
     * If you know the caller's IP but not their country, use {@link #validatePhoneByIp} instead.
     */
    public PhoneValidationResponse validatePhone(String phoneNumber, String countryCode) {
        if (phoneNumber == null || phoneNumber.isBlank())
            throw new IllegalArgumentException("phoneNumber must not be empty.");
        if (countryCode == null || countryCode.isBlank())
            throw new IllegalArgumentException(
                "countryCode is required for validatePhone (e.g. \"AU\"). " +
                "If you know the caller's IP, use validatePhoneByIp instead.");
        Map<String, String> p = new HashMap<>();
        p.put("key", apiKey);
        p.put("number", phoneNumber);
        p.put("countryCode", countryCode);
        return http.get("phone-number-validate", p, PhoneValidationResponse.class);
    }

    /**
     * Validates a phone number using ip for country detection.
     * {@code ip} must be the end user's IP address — never the server's.
     */
    public PhoneValidationResponse validatePhoneByIp(String phoneNumber, String ip) {
        if (phoneNumber == null || phoneNumber.isBlank())
            throw new IllegalArgumentException("phoneNumber must not be empty.");
        if (ip == null || ip.isBlank())
            throw new IllegalArgumentException(
                "ip is required for validatePhoneByIp — pass the end user's IP. " +
                "If you know the country, use validatePhone with countryCode instead.");
        Map<String, String> p = new HashMap<>();
        p.put("key", apiKey);
        p.put("number", phoneNumber);
        p.put("ip", ip);
        return http.get("phone-number-validate-by-ip", p, PhoneValidationResponse.class);
    }

    /** Verifies an email address — checks syntax, mail server, and disposable status. */
    public EmailVerificationResponse verifyEmail(String emailAddress) {
        if (emailAddress == null || emailAddress.isBlank())
            throw new IllegalArgumentException("emailAddress must not be empty.");
        Map<String, String> p = new HashMap<>();
        p.put("key", apiKey);
        p.put("emailAddress", emailAddress);
        return http.get("email-verify", p, EmailVerificationResponse.class);
    }
}
