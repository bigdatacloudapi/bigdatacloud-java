package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PrefixesListResponse {
    public String asn;
    public int total;
    public List<BgpPrefix> prefixes;
}
