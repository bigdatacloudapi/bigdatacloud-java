package com.bigdatacloud.models;

/** US FIPS codes for a locality, when the API supplies them. */
public class Fips extends ApiModel {
    public String state;
    public String county;
    public String countySubdivision;
    public String place;
}
