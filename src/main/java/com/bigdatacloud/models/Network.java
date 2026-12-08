package com.bigdatacloud.models;

import java.math.BigInteger;
import java.util.List;

/** BGP network block nested under geolocation and network-by-CIDR responses. */
public class Network extends ApiModel {
    public String registry;
    public String registryStatus;
    public String registeredCountry;
    public String registeredCountryName;
    public String organisation;
    public Boolean isReachableGlobally;
    public Boolean isBogon;
    public String bgpPrefix;
    public String bgpPrefixNetworkAddress;
    public String bgpPrefixLastAddress;
    public BigInteger totalAddresses;
    public List<Carrier> carriers;
    public List<Carrier> viaCarriers;
    public Long totalSubnets;
    public List<Subnet> subnets;
}
