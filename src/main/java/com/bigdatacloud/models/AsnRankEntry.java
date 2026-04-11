package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AsnRankEntry {
    public String asn;
    public long asnNumeric;
    public String organisation;
    public String registeredCountry;
    public int rank;
    public String rankText;
    public long totalIpv4Addresses;
}
