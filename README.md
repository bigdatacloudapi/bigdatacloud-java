# BigDataCloud Java SDK

Official Java client for the BigDataCloud IP geolocation, network engineering, phone and email verification, and reverse geocoding APIs.

[![CI](https://github.com/bigdatacloudapi/bigdatacloud-java/actions/workflows/ci.yml/badge.svg)](https://github.com/bigdatacloudapi/bigdatacloud-java/actions/workflows/ci.yml)
[![Licence: MIT](https://img.shields.io/badge/licence-MIT-yellow.svg)](LICENSE)
![Maven Central](https://img.shields.io/badge/Maven%20Central-not%20published%20yet-lightgrey)

Requires Java 17 or newer (tested on 17, 21 and 25). Uses the JDK `HttpClient` and Jackson.

## Get an API key

Create an account at [bigdatacloud.com/login](https://www.bigdatacloud.com/login). No credit card is required. The key is on the dashboard under Account → Credentials.

## Install

`com.bigdatacloud:bigdatacloud` is **not on Maven Central yet**. The coordinates below are reserved for version 2.0.0 and will not resolve until the first publication is approved. Until then, build from this repository:

```bash
git clone https://github.com/bigdatacloudapi/bigdatacloud-java.git
cd bigdatacloud-java && mvn -DskipTests install
```

After publication, the dependency will be:

```xml
<dependency>
    <groupId>com.bigdatacloud</groupId>
    <artifactId>bigdatacloud</artifactId>
    <version>2.0.0</version>
</dependency>
```

```groovy
implementation 'com.bigdatacloud:bigdatacloud:2.0.0'
```

## Quick-start

The client reads the key from the environment variable `BIGDATACLOUD_API_KEY`.

```java
import com.bigdatacloud.BigDataCloudClient;
import com.bigdatacloud.models.IpGeolocationResponse;
BigDataCloudClient client = BigDataCloudClient.fromEnvironment();
IpGeolocationResponse geo = client.ipGeolocation().get("54.91.86.70");
System.out.println(geo.country.name + ", " + geo.location.city);
```

Samples and tests use the same address as `com.bigdatacloud.Examples.IP`, so it can be changed in one place in code. The literal above is repeated so this snippet stays copy-paste runnable.

## Authentication

Set `BIGDATACLOUD_API_KEY` and call `BigDataCloudClient.fromEnvironment()`, or pass the key to `new BigDataCloudClient(apiKey)`. Every request sends it in the `x-bdc-key` header. The SDK does not put the key in the URL, in logs, or in exception text. A stored error body replaces the key with `[redacted]`.

This is a server-side client. The HTTP client does not follow redirects, so `x-bdc-key` stays on `api-bdc.net`. Do not ship the key in a browser, a mobile app, or any other client-side bundle. For keyless client-side geocoding, use the packages on the [SDK page](https://www.bigdatacloud.com/docs/sdks) and the [free APIs](https://www.bigdatacloud.com/free-api), including `bigdatacloud-reverse-geocode-client`, `@bigdatacloudapi/react-reverse-geocode-client` and `@bigdatacloudapi/vue-reverse-geocode-client`.

`ClientOptions` can set the base URL (default `https://api-bdc.net`), the timeout (default 30 seconds) and `maxRetries` (default 2). You can also supply your own `java.net.http.HttpClient`.

## All endpoints

Optional parameters are sent only when you set them. The server applies its documented defaults. `getReceivingFrom` and `getTransitTo` always send `batchSize` and `offset`, which default to 10 and 0. Pass null for `ip` when you want the caller's address.

| Group | Method | Endpoint | Docs |
|---|---|---|---|
| ipGeolocation | `getAsnInfo` | `/data/asn-info` | [docs](https://www.bigdatacloud.com/docs/ip-geolocation/asn-short-info-api) |
| ipGeolocation | `getCountryByIp` | `/data/country-by-ip` | [docs](https://www.bigdatacloud.com/docs/ip-geolocation/country-by-ip-address-api) |
| ipGeolocation | `getCountryInfo` | `/data/country-info` | [docs](https://www.bigdatacloud.com/docs/ip-geolocation/country-info-api) |
| ipGeolocation | `getHazardReport` | `/data/hazard-report` | [docs](https://www.bigdatacloud.com/docs/ip-geolocation/hazard-report-api) |
| ipGeolocation | `get` | `/data/ip-geolocation` | [docs](https://www.bigdatacloud.com/docs/ip-geolocation/ip-address-geolocation-api) |
| ipGeolocation | `getFull` | `/data/ip-geolocation-full` | [docs](https://www.bigdatacloud.com/docs/ip-geolocation/ip-address-geolocation-with-confidence-area-and-hazard-report-api) |
| ipGeolocation | `getWithConfidenceArea` | `/data/ip-geolocation-with-confidence` | [docs](https://www.bigdatacloud.com/docs/ip-geolocation/ip-address-geolocation-with-confidence-area-api) |
| ipGeolocation | `getNetworkByIp` | `/data/network-by-ip` | [docs](https://www.bigdatacloud.com/docs/ip-geolocation/network-by-ip-address-api) |
| ipGeolocation | `getTimezoneByIp` | `/data/timezone-by-ip` | [docs](https://www.bigdatacloud.com/docs/ip-geolocation/timezone-by-ip-address-api) |
| ipGeolocation | `getTimezoneByIanaId` | `/data/timezone-info` | [docs](https://www.bigdatacloud.com/docs/ip-geolocation/timezone-info-api) |
| ipGeolocation | `parseUserAgent` | `/data/user-agent-info` | [docs](https://www.bigdatacloud.com/docs/ip-geolocation/user-agent-parser-api) |
| ipGeolocation | `getUserRisk` | `/data/user-risk` | [docs](https://www.bigdatacloud.com/docs/ip-geolocation/user-risk-api) |
| networkEngineering | `getAsnInfoFull` | `/data/asn-info-full` | [docs](https://www.bigdatacloud.com/docs/network-engineering/asn-info-extended-api) |
| networkEngineering | `getReceivingFrom` | `/data/asn-info-receiving-from` | [docs](https://www.bigdatacloud.com/docs/network-engineering/asn-info-receiving-from) |
| networkEngineering | `getTransitTo` | `/data/asn-info-transit-to` | [docs](https://www.bigdatacloud.com/docs/network-engineering/asn-info-transit-to) |
| networkEngineering | `getAsnRankList` | `/data/asn-rank-list` | [docs](https://www.bigdatacloud.com/docs/network-engineering/asn-rank-list) |
| networkEngineering | `getBgpPrefixes` | `/data/prefixes-list` | [docs](https://www.bigdatacloud.com/docs/network-engineering/bgp-active-prefixes-api) |
| networkEngineering | `getAddressSpaceStatsIpv4` | `/data/address-space-stats-ipv4` | [docs](https://www.bigdatacloud.com/docs/network-engineering/ipv4-address-space-monitoring-api) |
| networkEngineering | `getNetworksByCidr` | `/data/network-by-cidr` | [docs](https://www.bigdatacloud.com/docs/network-engineering/networks-by-cidr-api) |
| networkEngineering | `getTorExitNodes` | `/data/tor-exit-nodes-list` | [docs](https://www.bigdatacloud.com/docs/network-engineering/tor-exit-nodes-geolocated-api) |
| verification | `verifyEmail` | `/data/email-verify` | [docs](https://www.bigdatacloud.com/docs/phone-email-verification/email-verify-api) |
| verification | `validatePhone` | `/data/phone-number-validate` | [docs](https://www.bigdatacloud.com/docs/phone-email-verification/phone-number-validation-api) |
| verification | `validatePhoneByIp` | `/data/phone-number-validate-by-ip` | [docs](https://www.bigdatacloud.com/docs/phone-email-verification/phone-number-validation-by-ip-address-api) |
| reverseGeocoding | `reverseGeocode` | `/data/reverse-geocode` | [docs](https://www.bigdatacloud.com/docs/reverse-geocoding/reverse-geocode-to-city-api) |
| reverseGeocoding | `reverseGeocodeWithTimezone` | `/data/reverse-geocode-with-timezone` | [docs](https://www.bigdatacloud.com/docs/reverse-geocoding/reverse-geocode-with-timezone) |
| reverseGeocoding | `getTimezoneByLocation` | `/data/timezone-by-location` | [docs](https://www.bigdatacloud.com/docs/reverse-geocoding/timezone-by-location-api) |

Each synchronous method has a `CompletableFuture` twin with an `Async` suffix, for example `getAsync` and `getHazardReportAsync`.

## Common recipes

Confidence areas can contain more than one polygon. Split the flat list before you draw it:

```java
import com.bigdatacloud.ConfidenceAreaHelper;
import com.bigdatacloud.Examples;
var geo = client.ipGeolocation().getWithConfidenceArea(Examples.IP, "en");
var polygons = ConfidenceAreaHelper.splitIntoPolygons(geo.confidenceArea);
```

Page through a list. Omit `batchSize` and `offset` to take the server default, or set them (maximum 1000 for this list, 50 for ASN peer lists):

```java
import com.bigdatacloud.Examples;
var page = client.networkEngineering().getAsnRankList(10, 0, "rank", "asc", "en");
System.out.println(page.total + " ASNs, first row " + page.asns.get(0).asn);
```

Hazard report. Flags are nullable; a missing flag is null, not false. `isAnycast` is included.

```java
import com.bigdatacloud.Examples;
var hazard = client.ipGeolocation().getHazardReport(Examples.IP);
System.out.println(hazard.isKnownAsTorServer + " " + hazard.isAnycast);
```

Phone examples use the ACMA fictional mobile `+61491570006` with country code `au` (`Examples.PHONE`, `Examples.COUNTRY_CODE`). Reverse geocoding uses Adelaide coordinates (`Examples.LATITUDE`, `Examples.LONGITUDE`):

```java
import com.bigdatacloud.Examples;
var place = client.reverseGeocoding().reverseGeocode(Examples.LATITUDE, Examples.LONGITUDE, "en");
System.out.println(place.city + ", " + place.countryName);
```

## Errors

Failures throw `BigDataCloudException`. `getKind()` is stable.

| Kind | When |
|---|---|
| Configuration | Missing API key, or a value rejected before the request (empty required text, latitude or longitude out of range, `batchSize` above its maximum) |
| InvalidKey | HTTP 403 whose description, after lower-casing, collapsing whitespace and dropping a trailing full stop, is exactly "access denied or your quota limit has been exceeded" |
| QuotaExceeded | HTTP 403 whose description contains both "monthly" and "reached" |
| AccessDenied | Any other HTTP 403. The word "quota" on its own is not enough |
| NotFound | HTTP 404 |
| InvalidRequest | Any other HTTP 4xx, including 400, 401, 405, 408 and 429. The API does not send HTTP 401 |
| Server | Any HTTP 5xx after retries, an unexpected redirect (HTTP 3xx, message "unexpected redirect", not retried), HTTP 204, or a 2xx body that is empty, null or not JSON |
| Network | Connection failure, timeout (including a body that arrives too slowly) or an interrupted call |

A 403 is `InvalidKey` only when that normalised description equals "access denied or your quota limit has been exceeded". A 403 whose description contains both "monthly" and "reached" (the monthly cap: "the maximum allowed amount of monthly api requests has been reached") is `QuotaExceeded`. Any other 403, including "Your API key does not have access to this package", is `AccessDenied`.

```java
try {
    var geo = client.ipGeolocation().get();
} catch (BigDataCloudException error) {
    System.out.println(error.getKind() + " " + error.getStatusCode() + " " + error.getApiDescription());
}
```

Only idempotent GETs are retried, and only on network errors, timeouts and any HTTP 5xx, with exponential back-off and jitter. `maxRetries` is the number of extra attempts (default 2, so three SDK attempts in total). HTTP 429 and every other 4xx are not retried. An HTTP 3xx response is a Server error and is not retried. The JDK HTTP client also retries a dropped connection once, and this library does not change that JVM behaviour. With the default of 2 extra SDK attempts, a connection dropped at the start or after the request was written is counted 6 times on the wire. A header timeout or an HTTP 5xx response uses only the SDK attempt count, which is 3 by default.

## Raw and extra fields

Known fields are nullable members. Anything else on that object is kept, and the top-level response also exposes the full parsed JSON. Nothing is dropped because a field is new.

```java
import tools.jackson.databind.JsonNode;
JsonNode raw = geo.getRaw();
JsonNode extra = geo.extra("someNewField");
JsonNode nested = geo.country.extra("someNewField");
```

## Versioning and changelog

The version in `pom.xml` is the only copy. The User-Agent string reads it at build time. Releases follow semantic versioning. See [CHANGELOG.md](CHANGELOG.md).

## Support and licence

Questions: [support@bigdatacloud.com](mailto:support@bigdatacloud.com).

Documentation: [bigdatacloud.com/docs](https://www.bigdatacloud.com/docs).

[MIT licence](LICENSE).

## Contributing

```bash
mvn -B verify
python3 scripts/sdk_coverage_check.py --manifest endpoints.json --src src --docs README.md --docs samples --docs src/test --docs CHANGELOG.md
```

Release dry run (does not upload). It needs a local GnuPG key. Pass the passphrase in `MAVEN_GPG_PASSPHRASE`. Use a throwaway key, not a production signing key:

```bash
MAVEN_GPG_PASSPHRASE="$GPG_PASSPHRASE" mvn -P release -DskipTests verify
```

Publishing to Maven Central is a separate, manual step. The `release` workflow runs only on a `v*` tag and only after the GitHub `release` environment is approved. `autoPublish` is false, so a validated deployment still waits for Publish in the Central Portal.
