package com.bigdatacloud.api;

import com.bigdatacloud.HttpClient;
import com.bigdatacloud.models.AddressSpaceStatsResponse;
import com.bigdatacloud.models.AsnInfoFullResponse;
import com.bigdatacloud.models.AsnRankListResponse;
import com.bigdatacloud.models.NetworkByCidrResponse;
import com.bigdatacloud.models.PrefixesListResponse;
import com.bigdatacloud.models.TorExitNodesResponse;
import java.util.concurrent.CompletableFuture;

/**
 * Network engineering package. Eight endpoints. Optional parameters are omitted unless you set
 * them. {@code getReceivingFrom} and {@code getTransitTo} always send {@code batchSize} and {@code
 * offset}; the no-argument forms default those to 10 and 0.
 */
public class NetworkEngineeringApi {
    private final HttpClient http;

    public NetworkEngineeringApi(HttpClient http) {
        this.http = http;
    }

    public AsnInfoFullResponse getAsnInfoFull(String asn) {
        return getAsnInfoFull(asn, null, null);
    }

    public AsnInfoFullResponse getAsnInfoFull(String asn, String localityLanguage) {
        return getAsnInfoFull(asn, localityLanguage, null);
    }

    public AsnInfoFullResponse getAsnInfoFull(String asn, String localityLanguage, Integer peersCap) {
        return HttpClient.join(getAsnInfoFullAsync(asn, localityLanguage, peersCap));
    }

    public CompletableFuture<AsnInfoFullResponse> getAsnInfoFullAsync(
            String asn, String localityLanguage, Integer peersCap) {
        Checks.requireText(asn, "asn");
        Checks.max("peersCap", peersCap, 50);
        return http.getAsync(
                "/data/asn-info-full",
                Checks.query("asn", asn, "localityLanguage", localityLanguage, "peersCap", peersCap),
                AsnInfoFullResponse.class);
    }

    /** Upstream providers, default page size 10 starting at offset 0. */
    public AsnInfoFullResponse getReceivingFrom(String asn) {
        return getReceivingFrom(asn, 10, 0, null);
    }

    public AsnInfoFullResponse getReceivingFrom(String asn, int batchSize, int offset) {
        return getReceivingFrom(asn, batchSize, offset, null);
    }

    public AsnInfoFullResponse getReceivingFrom(
            String asn, int batchSize, int offset, String localityLanguage) {
        return HttpClient.join(getReceivingFromAsync(asn, batchSize, offset, localityLanguage));
    }

    public CompletableFuture<AsnInfoFullResponse> getReceivingFromAsync(
            String asn, int batchSize, int offset, String localityLanguage) {
        Checks.requireText(asn, "asn");
        Checks.max("batchSize", batchSize, 50);
        return http.getAsync(
                "/data/asn-info-receiving-from",
                Checks.query(
                        "asn",
                        asn,
                        "batchSize",
                        batchSize,
                        "offset",
                        offset,
                        "localityLanguage",
                        localityLanguage),
                AsnInfoFullResponse.class);
    }

    /** Downstream peers, default page size 10 starting at offset 0. */
    public AsnInfoFullResponse getTransitTo(String asn) {
        return getTransitTo(asn, 10, 0, null);
    }

    public AsnInfoFullResponse getTransitTo(String asn, int batchSize, int offset) {
        return getTransitTo(asn, batchSize, offset, null);
    }

    public AsnInfoFullResponse getTransitTo(String asn, int batchSize, int offset, String localityLanguage) {
        return HttpClient.join(getTransitToAsync(asn, batchSize, offset, localityLanguage));
    }

    public CompletableFuture<AsnInfoFullResponse> getTransitToAsync(
            String asn, int batchSize, int offset, String localityLanguage) {
        Checks.requireText(asn, "asn");
        Checks.max("batchSize", batchSize, 50);
        return http.getAsync(
                "/data/asn-info-transit-to",
                Checks.query(
                        "asn",
                        asn,
                        "batchSize",
                        batchSize,
                        "offset",
                        offset,
                        "localityLanguage",
                        localityLanguage),
                AsnInfoFullResponse.class);
    }

    public AsnRankListResponse getAsnRankList() {
        return getAsnRankList(null, null, null, null, null);
    }

    public AsnRankListResponse getAsnRankList(int batchSize, int offset) {
        return getAsnRankList(batchSize, offset, null, null, null);
    }

    public AsnRankListResponse getAsnRankList(
            Integer batchSize, Integer offset, String sort, String order, String localityLanguage) {
        return HttpClient.join(getAsnRankListAsync(batchSize, offset, sort, order, localityLanguage));
    }

