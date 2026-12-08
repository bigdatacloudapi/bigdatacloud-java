package com.bigdatacloud.models;

import java.util.List;

/** Extended ASN record, including peers, transit and the service-area polygon. */
public class AsnInfoFullResponse extends AsnInfoResponse {
    public Long totalReceivingFrom;
    public List<AsnPeer> receivingFrom;
    public Long totalTransitTo;
    public List<AsnPeer> transitTo;
    public List<GeoPoint> confidenceArea;
}
