package com.bigdatacloud.models;

import java.util.List;

/** One slice of the IPv4 address-space distribution. */
public class AddressSpaceDistribution extends ApiModel {
    public String name;
    public Long totalAddresses;
    public Long totalAnnounced;
    public Long totalBogon;
    public List<AddressSpaceRir> rirs;
}
