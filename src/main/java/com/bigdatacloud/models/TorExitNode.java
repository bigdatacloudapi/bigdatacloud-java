package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TorExitNode {
    public String ip;
    public String countryCode;
    public String countryName;
    public String asn;
    public String organisation;
}
