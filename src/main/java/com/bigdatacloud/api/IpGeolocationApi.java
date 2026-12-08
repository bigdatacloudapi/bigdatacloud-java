package com.bigdatacloud.api;

import com.bigdatacloud.BdcHttpClient;
import com.bigdatacloud.models.AsnInfoResponse;
import com.bigdatacloud.models.CountryByIpResponse;
import com.bigdatacloud.models.CountryInfo;
import com.bigdatacloud.models.HazardReport;
import com.bigdatacloud.models.IpGeolocationFullResponse;
import com.bigdatacloud.models.IpGeolocationResponse;
import com.bigdatacloud.models.IpGeolocationWithConfidenceAreaResponse;
import com.bigdatacloud.models.NetworkByIpResponse;
import com.bigdatacloud.models.TimezoneResponse;
import com.bigdatacloud.models.UserAgentResponse;
import com.bigdatacloud.models.UserRisk;
import java.util.concurrent.CompletableFuture;

/** IP geolocation package. Twelve endpoints. Optional parameters are omitted unless you set them. */
public class IpGeolocationApi {
    private final BdcHttpClient http;

    public IpGeolocationApi(BdcHttpClient http) {
        this.http = http;
    }

    /** Geolocation for the caller address. */
    public IpGeolocationResponse get() {
        return get(null, null);
    }

    /** Geolocation for {@code ip}. Pass null to use the caller address. */
    public IpGeolocationResponse get(String ip) {
        return get(ip, null);
    }

    public IpGeolocationResponse get(String ip, String localityLanguage) {
        return BdcHttpClient.join(getAsync(ip, localityLanguage));
    }

    public CompletableFuture<IpGeolocationResponse> getAsync(String ip, String localityLanguage) {
        return http.getAsync(
                "/data/ip-geolocation",
                Checks.query("ip", ip, "localityLanguage", localityLanguage),
                IpGeolocationResponse.class);
    }

    public IpGeolocationWithConfidenceAreaResponse getWithConfidenceArea(String ip) {
        return getWithConfidenceArea(ip, null);
    }

    public IpGeolocationWithConfidenceAreaResponse getWithConfidenceArea(
            String ip, String localityLanguage) {
        return BdcHttpClient.join(getWithConfidenceAreaAsync(ip, localityLanguage));
    }

    public CompletableFuture<IpGeolocationWithConfidenceAreaResponse> getWithConfidenceAreaAsync(
            String ip, String localityLanguage) {
        return http.getAsync(
                "/data/ip-geolocation-with-confidence",
                Checks.query("ip", ip, "localityLanguage", localityLanguage),
                IpGeolocationWithConfidenceAreaResponse.class);
    }

    public IpGeolocationFullResponse getFull(String ip) {
        return getFull(ip, null);
    }

    public IpGeolocationFullResponse getFull(String ip, String localityLanguage) {
        return BdcHttpClient.join(getFullAsync(ip, localityLanguage));
    }

    public CompletableFuture<IpGeolocationFullResponse> getFullAsync(String ip, String localityLanguage) {
        return http.getAsync(
                "/data/ip-geolocation-full",
                Checks.query("ip", ip, "localityLanguage", localityLanguage),
                IpGeolocationFullResponse.class);
    }

    public CountryByIpResponse getCountryByIp(String ip) {
        return getCountryByIp(ip, null);
    }

    public CountryByIpResponse getCountryByIp(String ip, String localityLanguage) {
        return BdcHttpClient.join(getCountryByIpAsync(ip, localityLanguage));
    }

    public CompletableFuture<CountryByIpResponse> getCountryByIpAsync(String ip, String localityLanguage) {
        return http.getAsync(
                "/data/country-by-ip",
                Checks.query("ip", ip, "localityLanguage", localityLanguage),
                CountryByIpResponse.class);
    }

    public CountryInfo getCountryInfo(String code) {
        return getCountryInfo(code, null);
    }

    public CountryInfo getCountryInfo(String code, String localityLanguage) {
        return BdcHttpClient.join(getCountryInfoAsync(code, localityLanguage));
    }

