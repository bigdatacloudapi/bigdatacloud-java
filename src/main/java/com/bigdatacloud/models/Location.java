package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Location {
    public String continent;
    public String continentCode;
    public boolean isEuropeanUnion;
    public String city;
    @JsonProperty("localityName")
    public String locality;
    public String postcode;
    public String plusCode;
    public String principalSubdivision;
    public String principalSubdivisionCode;
    public String countryName;
    public String countryCode;
}
