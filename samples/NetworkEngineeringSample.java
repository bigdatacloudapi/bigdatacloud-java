import com.bigdatacloud.BigDataCloudClient;
import com.bigdatacloud.models.*;

public class NetworkEngineeringSample {
    public static void main(String[] args) {
        BigDataCloudClient client = BigDataCloudClient.fromEnvironment();

        // 1. ASN Info Full
        System.out.println("=== ASN Info Extended (AS13335) ===");
        AsnInfoFullResponse asn = client.networkEngineering().getAsnInfoFull("AS13335", "en");
        System.out.println("ASN:              " + asn.asn);
        System.out.println("Organisation:     " + asn.organisation);
        System.out.println("Total Receiving:  " + asn.totalReceivingFrom);
        System.out.println("Total Transit To: " + asn.totalTransitTo);
        System.out.printf("IPv4 Addresses:   %,d%n", asn.totalIpv4Addresses);
        System.out.println("Rank:             " + asn.rankText);
        System.out.println("Upstream providers (top 3):");
        asn.receivingFrom.stream().limit(3).forEach(p ->
            System.out.println("  " + p.asn + " — " + p.organisation + " (" + p.registeredCountry + ")"));

        // 2. Receiving From
        System.out.println("\n=== ASN Receiving From (page 1) ===");
        AsnInfoFullResponse rf = client.networkEngineering().getReceivingFrom("AS13335", 5, 0, "en");
        System.out.println("Total: " + rf.totalReceivingFrom);
        rf.receivingFrom.forEach(p -> System.out.println("  " + p.asn + " — " + p.organisation));

        // 3. Transit To
        System.out.println("\n=== ASN Transit To (page 1) ===");
        AsnInfoFullResponse tt = client.networkEngineering().getTransitTo("AS13335", 5, 0, "en");
        System.out.println("Total: " + tt.totalTransitTo);
        tt.transitTo.forEach(p -> System.out.println("  " + p.asn + " — " + p.organisation));

        // 4. BGP Prefixes
        System.out.println("\n=== BGP Prefixes (AS13335, first 5) ===");
        PrefixesListResponse prefixes = client.networkEngineering().getBgpPrefixes("AS13335", true, 5, 0);
        System.out.println("Total: " + prefixes.total);
        prefixes.prefixes.forEach(p ->
            System.out.println("  " + p.bgpPrefix + "  " + p.bgpPrefixNetworkAddress + " — " + p.bgpPrefixLastAddress));

        // 5. Networks by CIDR
        System.out.println("\n=== Networks by CIDR ===");
        NetworkByCidrResponse net = client.networkEngineering().getNetworksByCidr("1.1.1.0/24", "en");
        System.out.println("CIDR:         " + net.cidr);
        System.out.println("Parent:       " + net.parent);
        if (net.network != null) {
            System.out.println("Organisation: " + net.network.organisation);
            System.out.println("Registry:     " + net.network.registry);
            System.out.println("Country:      " + net.network.registeredCountryName);
        }

        // 6. ASN Rank List
        System.out.println("\n=== Top 5 ASNs by IPv4 Space ===");
        AsnRankListResponse ranks = client.networkEngineering().getAsnRankList(5, 0);
        System.out.printf("Total ASNs: %,d%n", ranks.total);
        ranks.asns.forEach(a ->
            System.out.printf("  #%d %s — %s (%s) — %,d IPs%n",
                a.rank, a.asn, a.organisation, a.registeredCountry, a.totalIpv4Addresses));

        // 7. Tor Exit Nodes
        System.out.println("\n=== Tor Exit Nodes (first 5) ===");
        TorExitNodesResponse tor = client.networkEngineering().getTorExitNodes(5, 0);
        System.out.println("Total active nodes: " + tor.total);
        tor.nodes.forEach(n ->
            System.out.println("  " + n.ip + " — " + n.countryName + " (" + n.countryCode + ")"));
    }
}
