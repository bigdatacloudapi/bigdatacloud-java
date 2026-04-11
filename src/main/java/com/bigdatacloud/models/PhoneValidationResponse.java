package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PhoneValidationResponse {
    public boolean isValid;
    public String e164Format;
    public String internationalFormat;
    public String nationalFormat;
    public String lineType;
    public String location;
    public CountryInfo country;
}
