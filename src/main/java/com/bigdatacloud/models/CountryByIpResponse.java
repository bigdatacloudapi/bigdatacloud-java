package com.bigdatacloud.models;

/** Envelope returned by country-by-ip. The country itself is {@link #country}. */
public class CountryByIpResponse extends ApiModel {
    public String ip;
    public String localityLanguageRequested;
    public Boolean isReachableGlobally;
    public CountryInfo country;
    public String lastUpdated;
}
