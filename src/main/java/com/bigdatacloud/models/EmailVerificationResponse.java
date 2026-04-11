package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EmailVerificationResponse {
    public String inputData;
    public boolean isValid;
    public boolean isSyntaxValid;
    public boolean isMailServerDefined;
    public boolean isKnownSpammerDomain;
    public boolean isDisposable;
    public boolean isValidForReceiving;
}
