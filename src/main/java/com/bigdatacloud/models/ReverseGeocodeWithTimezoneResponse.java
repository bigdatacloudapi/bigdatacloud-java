package com.bigdatacloud.models;

/** Reverse geocode including the time zone at those coordinates. */
public class ReverseGeocodeWithTimezoneResponse extends ReverseGeocodeResponse {
    public TimezoneResponse timeZone;
}
