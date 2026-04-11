import com.bigdatacloud.BigDataCloudClient;
import com.bigdatacloud.models.*;

public class ReverseGeocodingSample {
    public static void main(String[] args) {
        BigDataCloudClient client = BigDataCloudClient.fromEnvironment();

        // 1. Reverse Geocode
        System.out.println("=== Reverse Geocode ===");
        ReverseGeocodeResponse r = client.reverseGeocoding().reverseGeocode(-33.8688, 151.2093, "en");
        System.out.println("City:        " + r.city);
        System.out.println("Locality:    " + r.locality);
        System.out.println("Subdivision: " + r.principalSubdivision + " (" + r.principalSubdivisionCode + ")");
        System.out.println("Country:     " + r.countryName + " (" + r.countryCode + ")");
        System.out.println("Postcode:    " + r.postcode);
        System.out.println("Plus Code:   " + r.plusCode);
        System.out.println("Administrative hierarchy:");
        r.localityInfo.administrative.forEach(a ->
            System.out.println("  Level " + a.adminLevel + ": " + a.name + " (" + a.isoCode + ")"));

        // 2. With Timezone
        System.out.println("\n=== Reverse Geocode with Timezone ===");
        ReverseGeocodeWithTimezoneResponse rt = client.reverseGeocoding().reverseGeocodeWithTimezone(35.6762, 139.6503, "en");
        System.out.println("City:       " + rt.city);
        System.out.println("Country:    " + rt.countryName);
        System.out.println("Timezone:   " + rt.timeZone.ianaTimeId);
        System.out.println("UTC Offset: " + rt.timeZone.utcOffset);
        System.out.println("DST:        " + rt.timeZone.isDaylightSavingTime);
        System.out.println("Local Time: " + rt.timeZone.localTime);

        // 3. In Japanese
        System.out.println("\n=== Reverse Geocode in Japanese ===");
        ReverseGeocodeResponse ja = client.reverseGeocoding().reverseGeocode(35.6762, 139.6503, "ja");
        System.out.println("City:        " + ja.city);
        System.out.println("Subdivision: " + ja.principalSubdivision);
        System.out.println("Country:     " + ja.countryName);

        // 4. Timezone by Location
        System.out.println("\n=== Timezone by Location ===");
        TimezoneResponse tz = client.reverseGeocoding().getTimezoneByLocation(-33.8688, 151.2093);
        System.out.println("IANA ID:    " + tz.ianaTimeId);
        System.out.println("Display:    " + tz.displayName);
        System.out.println("UTC Offset: " + tz.utcOffset);
        System.out.println("Local Time: " + tz.localTime);
    }
}
