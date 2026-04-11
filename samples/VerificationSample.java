import com.bigdatacloud.BigDataCloudClient;
import com.bigdatacloud.models.*;

public class VerificationSample {
    public static void main(String[] args) {
        BigDataCloudClient client = BigDataCloudClient.fromEnvironment();

        // 1. Phone Validation
        System.out.println("=== Phone Validation ===");
        PhoneValidationResponse phone = client.verification().validatePhone("+61412345678", "AU");
        System.out.println("Valid:         " + phone.isValid);
        System.out.println("E.164:         " + phone.e164Format);
        System.out.println("International: " + phone.internationalFormat);
        System.out.println("National:      " + phone.nationalFormat);
        System.out.println("Line Type:     " + phone.lineType);
        System.out.println("Country:       " + phone.country.name + " (" + phone.country.isoAlpha2 + ")");

        // 2. Invalid number
        System.out.println("\n=== Phone Validation (invalid number) ===");
        PhoneValidationResponse invalid = client.verification().validatePhone("+61199999999", "AU");
        System.out.println("Valid:     " + invalid.isValid);
        System.out.println("E.164:     " + invalid.e164Format);
        System.out.println("Line Type: " + invalid.lineType);

        // 3. By IP (pass end user IP — never server IP)
        System.out.println("\n=== Phone Validation by IP ===");
        PhoneValidationResponse byIp = client.verification().validatePhoneByIp("+442012345678", "8.8.8.8");
        System.out.println("Valid:     " + byIp.isValid);
        System.out.println("E.164:     " + byIp.e164Format);
        System.out.println("Line Type: " + byIp.lineType);
        System.out.println("Country:   " + byIp.country.name);

        // 4. Email Verification
        System.out.println("\n=== Email Verification ===");
        EmailVerificationResponse email = client.verification().verifyEmail("user@bigdatacloud.com");
        System.out.println("Input:          " + email.inputData);
        System.out.println("Valid:          " + email.isValid);
        System.out.println("Syntax Valid:   " + email.isSyntaxValid);
        System.out.println("Mail Server:    " + email.isMailServerDefined);
        System.out.println("Spammer Domain: " + email.isKnownSpammerDomain);
        System.out.println("Disposable:     " + email.isDisposable);

        // 5. Disposable email
        System.out.println("\n=== Email Verification (disposable) ===");
        EmailVerificationResponse disp = client.verification().verifyEmail("test@mailinator.com");
        System.out.println("Valid:      " + disp.isValid);
        System.out.println("Disposable: " + disp.isDisposable);
    }
}
