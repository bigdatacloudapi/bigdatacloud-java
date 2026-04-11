package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AsnInfoResponse {
    public String asn;
    public long asnNumeric;
    public String organisation;
    public String name;
    public String registry;
    public String registeredCountry;
    public int rank;
    public String rankText;
    public long totalIpv4Addresses;
    public int totalIpv4Prefixes;
    public int totalIpv6Prefixes;
}
