import com.bigdatacloud.BigDataCloudClient;
import com.bigdatacloud.Examples;

/** Calls every reverse geocoding endpoint. Requires BIGDATACLOUD_API_KEY. */
public class ReverseGeocodingSample {
    public static void main(String[] args) {
        BigDataCloudClient client = BigDataCloudClient.fromEnvironment();

        var place = client.reverseGeocoding().reverseGeocode(Examples.LATITUDE, Examples.LONGITUDE, "en");
        System.out.println(place.city + ", " + place.principalSubdivision + ", " + place.countryName);
        System.out.println("Postcode: " + place.postcode + " plus code: " + place.plusCode);

        var withZone =
                client.reverseGeocoding()
                        .reverseGeocodeWithTimezone(Examples.LATITUDE, Examples.LONGITUDE, "en");
        System.out.println("Zone: " + withZone.timeZone.ianaTimeId + " " + withZone.timeZone.utcOffset);

        var zone =
                client.reverseGeocoding()
                        .getTimezoneByLocation(Examples.LATITUDE, Examples.LONGITUDE, 0L);
        System.out.println("Local time: " + zone.localTime + " (" + zone.effectiveTimeZoneFull + ")");
    }
}
