package com.bigdatacloud.models;

/** Address-space totals for one regional internet registry. */
public class AddressSpaceRir extends ApiModel {
    public String name;
    public Long totalAddresses;
    public Long totalAnnounced;
    public Long totalBogon;
}
