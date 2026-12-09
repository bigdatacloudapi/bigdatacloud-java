package com.bigdatacloud.models;

/** IANA time zone details. Shared by the time zone endpoints and nested timeZone objects. */
public class TimezoneResponse extends ApiModel {
    public String ianaTimeId;
    public String displayName;
    public String effectiveTimeZoneFull;
    public String effectiveTimeZoneShort;
    public Long utcOffsetSeconds;
    public String utcOffset;
    public Boolean isDaylightSavingTime;
    public String localTime;
    public String utcTime;
}
