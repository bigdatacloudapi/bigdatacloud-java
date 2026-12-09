package com.bigdatacloud.models;

import java.util.List;

/** Administrative and informative locality hierarchy. */
public class LocalityInfo extends ApiModel {
    public List<AdministrativeArea> administrative;
    public List<AdministrativeArea> informative;
}
