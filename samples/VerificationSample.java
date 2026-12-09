import com.bigdatacloud.BigDataCloudClient;
import com.bigdatacloud.Examples;

/** Calls every verification endpoint. Requires BIGDATACLOUD_API_KEY. */
public class VerificationSample {
    public static void main(String[] args) {
        BigDataCloudClient client = BigDataCloudClient.fromEnvironment();

        var phone = client.verification().validatePhone(Examples.PHONE, Examples.COUNTRY_CODE, "en");
        System.out.println("Phone valid: " + phone.isValid + " " + phone.e164Format + " " + phone.lineType);

        var byIp = client.verification().validatePhoneByIp(Examples.PHONE, Examples.IP, "en");
        System.out.println("Phone by IP valid: " + byIp.isValid + " " + byIp.location);

        var email = client.verification().verifyEmail(Examples.EMAIL);
        System.out.println(
                "Email valid: " + email.isValid + ", disposable: " + email.isDisposable);
    }
}
