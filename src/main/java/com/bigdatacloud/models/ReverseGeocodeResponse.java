package com.bigdatacloud.models;

/** Reverse geocode to city. */
public class ReverseGeocodeResponse extends ApiModel {
    public Double latitude;
    public Double longitude;
    public String localityLanguageRequested;
    public String continent;
    public String continentCode;
    public String countryName;
    public String countryCode;
    public String principalSubdivision;
    public String principalSubdivisionCode;
    public String city;
    public String locality;
    public String postcode;
    public String plusCode;
    public Fips fips;
    public String csdCode;
    public LocalityInfo localityInfo;
}
