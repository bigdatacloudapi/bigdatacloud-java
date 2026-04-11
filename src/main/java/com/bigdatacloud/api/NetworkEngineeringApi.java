package com.bigdatacloud.api;

import com.bigdatacloud.HttpClient;
import com.bigdatacloud.models.*;

import java.util.HashMap;
import java.util.Map;

/** Network Engineering package — 7 endpoints. */
public class NetworkEngineeringApi {
    private final HttpClient http;
    private final String apiKey;

    public NetworkEngineeringApi(HttpClient http, String apiKey) {
        this.http = http;
        this.apiKey = apiKey;
    }

    /** Returns extended ASN info including peers, transit, prefix counts, and service area. */
    public AsnInfoFullResponse getAsnInfoFull(String asn, String localityLanguage) {
        return http.get("asn-info-full", asnParams(asn, localityLanguage), AsnInfoFullResponse.class);
    }

    /** Returns paginated upstream providers (ASNs this ASN receives traffic from). */
    public AsnInfoFullResponse getReceivingFrom(String asn, int batchSize, int offset, String localityLanguage) {
        Map<String, String> p = asnParams(asn, localityLanguage);
        p.put("batchSize", String.valueOf(batchSize));
        p.put("offset", String.valueOf(offset));
        return http.get("asn-info-receiving-from", p, AsnInfoFullResponse.class);
    }

    /** Returns paginated downstream peers (ASNs this ASN provides transit to). */
    public AsnInfoFullResponse getTransitTo(String asn, int batchSize, int offset, String localityLanguage) {
        Map<String, String> p = asnParams(asn, localityLanguage);
        p.put("batchSize", String.valueOf(batchSize));
        p.put("offset", String.valueOf(offset));
        return http.get("asn-info-transit-to", p, AsnInfoFullResponse.class);
    }

    /** Returns paginated active BGP prefixes for an ASN. Set ipv4=false for IPv6. */
    public PrefixesListResponse getBgpPrefixes(String asn, boolean ipv4, int batchSize, int offset) {
        Map<String, String> p = new HashMap<>();
        p.put("key", apiKey);
        p.put("asn", asn);
        p.put("isv4", ipv4 ? "true" : "false");
        p.put("batchSize", String.valueOf(batchSize));
        p.put("offset", String.valueOf(offset));
        return http.get("prefixes-list", p, PrefixesListResponse.class);
    }

    /** Returns all networks announced on BGP within a CIDR range. */
    public NetworkByCidrResponse getNetworksByCidr(String cidr, String localityLanguage) {
        Map<String, String> p = new HashMap<>();
        p.put("key", apiKey);
        p.put("cidr", cidr);
        p.put("localityLanguage", lang(localityLanguage));
        return http.get("network-by-cidr", p, NetworkByCidrResponse.class);
    }

    /** Returns a paginated ranked list of all ASNs by IPv4 address space. */
    public AsnRankListResponse getAsnRankList(int batchSize, int offset) {
        Map<String, String> p = new HashMap<>();
        p.put("key", apiKey);
        p.put("batchSize", String.valueOf(batchSize));
        p.put("offset", String.valueOf(offset));
        return http.get("asn-rank-list", p, AsnRankListResponse.class);
    }

    /** Returns a paginated list of active Tor exit nodes. */
    public TorExitNodesResponse getTorExitNodes(int batchSize, int offset) {
        Map<String, String> p = new HashMap<>();
        p.put("key", apiKey);
        p.put("batchSize", String.valueOf(batchSize));
        p.put("offset", String.valueOf(offset));
        return http.get("tor-exit-nodes-list", p, TorExitNodesResponse.class);
    }

    private Map<String, String> asnParams(String asn, String localityLanguage) {
        Map<String, String> p = new HashMap<>();
        p.put("key", apiKey);
        p.put("asn", asn);
        p.put("localityLanguage", lang(localityLanguage));
        return p;
    }

    private String lang(String l) { return (l == null || l.isBlank()) ? "en" : l; }
}
