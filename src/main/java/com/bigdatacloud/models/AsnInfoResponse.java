package com.bigdatacloud.models;

/** Short ASN record. */
public class AsnInfoResponse extends ApiModel {
    public String asn;
    public Long asnNumeric;
    public String organisation;
    public String name;
    public String registry;
    public String registeredCountry;
    public String registeredCountryName;
    public String registrationDate;
    public String registrationLastChange;
    public Long totalIpv4Addresses;
    public Long totalIpv4Prefixes;
    public Long totalIpv4BogonPrefixes;
    public Long totalIpv6Prefixes;
    public Long totalIpv6BogonPrefixes;
    public Long rank;
    public String rankText;
}
