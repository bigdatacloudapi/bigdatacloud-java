package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AsnRankListResponse {
    public int total;
    public List<AsnRankEntry> asns;
}
