package com.bigdatacloud.models;

/** Email verification result. */
public class EmailVerificationResponse extends ApiModel {
    public String inputData;
    public Boolean isValid;
    public Boolean isSyntaxValid;
    public Boolean isMailServerDefined;
    public Boolean isKnownSpammerDomain;
    public Boolean isDisposable;
}
