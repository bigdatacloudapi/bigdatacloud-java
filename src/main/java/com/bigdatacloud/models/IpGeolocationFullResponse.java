package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class IpGeolocationFullResponse {
    public String ip;
    public CountryInfo country;
    public Location location;
    public Network network;
    public String confidence;
    public List<GeoPoint> confidenceArea;
    public String securityThreat;
    public HazardReport hazardReport;
    public String lastUpdated;
}
