package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LocalityInfo {
    public List<AdministrativeArea> administrative;
    public List<AdministrativeArea> informative;
}
