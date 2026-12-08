package com.bigdatacloud.models;

import java.util.List;

/** One Tor exit node. */
public class TorExitNode extends ApiModel {
    public String ip;
    public String countryName;
    public String countryCode;
    public List<Carrier> carriers;
}
