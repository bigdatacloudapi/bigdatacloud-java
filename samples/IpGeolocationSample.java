import com.bigdatacloud.BigDataCloudClient;
import com.bigdatacloud.ConfidenceAreaHelper;
import com.bigdatacloud.models.*;
import java.util.List;

/**
 * BigDataCloud — IP Geolocation Sample
 * Run: BIGDATACLOUD_API_KEY=your-key java -cp target/bigdatacloud-1.0.0.jar:target/dependency/* samples/IpGeolocationSample.java
 */
public class IpGeolocationSample {
    public static void main(String[] args) {
        BigDataCloudClient client = BigDataCloudClient.fromEnvironment();

        // 1. IP Geolocation
        System.out.println("=== IP Geolocation ===");
        IpGeolocationResponse geo = client.ipGeolocation().get("1.1.1.1", "en");
        System.out.println("IP:           " + geo.ip);
        System.out.println("City:         " + geo.location.city);
        System.out.println("Subdivision:  " + geo.location.principalSubdivision);
        System.out.println("Country:      " + geo.country.name + " (" + geo.country.isoAlpha2 + ")");
        System.out.println("Organisation: " + geo.network.organisation);
        System.out.println("BGP Prefix:   " + geo.network.bgpPrefix);
        System.out.println("Last Updated: " + geo.lastUpdated);

        // 2. With Confidence Area
        System.out.println("\n=== IP Geolocation with Confidence Area ===");
        IpGeolocationWithConfidenceAreaResponse geoArea = client.ipGeolocation().getWithConfidenceArea("1.1.1.1", "en");
        System.out.println("City:         " + geoArea.location.city + ", " + geoArea.country.name);
        System.out.println("Confidence:   " + geoArea.confidence);
        List<List<GeoPoint>> polygons = ConfidenceAreaHelper.splitIntoPolygons(geoArea.confidenceArea);
        System.out.println("Total points: " + geoArea.confidenceArea.size());
        System.out.println("Polygons:     " + polygons.size());
        for (int i = 0; i < polygons.size(); i++) {
            System.out.println("  Ring " + (i+1) + ": " + polygons.get(i).size() + " points");
        }

        // 3. Full with Hazard Report
        System.out.println("\n=== Full Geolocation + Hazard Report ===");
        IpGeolocationFullResponse full = client.ipGeolocation().getFull("185.220.101.1", "en");
        System.out.println("IP:            " + full.ip);
        System.out.println("City:          " + full.location.city + ", " + full.country.name);
        System.out.println("Threat:        " + full.securityThreat);
        System.out.println("Is Tor:        " + full.hazardReport.isKnownAsTorServer);
        System.out.println("Hosting Score: " + full.hazardReport.hostingLikelihood + "/10");

        // 4. Country by IP
        System.out.println("\n=== Country by IP ===");
        CountryInfo country = client.ipGeolocation().getCountryByIp("8.8.8.8", "en");
        System.out.println("Country:  " + country.name + " (" + country.isoAlpha2 + ")");
        System.out.println("Currency: " + country.currency.code + " — " + country.currency.name);
        System.out.println("Calling:  +" + country.callingCode);

        // 5. Country Info
        System.out.println("\n=== Country Info (AU) ===");
        CountryInfo info = client.ipGeolocation().getCountryInfo("AU", "en");
        System.out.println("Name:      " + info.name + " (" + info.isoAlpha2 + ")");
        System.out.println("Full name: " + info.isoNameFull);
        System.out.println("Region:    " + info.unRegion);
        System.out.println("WB Income: " + info.wbIncomeLevel.value);
        System.out.println("Flag:      " + info.countryFlagEmoji);

        // 6. All Countries
        System.out.println("\n=== All Countries (first 3) ===");
        List<CountryInfo> countries = client.ipGeolocation().getAllCountries("en");
        System.out.println("Total: " + countries.size());
        countries.stream().limit(3).forEach(c ->
            System.out.println("  " + c.isoAlpha2 + " — " + c.name + " (" + c.currency.code + ")"));

        // 7. Hazard Report
        System.out.println("\n=== Hazard Report ===");
        HazardReport hazard = client.ipGeolocation().getHazardReport("185.220.101.1");
        System.out.println("Is Tor:        " + hazard.isKnownAsTorServer);
        System.out.println("Is VPN:        " + hazard.isKnownAsVpn);
        System.out.println("Hosting Score: " + hazard.hostingLikelihood + "/10");
        System.out.println("Spamhaus DROP: " + hazard.isSpamhausDrop);

        // 8. User Risk
        System.out.println("\n=== User Risk ===");
        UserRisk risk = client.ipGeolocation().getUserRisk("1.1.1.1");
        System.out.println("Risk:        " + risk.risk);
        System.out.println("Description: " + risk.description);

        // 9. ASN Info (short)
        System.out.println("\n=== ASN Info (short) ===");
        AsnInfoResponse asn = client.ipGeolocation().getAsnInfo("AS13335", "en");
        System.out.println("ASN:          " + asn.asn + " (" + asn.asnNumeric + ")");
        System.out.println("Organisation: " + asn.organisation);
        System.out.println("Registry:     " + asn.registry);
        System.out.printf("IPv4 Addrs:   %,d%n", asn.totalIpv4Addresses);
        System.out.println("Rank:         " + asn.rankText);

        // 10. Network by IP
        System.out.println("\n=== Network by IP ===");
        NetworkByIpResponse net = client.ipGeolocation().getNetworkByIp("8.8.8.8", "en");
        System.out.println("BGP Prefix:   " + net.bgpPrefix);
        System.out.println("Organisation: " + net.organisation);
        System.out.println("Registry:     " + net.registry);
        System.out.println("Country:      " + net.registeredCountryName);
        System.out.println("Carriers:     " + net.carriers.size());

        // 11. Timezone by IANA ID
        System.out.println("\n=== Timezone by IANA ID ===");
        TimezoneResponse tzId = client.ipGeolocation().getTimezoneByIanaId("Australia/Adelaide");
        System.out.println("IANA ID:    " + tzId.ianaTimeId);
        System.out.println("Display:    " + tzId.displayName);
        System.out.println("UTC Offset: " + tzId.utcOffset);
        System.out.println("Local Time: " + tzId.localTime);

        // 12. Timezone by IP
        System.out.println("\n=== Timezone by IP ===");
        TimezoneResponse tzIp = client.ipGeolocation().getTimezoneByIp("203.10.76.1");
        System.out.println("IANA ID:    " + tzIp.ianaTimeId);
        System.out.println("Offset:     " + tzIp.utcOffset);
        System.out.println("Local Time: " + tzIp.localTime);

        // 13. User Agent
        System.out.println("\n=== User Agent ===");
        UserAgentResponse ua = client.ipGeolocation().parseUserAgent(
            "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) AppleWebKit/605.1.15 Mobile/15E148 Safari/604.1");
        System.out.println("Device:  " + ua.device);
        System.out.println("OS:      " + ua.os);
        System.out.println("Browser: " + ua.userAgent);
        System.out.println("Mobile:  " + ua.isMobile);
        System.out.println("Spider:  " + ua.isSpider);
    }
}
