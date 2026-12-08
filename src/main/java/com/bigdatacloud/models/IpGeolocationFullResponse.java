package com.bigdatacloud.models;

/** IP geolocation with confidence area and hazard report. */
public class IpGeolocationFullResponse extends IpGeolocationWithConfidenceAreaResponse {
    public String securityThreat;
    public HazardReport hazardReport;
}
