package com.bigdatacloud.models;

import java.util.List;

/** A page of Tor exit nodes. */
public class TorExitNodesResponse extends ApiModel {
    public Long total;
    public Long offset;
    public Long batch;
    public List<TorExitNode> nodes;
}
