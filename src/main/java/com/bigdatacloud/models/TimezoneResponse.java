package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TimezoneResponse {
    public String ianaTimeId;
    public String displayName;
    public String utcOffset;
    public int utcOffsetSeconds;
    public boolean isDaylightSavingTime;
    public String localTime;
}
