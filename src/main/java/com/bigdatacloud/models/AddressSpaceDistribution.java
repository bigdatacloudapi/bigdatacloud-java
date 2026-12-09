package com.bigdatacloud.models;

import java.math.BigInteger;
import java.util.List;

/** One slice of the IPv4 address-space distribution. */
public class AddressSpaceDistribution extends ApiModel {
    public String name;
    public BigInteger totalAddresses;
    public BigInteger totalAnnounced;
    public Long totalBogon;
    public List<AddressSpaceRir> rirs;
}
