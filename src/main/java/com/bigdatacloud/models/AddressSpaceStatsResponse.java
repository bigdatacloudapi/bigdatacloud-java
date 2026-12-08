package com.bigdatacloud.models;

import java.math.BigInteger;
import java.util.List;

/** IPv4 address-space monitoring totals. */
public class AddressSpaceStatsResponse extends ApiModel {
    public BigInteger totalAddresses;
    public BigInteger totalAnnounced;
    public Long totalBogon;
    public List<AddressSpaceDistribution> distribution;
    public String updated;
    public String bgpDataTimeStamp;
    public String registryDataTimeStamp;
}
