package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CountryInfo {
    public String isoAlpha2;
    public String isoAlpha3;
    public int m49Code;
    public String name;
    public String isoName;
    public String isoNameFull;
    public String unRegion;
    public String callingCode;
    public String countryFlagEmoji;
    public Currency currency;
    public WBClassification wbRegion;
    public WBClassification wbIncomeLevel;
}
