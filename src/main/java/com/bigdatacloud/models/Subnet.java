package com.bigdatacloud.models;

/** One subnet row inside a network-by-CIDR network object. */
public class Subnet extends ApiModel {
    public String startAddress;
    public String endAddress;
    public String organisation;
    public String registeredCountry;
    public String registeredCountryName;
}
