import com.bigdatacloud.BigDataCloudClient;
import com.bigdatacloud.ConfidenceAreaHelper;
import com.bigdatacloud.Examples;
import com.bigdatacloud.models.GeoPoint;
import java.util.List;

/** Calls every IP geolocation endpoint. Requires BIGDATACLOUD_API_KEY. */
public class IpGeolocationSample {
    public static void main(String[] args) {
        BigDataCloudClient client = BigDataCloudClient.fromEnvironment();

        var geo = client.ipGeolocation().get(Examples.IP, "en");
        System.out.println("Geolocation: " + geo.location.city + ", " + geo.country.name);
        System.out.println("Organisation: " + geo.network.organisation);

        var area = client.ipGeolocation().getWithConfidenceArea(Examples.IP, "en");
        List<List<GeoPoint>> polygons = ConfidenceAreaHelper.splitIntoPolygons(area.confidenceArea);
        System.out.println("Confidence: " + area.confidence + ", polygons: " + polygons.size());

        var full = client.ipGeolocation().getFull(Examples.IP, "en");
        System.out.println("Threat: " + full.securityThreat);
        System.out.println("Anycast: " + full.hazardReport.isAnycast);
        System.out.println("Tor: " + full.hazardReport.isKnownAsTorServer);

        var countryByIp = client.ipGeolocation().getCountryByIp(Examples.IP, "en");
        System.out.println("Country by IP: " + countryByIp.country.name + " " + countryByIp.country.isoAlpha2);

        var info = client.ipGeolocation().getCountryInfo("AU", "en");
        System.out.println("Country info: " + info.isoNameFull + " " + info.countryFlagEmoji);

        var hazard = client.ipGeolocation().getHazardReport(Examples.IP);
        System.out.println("Hosting likelihood: " + hazard.hostingLikelihood);
        System.out.println("Anycast: " + hazard.isAnycast);

        var risk = client.ipGeolocation().getUserRisk(Examples.IP);
        System.out.println("Risk: " + risk.risk + " — " + risk.description);

        var asn = client.ipGeolocation().getAsnInfo(Examples.ASN, "en");
        System.out.println("ASN: " + asn.asn + " " + asn.organisation + " rank " + asn.rankText);

        var network = client.ipGeolocation().getNetworkByIp(Examples.IP, "en");
        System.out.println("Prefix: " + network.bgpPrefix + " " + network.registeredCountryName);

        var byId = client.ipGeolocation().getTimezoneByIanaId(Examples.TIME_ZONE, null);
        System.out.println("Zone: " + byId.ianaTimeId + " " + byId.utcOffset + " " + byId.localTime);

        var byIp = client.ipGeolocation().getTimezoneByIp(Examples.IP, null);
        System.out.println("Zone by IP: " + byIp.ianaTimeId + " " + byIp.effectiveTimeZoneShort);

        var agent =
                client.ipGeolocation()
                        .parseUserAgent(
                                "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15");
        System.out.println("Agent: " + agent.device + " " + agent.os + " " + agent.family);
    }
}
