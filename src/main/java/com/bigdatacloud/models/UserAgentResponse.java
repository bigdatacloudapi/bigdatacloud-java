package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserAgentResponse {
    public String userAgentRaw;
    public String userAgentDisplay;
    public String userAgent;
    public String device;
    public String os;
    public boolean isMobile;
    public boolean isSpider;
}
