package com.bigdatacloud.models;

import java.util.List;

/** A page of active BGP prefixes. */
public class PrefixesListResponse extends ApiModel {
    public Long total;
    public Long offset;
    public Long batch;
    public List<BgpPrefix> prefixes;
}
