package com.bigdatacloud.models;

/** Phone number validation result. {@code location} is a place name, not a geolocation object. */
public class PhoneValidationResponse extends ApiModel {
    public Boolean isValid;
    public String e164Format;
    public String internationalFormat;
    public String nationalFormat;
    public String location;
    public String lineType;
    public CountryInfo country;
}
