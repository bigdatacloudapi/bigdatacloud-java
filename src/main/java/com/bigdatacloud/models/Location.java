package com.bigdatacloud.models;

/** Location block on IP geolocation responses. */
public class Location extends ApiModel {
    public String principalSubdivision;
    public String isoPrincipalSubdivision;
    public String isoPrincipalSubdivisionCode;
    public String continent;
    public String continentCode;
    public String city;
    public String localityName;
    public String postcode;
    public Double latitude;
    public Double longitude;
    public String plusCode;
    public Fips fips;
    public String csdCode;
    public TimezoneResponse timeZone;
    public LocalityInfo localityInfo;
}
