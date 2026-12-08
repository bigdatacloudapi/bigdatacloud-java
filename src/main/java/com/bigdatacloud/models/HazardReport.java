package com.bigdatacloud.models;

/**
 * Hazard report. Every flag is nullable: a missing field stays null and is never treated as false.
 * {@code isAnycast} is returned by the production API and is modelled as a nullable boolean.
 */
public class HazardReport extends ApiModel {
    public Boolean isKnownAsTorServer;
    public Boolean isKnownAsVpn;
    public Boolean isKnownAsProxy;
    public Boolean isSpamhausDrop;
    public Boolean isSpamhausEdrop;
    public Boolean isSpamhausAsnDrop;
    public Boolean isBlacklistedUceprotect;
    public Boolean isBlacklistedBlocklistDe;
    public Boolean isKnownAsMailServer;
    public String mailServerDomain;
    public Boolean isKnownAsPublicRouter;
    public Boolean isBogon;
    public Boolean isUnreachable;
    public Long hostingLikelihood;
    public Boolean isHostingAsn;
    public Boolean isCellular;
    public Boolean iCloudPrivateRelay;
    public Boolean isAnycast;
}
