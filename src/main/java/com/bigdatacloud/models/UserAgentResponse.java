package com.bigdatacloud.models;

/** Parsed user-agent. */
public class UserAgentResponse extends ApiModel {
    public String device;
    public String os;
    public String userAgent;
    public String family;
    public String versionMajor;
    public String versionMinor;
    public String versionPatch;
    public Boolean isSpider;
    public Boolean isMobile;
    public String userAgentDisplay;
}