    public CompletableFuture<CountryInfo> getCountryInfoAsync(String code, String localityLanguage) {
        return BdcHttpClient.guard(() -> {
        Checks.requireText(code, "code");
        return http.getAsync(
                "/data/country-info",
                Checks.query("code", code, "localityLanguage", localityLanguage),
                CountryInfo.class);
        });
    }

    public HazardReport getHazardReport() {
        return getHazardReport(null);
    }

    public HazardReport getHazardReport(String ip) {
        return BdcHttpClient.join(getHazardReportAsync(ip));
    }

    public CompletableFuture<HazardReport> getHazardReportAsync(String ip) {
        return http.getAsync("/data/hazard-report", Checks.query("ip", ip), HazardReport.class);
    }

    public UserRisk getUserRisk() {
        return getUserRisk(null);
    }

    public UserRisk getUserRisk(String ip) {
        return BdcHttpClient.join(getUserRiskAsync(ip));
    }

    public CompletableFuture<UserRisk> getUserRiskAsync(String ip) {
        return http.getAsync("/data/user-risk", Checks.query("ip", ip), UserRisk.class);
    }

    public AsnInfoResponse getAsnInfo(String asn) {
        return getAsnInfo(asn, null);
    }

    public AsnInfoResponse getAsnInfo(String asn, String localityLanguage) {
        return BdcHttpClient.join(getAsnInfoAsync(asn, localityLanguage));
    }

    public CompletableFuture<AsnInfoResponse> getAsnInfoAsync(String asn, String localityLanguage) {
        return BdcHttpClient.guard(() -> {
        Checks.requireText(asn, "asn");
        return http.getAsync(
                "/data/asn-info",
                Checks.query("asn", asn, "localityLanguage", localityLanguage),
                AsnInfoResponse.class);
        });
    }

    public NetworkByIpResponse getNetworkByIp(String ip) {
        return getNetworkByIp(ip, null);
    }

    public NetworkByIpResponse getNetworkByIp(String ip, String localityLanguage) {
        return BdcHttpClient.join(getNetworkByIpAsync(ip, localityLanguage));
    }

    public CompletableFuture<NetworkByIpResponse> getNetworkByIpAsync(String ip, String localityLanguage) {
        return http.getAsync(
                "/data/network-by-ip",
                Checks.query("ip", ip, "localityLanguage", localityLanguage),
                NetworkByIpResponse.class);
    }

    public TimezoneResponse getTimezoneByIanaId(String timeZoneId) {
        return getTimezoneByIanaId(timeZoneId, null);
    }

    public TimezoneResponse getTimezoneByIanaId(String timeZoneId, Long utcReference) {
        return BdcHttpClient.join(getTimezoneByIanaIdAsync(timeZoneId, utcReference));
    }

    public CompletableFuture<TimezoneResponse> getTimezoneByIanaIdAsync(String timeZoneId, Long utcReference) {
        return BdcHttpClient.guard(() -> {
        Checks.requireText(timeZoneId, "timeZoneId");
        return http.getAsync(
                "/data/timezone-info",
                Checks.query("timeZoneId", timeZoneId, "utcReference", utcReference),
                TimezoneResponse.class);
        });
    }

    public TimezoneResponse getTimezoneByIp() {
        return getTimezoneByIp(null, null);
    }

    public TimezoneResponse getTimezoneByIp(String ip) {
        return getTimezoneByIp(ip, null);
    }

    public TimezoneResponse getTimezoneByIp(String ip, Long utcReference) {
        return BdcHttpClient.join(getTimezoneByIpAsync(ip, utcReference));
    }

    public CompletableFuture<TimezoneResponse> getTimezoneByIpAsync(String ip, Long utcReference) {
        return http.getAsync(
                "/data/timezone-by-ip",
                Checks.query("ip", ip, "utcReference", utcReference),
                TimezoneResponse.class);
    }

    public UserAgentResponse parseUserAgent(String userAgentRaw) {
        return BdcHttpClient.join(parseUserAgentAsync(userAgentRaw));
    }

    public CompletableFuture<UserAgentResponse> parseUserAgentAsync(String userAgentRaw) {
        return BdcHttpClient.guard(() -> {
        Checks.requireText(userAgentRaw, "userAgentRaw");
        return http.getAsync(
                "/data/user-agent-info",
                Checks.query("userAgentRaw", userAgentRaw),
                UserAgentResponse.class);
        });
    }
}
