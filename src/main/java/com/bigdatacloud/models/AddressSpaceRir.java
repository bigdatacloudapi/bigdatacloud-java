package com.bigdatacloud.models;

import java.math.BigInteger;

/** Address-space totals for one regional internet registry. */
public class AddressSpaceRir extends ApiModel {
    public String name;
    public BigInteger totalAddresses;
    public BigInteger totalAnnounced;
    public Long totalBogon;
}
