package com.bigdatacloud.api;

import com.bigdatacloud.BdcHttpClient;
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
    private final BdcHttpClient http;

    public NetworkEngineeringApi(BdcHttpClient http) {
        this.http = http;
    }

    public AsnInfoFullResponse getAsnInfoFull(String asn) {
        return getAsnInfoFull(asn, null, null);
    }

    public AsnInfoFullResponse getAsnInfoFull(String asn, String localityLanguage) {
        return getAsnInfoFull(asn, localityLanguage, null);
    }

    public AsnInfoFullResponse getAsnInfoFull(String asn, String localityLanguage, Integer peersCap) {
        return BdcHttpClient.join(getAsnInfoFullAsync(asn, localityLanguage, peersCap));
    }

    public CompletableFuture<AsnInfoFullResponse> getAsnInfoFullAsync(
            String asn, String localityLanguage, Integer peersCap) {
        return BdcHttpClient.guard(() -> {
        Checks.requireText(asn, "asn");
        Checks.max("peersCap", peersCap, 50);
        Checks.min("peersCap", peersCap, 0);
        return http.getAsync(
                "/data/asn-info-full",
                Checks.query("asn", asn, "localityLanguage", localityLanguage, "peersCap", peersCap),
                AsnInfoFullResponse.class);
        });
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
        return BdcHttpClient.join(getReceivingFromAsync(asn, batchSize, offset, localityLanguage));
    }

    public CompletableFuture<AsnInfoFullResponse> getReceivingFromAsync(
            String asn, int batchSize, int offset, String localityLanguage) {
        return BdcHttpClient.guard(() -> {
        Checks.requireText(asn, "asn");
        Checks.max("batchSize", batchSize, 50);
        Checks.min("batchSize", batchSize, 0);
        Checks.min("offset", offset, 0);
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
        });
    }

    /** Downstream peers, default page size 10 starting at offset 0. */
    public AsnInfoFullResponse getTransitTo(String asn) {
        return getTransitTo(asn, 10, 0, null);
    }

    public AsnInfoFullResponse getTransitTo(String asn, int batchSize, int offset) {
        return getTransitTo(asn, batchSize, offset, null);
    }

    public AsnInfoFullResponse getTransitTo(String asn, int batchSize, int offset, String localityLanguage) {
        return BdcHttpClient.join(getTransitToAsync(asn, batchSize, offset, localityLanguage));
    }

    public CompletableFuture<AsnInfoFullResponse> getTransitToAsync(
            String asn, int batchSize, int offset, String localityLanguage) {
        return BdcHttpClient.guard(() -> {
        Checks.requireText(asn, "asn");
        Checks.max("batchSize", batchSize, 50);
        Checks.min("batchSize", batchSize, 0);
        Checks.min("offset", offset, 0);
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
        });
    }

    public AsnRankListResponse getAsnRankList() {
        return getAsnRankList(null, null, null, null, null);
    }

    public AsnRankListResponse getAsnRankList(int batchSize, int offset) {
        return getAsnRankList(batchSize, offset, null, null, null);
    }

    public AsnRankListResponse getAsnRankList(
            Integer batchSize, Integer offset, String sort, String order, String localityLanguage) {
        return BdcHttpClient.join(getAsnRankListAsync(batchSize, offset, sort, order, localityLanguage));
    }

    public CompletableFuture<AsnRankListResponse> getAsnRankListAsync(
            Integer batchSize, Integer offset, String sort, String order, String localityLanguage) {
        return BdcHttpClient.guard(() -> {
        Checks.max("batchSize", batchSize, 1000);
        Checks.min("batchSize", batchSize, 0);
        Checks.min("offset", offset, 0);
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
        });
    }

    /** Every prefix, with no filters. The server applies its own defaults. */
    public PrefixesListResponse getBgpPrefixes() {
        return getBgpPrefixes(BgpPrefixesOptions.builder().build());
    }

    public PrefixesListResponse getBgpPrefixes(BgpPrefixesOptions options) {
        return BdcHttpClient.join(getBgpPrefixesAsync(options));
    }

    public PrefixesListResponse getBgpPrefixes(String asn, boolean ipv4, int batchSize, int offset) {
        return getBgpPrefixes(
                BgpPrefixesOptions.builder()
                        .asn(asn)
                        .isv4(ipv4)
                        .batchSize(batchSize)
                        .offset(offset)
                        .build());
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
        return getBgpPrefixes(
                BgpPrefixesOptions.builder()
                        .asn(asn)
                        .isv4(isv4)
                        .batchSize(batchSize)
                        .offset(offset)
                        .sort(sort)
                        .order(order)
                        .bogonsOnly(bogonsOnly)
                        .localityLanguage(localityLanguage)
                        .build());
    }

    public CompletableFuture<PrefixesListResponse> getBgpPrefixesAsync(BgpPrefixesOptions options) {
        return BdcHttpClient.guard(() -> {
        BgpPrefixesOptions request = options == null ? BgpPrefixesOptions.builder().build() : options;
        Checks.max("batchSize", request.batchSize(), 1000);
        Checks.min("batchSize", request.batchSize(), 0);
        Checks.min("offset", request.offset(), 0);
        return http.getAsync(
                "/data/prefixes-list",
                Checks.query(
                        "bogonsOnly",
                        request.bogonsOnly(),
                        "batchSize",
                        request.batchSize(),
                        "offset",
                        request.offset(),
                        "sort",
                        request.sort(),
                        "order",
                        request.order(),
                        "asn",
                        request.asn(),
                        "localityLanguage",
                        request.localityLanguage(),
                        "isv4",
                        request.isv4()),
                PrefixesListResponse.class);
        });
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
        return getBgpPrefixesAsync(
                BgpPrefixesOptions.builder()
                        .asn(asn)
                        .isv4(isv4)
                        .batchSize(batchSize)
                        .offset(offset)
                        .sort(sort)
                        .order(order)
                        .bogonsOnly(bogonsOnly)
                        .localityLanguage(localityLanguage)
                        .build());
    }

    public AddressSpaceStatsResponse getAddressSpaceStatsIpv4() {
        return BdcHttpClient.join(getAddressSpaceStatsIpv4Async());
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
        return BdcHttpClient.join(
                getNetworksByCidrAsync(cidr, depthLimit, localityLanguage, subnetsBatchSize, subnetsOffset));
    }

    public CompletableFuture<NetworkByCidrResponse> getNetworksByCidrAsync(
            String cidr,
            Integer depthLimit,
            String localityLanguage,
            Integer subnetsBatchSize,
            Integer subnetsOffset) {
        return BdcHttpClient.guard(() -> {
        Checks.requireText(cidr, "cidr");
        Checks.min("depthLimit", depthLimit, 1);
        Checks.max("subnetsBatchSize", subnetsBatchSize, 20);
        Checks.min("subnetsBatchSize", subnetsBatchSize, 0);
        Checks.min("subnetsOffset", subnetsOffset, 0);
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
        });
    }

    public TorExitNodesResponse getTorExitNodes() {
        return getTorExitNodes(null, null, null, null, null);
    }

    public TorExitNodesResponse getTorExitNodes(int batchSize, int offset) {
        return getTorExitNodes(batchSize, offset, null, null, null);
    }

    public TorExitNodesResponse getTorExitNodes(
            Integer batchSize, Integer offset, String sort, String order, String localityLanguage) {
        return BdcHttpClient.join(getTorExitNodesAsync(batchSize, offset, sort, order, localityLanguage));
    }

    public CompletableFuture<TorExitNodesResponse> getTorExitNodesAsync(
            Integer batchSize, Integer offset, String sort, String order, String localityLanguage) {
        return BdcHttpClient.guard(() -> {
        Checks.max("batchSize", batchSize, 1000);
        Checks.min("batchSize", batchSize, 0);
        Checks.min("offset", offset, 0);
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
        });
    }
}
