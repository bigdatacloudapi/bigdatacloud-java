package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AdministrativeArea {
    public String name;
    public String description;
    public String isoName;
    public String isoCode;
    public int adminLevel;
    public int order;
}
