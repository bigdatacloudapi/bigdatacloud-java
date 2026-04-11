package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Carrier {
    public String asn;
    public int asnNumeric;
    public String organisation;
}
