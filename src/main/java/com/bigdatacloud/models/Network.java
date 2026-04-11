package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Network {
    public String registry;
    public String registryStatus;
    public String registeredCountry;
    public String registeredCountryName;
    public String organisation;
    public String bgpPrefix;
    public String asn;
    public boolean isBogon;
    public List<Carrier> carriers;
}
