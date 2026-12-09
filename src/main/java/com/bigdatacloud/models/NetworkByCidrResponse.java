package com.bigdatacloud.models;

import java.util.List;

/** Networks announced inside a CIDR. */
public class NetworkByCidrResponse extends ApiModel {
    public String cidr;
    public String parent;
    public List<CidrNetwork> networks;
    public Network network;
}
