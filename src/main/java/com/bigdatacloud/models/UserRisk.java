package com.bigdatacloud.models;

/**
 * User-risk assessment. {@code risk} is a string (documented values Low, Moderate and High). An
 * unrecognised value is kept as returned.
 */
public class UserRisk extends ApiModel {
    public String risk;
    public String description;
}
