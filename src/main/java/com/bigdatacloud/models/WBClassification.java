package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** A World Bank region or income level classification. */
@JsonIgnoreProperties(ignoreUnknown = true)
public class WBClassification {
    public String id;
    public String value;
}
