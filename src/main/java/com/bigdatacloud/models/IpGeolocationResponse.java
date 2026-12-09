package com.bigdatacloud.models;

/** IP geolocation for an address. */
public class IpGeolocationResponse extends ApiModel {
    public String ip;
    public String localityLanguageRequested;
    public Boolean isReachableGlobally;
    public CountryInfo country;
    public Location location;
    public String lastUpdated;
    public Network network;
}
