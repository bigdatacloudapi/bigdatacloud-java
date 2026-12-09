package com.bigdatacloud.models;

import java.util.List;

/** A page of ranked autonomous systems. */
public class AsnRankListResponse extends ApiModel {
    public Long total;
    public Long offset;
    public Long batch;
    public List<AsnRankEntry> asns;
}
