package com.bigdatacloud.models;

import java.util.List;

/** Country reference returned by country info and nested under other responses. */
public class CountryInfo extends ApiModel {
    public String isoAlpha2;
    public String isoAlpha3;
    public Long m49Code;
    public String name;
    public String isoName;
    public String isoNameFull;
    public List<IsoAdminLanguage> isoAdminLanguages;
    public String unRegion;
    public Currency currency;
    public WBClassification wbRegion;
    public WBClassification wbIncomeLevel;
    public String callingCode;
    public String countryFlagEmoji;
    public String wikidataId;
    public Long geonameId;
    public Boolean isIndependent;
}
