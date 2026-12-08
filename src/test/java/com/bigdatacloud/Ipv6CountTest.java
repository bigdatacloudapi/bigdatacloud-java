package com.bigdatacloud;

import com.bigdatacloud.models.CidrNetwork;
import java.math.BigInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** IPv6 address counts are 128-bit and must survive as exact integers. */
class Ipv6CountTest extends MockSupport {
    private static final BigInteger CONFIDENCE_TOTAL = new BigInteger("4835703278458516698824704");
    private static final BigInteger CIDR_TOTAL = new BigInteger("39614081257132168796771975168");

    @BeforeEach
    void setUp() throws Exception {
        start(0);
    }

    @AfterEach
    void tearDown() throws Exception {
        stop();
    }

    @Test
    void confidenceAreaKeepsTheExactAddressCount() throws Exception {
        enqueue("ipv6-with-confidence");
        var geo = client.ipGeolocation().getWithConfidenceArea("2001:db8::1", null);
        assertEquals("2001:db8::1", geo.ip);
        assertNotNull(geo.network);
        assertEquals(CONFIDENCE_TOTAL, geo.network.totalAddresses);
        assertEquals("4835703278458516698824704", geo.network.totalAddresses.toString());
    }

    @Test
    void networkByCidrKeepsExactAnnouncedSizeAndAddressCounts() throws Exception {
        enqueue("ipv6-network-by-cidr");
        var response = client.networkEngineering().getNetworksByCidr("2001:db8::/32");
        assertEquals(2, response.networks.size());
        CidrNetwork range = response.networks.get(0);
        CidrNetwork network = response.networks.get(1);
        assertEquals(CIDR_TOTAL, range.totalAnnounced);
        assertEquals(CIDR_TOTAL, range.size);
        assertEquals(CIDR_TOTAL, network.totalAddresses);
        assertEquals("39614081257132168796771975168", range.totalAnnounced.toString());
        assertEquals("39614081257132168796771975168", range.size.toString());
        assertEquals("39614081257132168796771975168", network.totalAddresses.toString());
        String path = server.takeRequest().getPath();
        assertTrue(path.contains("cidr=2001%3Adb8%3A%3A%2F32"), path);
    }
}
