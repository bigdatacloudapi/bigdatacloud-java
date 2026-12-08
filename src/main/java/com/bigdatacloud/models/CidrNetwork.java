package com.bigdatacloud.models;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.BigInteger;
import java.util.List;

/**
 * One node in the network-by-CIDR prefix tree. {@code subnets} is documented as a recursive tree
 * and is currently omitted by the API; it is kept as raw JSON so a future object or the synthetic
 * fixture both survive.
 */
public class CidrNetwork extends ApiModel {
    public String cidr;
    public String type;
    public Long deepCount;
    public BigInteger totalAnnounced;
    public BigInteger size;
    public Long bogonsCount;
    public List<JsonNode> subnets;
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
}
