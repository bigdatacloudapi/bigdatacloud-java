import com.bigdatacloud.BigDataCloudClient;
import com.bigdatacloud.Examples;

/** Calls every network engineering endpoint. Requires BIGDATACLOUD_API_KEY. */
public class NetworkEngineeringSample {
    public static void main(String[] args) {
        BigDataCloudClient client = BigDataCloudClient.fromEnvironment();

        var asn = client.networkEngineering().getAsnInfoFull(Examples.ASN, "en", 10);
        System.out.println("ASN full: " + asn.asn + " " + asn.organisation);
        System.out.println("Receiving: " + asn.totalReceivingFrom + ", transit: " + asn.totalTransitTo);

        var upstream = client.networkEngineering().getReceivingFrom(Examples.ASN, 10, 0, "en");
        System.out.println("Upstream page: " + upstream.receivingFrom.size());

        var downstream = client.networkEngineering().getTransitTo(Examples.ASN, 10, 0, "en");
        System.out.println("Downstream page: " + downstream.transitTo.size());

        var ranks = client.networkEngineering().getAsnRankList(10, 0, "rank", "asc", "en");
        System.out.println("Rank list total: " + ranks.total);

        var prefixes =
                client.networkEngineering()
                        .getBgpPrefixes(Examples.ASN, true, 10, 0, "bgpPrefix", "asc", false, "en");
        System.out.println("Prefixes total: " + prefixes.total);

        var space = client.networkEngineering().getAddressSpaceStatsIpv4();
        System.out.println("IPv4 announced: " + space.totalAnnounced + " of " + space.totalAddresses);

        var networks = client.networkEngineering().getNetworksByCidr(Examples.CIDR, 1, "en", 20, 0);
        System.out.println("CIDR: " + networks.cidr + ", parent: " + networks.parent);

        var exits = client.networkEngineering().getTorExitNodes(10, 0, "ip", "asc", "en");
        System.out.println("Tor exits total: " + exits.total);
    }
}
