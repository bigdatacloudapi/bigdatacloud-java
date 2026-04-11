package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class NetworkByCidrResponse {
    public String cidr;
    public String parent;
    public Network network;
}
