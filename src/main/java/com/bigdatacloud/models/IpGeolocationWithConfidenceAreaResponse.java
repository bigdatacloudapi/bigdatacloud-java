package com.bigdatacloud.models;

import java.util.List;

/** IP geolocation plus confidence and the confidence-area polygon. */
public class IpGeolocationWithConfidenceAreaResponse extends IpGeolocationResponse {
    public String confidence;
    public List<GeoPoint> confidenceArea;
    public Long deploymentExtentKm;
}
