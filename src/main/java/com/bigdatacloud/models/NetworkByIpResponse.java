package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class NetworkByIpResponse {
    public String ip;
    public String registry;
    public String registryStatus;
    public String registeredCountry;
    public String registeredCountryName;
    public String organisation;
    public boolean isReachableGlobally;
    public boolean isBogon;
    public String bgpPrefix;
    public String bgpPrefixNetworkAddress;
    public String bgpPrefixLastAddress;
    public long totalAddresses;
    public List<Carrier> carriers;
}
