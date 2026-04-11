package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ReverseGeocodeWithTimezoneResponse {
    public double latitude;
    public double longitude;
    public String plusCode;
    public String city;
    @JsonProperty("localityName")
    public String locality;
    public String postcode;
    public String principalSubdivision;
    public String principalSubdivisionCode;
    public String countryName;
    public String countryCode;
    public String continent;
    public String continentCode;
    public boolean isEuropeanUnion;
    public LocalityInfo localityInfo;
    public TimezoneResponse timeZone;
}
