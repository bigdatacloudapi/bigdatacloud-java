package com.bigdatacloud.models;

import java.util.List;

/** IPv4 address-space monitoring totals. */
public class AddressSpaceStatsResponse extends ApiModel {
    public Long totalAddresses;
    public Long totalAnnounced;
    public Long totalBogon;
    public List<AddressSpaceDistribution> distribution;
    public String updated;
    public String bgpDataTimeStamp;
    public String registryDataTimeStamp;
}
