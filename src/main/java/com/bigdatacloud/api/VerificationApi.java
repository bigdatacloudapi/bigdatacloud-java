package com.bigdatacloud.api;

import com.bigdatacloud.BdcHttpClient;
import com.bigdatacloud.models.EmailVerificationResponse;
import com.bigdatacloud.models.PhoneValidationResponse;
import java.util.concurrent.CompletableFuture;

/** Phone and email verification. Three endpoints. */
public class VerificationApi {
    private final BdcHttpClient http;

    public VerificationApi(BdcHttpClient http) {
        this.http = http;
    }

    /**
     * Validates a phone number. {@code countryCode} is required (for example {@code au}). When you
     * know the end user's IP and not their country, use {@link #validatePhoneByIp}.
     */
    public PhoneValidationResponse validatePhone(String number, String countryCode) {
        return validatePhone(number, countryCode, null);
    }

    public PhoneValidationResponse validatePhone(String number, String countryCode, String localityLanguage) {
        return BdcHttpClient.join(validatePhoneAsync(number, countryCode, localityLanguage));
    }

    public CompletableFuture<PhoneValidationResponse> validatePhoneAsync(
            String number, String countryCode, String localityLanguage) {
        return BdcHttpClient.guard(() -> {
        Checks.requireText(number, "number");
        Checks.requireText(countryCode, "countryCode");
        return http.getAsync(
                "/data/phone-number-validate",
                Checks.query("number", number, "countryCode", countryCode, "localityLanguage", localityLanguage),
                PhoneValidationResponse.class);
        });
    }

    /**
     * Validates a phone number. Omit {@code ip} (pass null) to use the caller address. Pass the end
     * user's address when this client runs on a server.
     */
    public PhoneValidationResponse validatePhoneByIp(String number) {
        return validatePhoneByIp(number, null, null);
    }

    public PhoneValidationResponse validatePhoneByIp(String number, String ip) {
        return validatePhoneByIp(number, ip, null);
    }

    public PhoneValidationResponse validatePhoneByIp(String number, String ip, String localityLanguage) {
        return BdcHttpClient.join(validatePhoneByIpAsync(number, ip, localityLanguage));
    }

    public CompletableFuture<PhoneValidationResponse> validatePhoneByIpAsync(
            String number, String ip, String localityLanguage) {
        return BdcHttpClient.guard(() -> {
        Checks.requireText(number, "number");
        String address = ip == null || ip.isBlank() ? null : ip;
        return http.getAsync(
                "/data/phone-number-validate-by-ip",
                Checks.query("number", number, "ip", address, "localityLanguage", localityLanguage),
                PhoneValidationResponse.class);
        });
    }

    public EmailVerificationResponse verifyEmail(String emailAddress) {
        return BdcHttpClient.join(verifyEmailAsync(emailAddress));
    }

    public CompletableFuture<EmailVerificationResponse> verifyEmailAsync(String emailAddress) {
        return BdcHttpClient.guard(() -> {
        Checks.requireText(emailAddress, "emailAddress");
        return http.getAsync(
                "/data/email-verify",
                Checks.query("emailAddress", emailAddress),
                EmailVerificationResponse.class);
        });
    }
}
