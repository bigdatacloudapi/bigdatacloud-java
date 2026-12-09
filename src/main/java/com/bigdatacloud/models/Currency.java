package com.bigdatacloud.models;

/** ISO 4217 currency attached to a country. */
public class Currency extends ApiModel {
    public Long numericCode;
    public String code;
    public String name;
    public Long minorUnits;
}
