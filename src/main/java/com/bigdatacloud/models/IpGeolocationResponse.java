package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class IpGeolocationResponse {
    public String ip;
    public CountryInfo country;
    public Location location;
    public Network network;
    public String lastUpdated;
}