    public CompletableFuture<AsnRankListResponse> getAsnRankListAsync(
            Integer batchSize, Integer offset, String sort, String order, String localityLanguage) {
        Checks.max("batchSize", batchSize, 1000);
        return http.getAsync(
                "/data/asn-rank-list",
                Checks.query(
                        "batchSize",
                        batchSize,
                        "offset",
                        offset,
                        "sort",
                        sort,
                        "order",
                        order,
                        "localityLanguage",
                        localityLanguage),
                AsnRankListResponse.class);
    }

    public PrefixesListResponse getBgpPrefixes(String asn, boolean ipv4, int batchSize, int offset) {
        return getBgpPrefixes(asn, ipv4, batchSize, offset, null, null, null, null);
    }

    public PrefixesListResponse getBgpPrefixes(
            String asn,
            Boolean isv4,
            Integer batchSize,
            Integer offset,
            String sort,
            String order,
            Boolean bogonsOnly,
            String localityLanguage) {
        return HttpClient.join(
                getBgpPrefixesAsync(
                        asn, isv4, batchSize, offset, sort, order, bogonsOnly, localityLanguage));
    }

    public CompletableFuture<PrefixesListResponse> getBgpPrefixesAsync(
            String asn,
            Boolean isv4,
            Integer batchSize,
            Integer offset,
            String sort,
            String order,
            Boolean bogonsOnly,
            String localityLanguage) {
        Checks.max("batchSize", batchSize, 1000);
        return http.getAsync(
                "/data/prefixes-list",
                Checks.query(
                        "bogonsOnly",
                        bogonsOnly,
                        "batchSize",
                        batchSize,
                        "offset",
                        offset,
                        "sort",
                        sort,
                        "order",
                        order,
                        "asn",
                        asn,
                        "localityLanguage",
                        localityLanguage,
                        "isv4",
                        isv4),
                PrefixesListResponse.class);
    }

    public AddressSpaceStatsResponse getAddressSpaceStatsIpv4() {
        return HttpClient.join(getAddressSpaceStatsIpv4Async());
    }

    public CompletableFuture<AddressSpaceStatsResponse> getAddressSpaceStatsIpv4Async() {
        return http.getAsync("/data/address-space-stats-ipv4", Checks.query(), AddressSpaceStatsResponse.class);
    }

    public NetworkByCidrResponse getNetworksByCidr(String cidr) {
        return getNetworksByCidr(cidr, null, null, null, null);
    }

    public NetworkByCidrResponse getNetworksByCidr(String cidr, String localityLanguage) {
        return getNetworksByCidr(cidr, null, localityLanguage, null, null);
    }

    public NetworkByCidrResponse getNetworksByCidr(
            String cidr,
            Integer depthLimit,
            String localityLanguage,
            Integer subnetsBatchSize,
            Integer subnetsOffset) {
        return HttpClient.join(
                getNetworksByCidrAsync(cidr, depthLimit, localityLanguage, subnetsBatchSize, subnetsOffset));
    }

    public CompletableFuture<NetworkByCidrResponse> getNetworksByCidrAsync(
            String cidr,
            Integer depthLimit,
            String localityLanguage,
            Integer subnetsBatchSize,
            Integer subnetsOffset) {
        Checks.requireText(cidr, "cidr");
        Checks.max("subnetsBatchSize", subnetsBatchSize, 20);
        return http.getAsync(
                "/data/network-by-cidr",
                Checks.query(
                        "cidr",
                        cidr,
                        "depthLimit",
                        depthLimit,
                        "localityLanguage",
                        localityLanguage,
                        "subnetsBatchSize",
                        subnetsBatchSize,
                        "subnetsOffset",
                        subnetsOffset),
                NetworkByCidrResponse.class);
    }

    public TorExitNodesResponse getTorExitNodes() {
        return getTorExitNodes(null, null, null, null, null);
    }

    public TorExitNodesResponse getTorExitNodes(int batchSize, int offset) {
        return getTorExitNodes(batchSize, offset, null, null, null);
    }

    public TorExitNodesResponse getTorExitNodes(
            Integer batchSize, Integer offset, String sort, String order, String localityLanguage) {
        return HttpClient.join(getTorExitNodesAsync(batchSize, offset, sort, order, localityLanguage));
    }

    public CompletableFuture<TorExitNodesResponse> getTorExitNodesAsync(
            Integer batchSize, Integer offset, String sort, String order, String localityLanguage) {
        Checks.max("batchSize", batchSize, 1000);
        return http.getAsync(
                "/data/tor-exit-nodes-list",
                Checks.query(
                        "batchSize",
                        batchSize,
                        "offset",
                        offset,
                        "sort",
                        sort,
                        "order",
                        order,
                        "localityLanguage",
                        localityLanguage),
                TorExitNodesResponse.class);
    }
}
