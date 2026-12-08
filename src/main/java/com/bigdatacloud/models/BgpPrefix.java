package com.bigdatacloud.models;

import java.util.List;

/** One active BGP prefix. */
public class BgpPrefix extends ApiModel {
    public String bgpPrefix;
    public String bgpPrefixNetworkAddress;
    public String bgpPrefixLastAddress;
    public String registryStatus;
    public Boolean isBogon;
    public Boolean isAnnounced;
    public List<Carrier> carriers;
}
