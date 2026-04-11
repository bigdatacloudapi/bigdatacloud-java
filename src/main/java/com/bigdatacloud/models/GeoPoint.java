package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** A latitude/longitude coordinate used in confidence area polygons. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeoPoint {
    public double latitude;
    public double longitude;
}
