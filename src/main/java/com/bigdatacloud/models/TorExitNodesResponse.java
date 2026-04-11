package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TorExitNodesResponse {
    public int total;
    public List<TorExitNode> nodes;
}
