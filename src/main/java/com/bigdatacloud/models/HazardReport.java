package com.bigdatacloud.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class HazardReport {
    public boolean isKnownAsTorServer;
    public boolean isKnownAsVpn;
    public boolean isKnownAsProxy;
    public boolean isKnownAsDatacenter;
    public boolean isKnownAsBot;
    public boolean isSpamhausDrop;
    public boolean isSpamhausEdrop;
    public boolean isSpamhausAsnDrop;
    public boolean isBlacklistedUceprotect;
    public boolean isBlacklistedBlocklistDe;
    public boolean isBlacklistedAaTools;
    public int hostingLikelihood;
    public boolean isHostingAsn;
    public boolean isCellular;
    public String securityThreat;
    public UserRisk userRisk;
}
