package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AsnInfoFullResponse {
    public String asn;
    public int asnNumeric;
    public String organisation;
    public String name;
    public String registry;
    public String registeredCountry;
    public int rank;
    public String rankText;
    public long totalIpv4Addresses;
    public int totalIpv4Prefixes;
    public int totalIpv6Prefixes;
    public int totalReceivingFrom;
    public int totalTransitTo;
    public List<AsnPeer> receivingFrom;
    public List<AsnPeer> transitTo;
    public List<GeoPoint> confidenceArea;
}
