package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class BgpPrefix {
    public String bgpPrefix;
    public String bgpPrefixNetworkAddress;
    public String bgpPrefixLastAddress;
    public long totalAddresses;
    public String allocationDate;
    public boolean isBogon;
}
