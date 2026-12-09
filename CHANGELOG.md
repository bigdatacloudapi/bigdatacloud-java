# Changelog

All notable changes to the BigDataCloud Java SDK are documented here.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project follows [Semantic Versioning](https://semver.org/).

## [2.0.0] - 2026-12-09

First release. Released on 2026-12-09 and published to Maven Central as `com.bigdatacloud:bigdatacloud:2.0.0`.

### Added

- `getAddressSpaceStatsIpv4` for IPv4 address-space monitoring.
- Optional parameters that the public API accepts and this SDK previously dropped, including `utcReference`, `peersCap`, `sort`, `order`, `bogonsOnly`, `depthLimit`, `subnetsBatchSize` and `subnetsOffset`.
- Nullable models for every documented response field, including nested objects.
- `getRaw()` and `extra(name)` so a field the SDK does not model yet is still readable, including on nested objects.
- Typed errors with a stable `kind`: Configuration, InvalidKey, QuotaExceeded, AccessDenied, NotFound, InvalidRequest, Server and Network.
- Retries with jitter for network errors, timeouts and any HTTP 5xx. `maxRetries` defaults to 2, so three SDK attempts in total. HTTP 429 and other 4xx responses are not retried.
- `ClientOptions` for base URL, timeout and a caller-supplied `java.net.http.HttpClient`.
- `CompletableFuture` variants (`getAsync`, and the same suffix on the other endpoints) using `HttpClient.sendAsync`.
- Mocked tests for all 26 endpoints, plus key-gated live tests that skip when `BIGDATACLOUD_API_KEY` is unset.
- GitHub Actions CI, Dependabot, and a release workflow that signs and deploys only from the protected `release` environment.

### Changed

- The API key is sent in the `x-bdc-key` header. It is no longer placed in the query string. Redirects are not followed, so the header stays on the original host.
- `network.totalAddresses`, and `totalAnnounced`, `size` and `totalAddresses` on CIDR and address-space models, are `BigInteger`. Counts above 64 bits stay exact.
- HTTP 403 is `QuotaExceeded` only when the description contains both "monthly" and "reached". `InvalidKey` is only the generic sentence "access denied or your quota limit has been exceeded", after lower-casing, collapsing whitespace and dropping a trailing full stop. Any other 403 is `AccessDenied`. HTTP 401, and every other 4xx except 403 and 404, is `InvalidRequest`. An HTTP 3xx response is `Server` with the message "unexpected redirect" and is not retried.
- `getBgpPrefixes()` can be called with no arguments. `BgpPrefixesOptions` carries the optional filters. The earlier positional overloads are still present.
- The transport class is `BdcHttpClient`, so it does not shadow `java.net.http.HttpClient`.
- Jackson is 3.3.0 (`tools.jackson.core:jackson-databind`). Annotation types stay in `com.fasterxml.jackson.annotation`.
- `BigDataCloudClient.fromEnvironment()` reads `BIGDATACLOUD_API_KEY`. The constructor takes the key as an argument and does not read the environment variable. A missing or blank key fails before any request, with kind Configuration.
- Optional parameters are omitted unless the caller sets them. The server applies its own defaults. `getReceivingFrom` and `getTransitTo` still send `batchSize` and `offset`, defaulting to 10 and 0.
- `getCountryByIp` returns the full response (`ip`, `localityLanguageRequested`, `isReachableGlobally`, `country`, `lastUpdated`) instead of only the nested country.
- `validatePhoneByIp` accepts a null IP, which means the caller's address. Pass the end user's address when the client runs on a server.
- Boolean and numeric fields are nullable. A missing value stays null.
- Integer counts use `Long`, so address totals above 2^31-1 are not truncated. `asnNumeric` was an `int` and is now a `Long`. Address totals that can exceed 64 bits are `BigInteger`.
- The location field that the API calls `localityName` is now `localityName` (it was previously exposed as `locality`).
- User-Agent version is read from the Maven project version (`2.0.0`).
- Supported runtime is Java 17 or newer (17, 21 and 25 in CI). Java 11 no longer receives free public security updates from most distributors.
- Example calls use the shared example IP `54.91.86.70` (`Examples.IP`). Phone examples use the ACMA fictional mobile `+61491570006` with country code `au` (`Examples.PHONE`, `Examples.COUNTRY_CODE`).

### Breaking

- The minimum Java version goes from 11 to 17.
- The public class `com.bigdatacloud.HttpClient` is removed. The transport is `BdcHttpClient`, which is internal and not part of the supported API.
- The `*Api` constructors change from `(HttpClient, String)` to `(BdcHttpClient)`.
- `getCountryByIp` returns `CountryByIpResponse` instead of `CountryInfo`.
- `getAllCountries` is removed.
- Boolean fields change from `boolean` to `Boolean`, and `asnNumeric` changes from `int` to `Long`. A missing value stays null.
- `Location.locality` becomes `localityName`. `countryName`, `countryCode` and `isEuropeanUnion` are removed from `Location`.
- `getBgpPrefixes` accepts `BgpPrefixesOptions` and a no-argument call. The earlier positional overloads are still present.
- Removed `request(path, params)`. The SDK covers exactly the 26 public endpoints.
- `JsonNode` in the public API moves from `com.fasterxml.jackson.databind.JsonNode` to `tools.jackson.databind.JsonNode`. That type is returned by `getRaw()` and `extra(name)`, accepted by `putAdditionalProperty`, exposed by `getAdditionalProperties()`, and used for `CidrNetwork.subnets`.

### Deprecated

- No public method was given a deprecated alias. Method names that already matched the canonical names are unchanged. Renames above are breaking changes, not aliases.

### Removed

- `getAllCountries`. That call is not part of the public API.
- `request(path, params)`. The SDK covers exactly the 26 public endpoints.
- Undocumented hazard members `isKnownAsDatacenter`, `isKnownAsBot` and `isBlacklistedAaTools`. If a response ever includes them, they remain available through `extra(name)` and `getRaw()`.
- Undocumented members that this SDK used to invent, including `HazardReport.userRisk`, `HazardReport.securityThreat` (security threat is a field of the full geolocation response), `Location.isEuropeanUnion` and `Currency.isoName`.

### Security

- The API key is no longer written into request URLs. Error messages, stored error bodies and causes replace the key with `[redacted]`. A key is trimmed and rejected when it contains a character outside visible ASCII.

## [1.0.1] - 2026-04-11

### Changed

- User-Agent identifies official SDK traffic.
- API error responses surface the `description` field.

## [1.0.0] - 2026-04-11

### Added

- Typed client with four groups: IP geolocation, reverse geocoding, verification and network engineering.
- `ConfidenceAreaHelper.splitIntoPolygons`.
- `BigDataCloudClient.fromEnvironment()`.
- `asnNumeric` stored as a 64-bit value.
