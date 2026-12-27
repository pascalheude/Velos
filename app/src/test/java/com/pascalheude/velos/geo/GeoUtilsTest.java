package com.assistanceinformatiquetoulouse.velos.geo;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class GeoUtilsTest {
    @Test
    public void haversineComputesGroundDistance() {
        double distance = GeoUtils.haversineDistanceMeters(48.0, 2.0, 48.0, 2.001);
        assertEquals(74.4, distance, 0.1);
    }

    @Test
    public void bearingIsComputedAndNormalized() {
        GeoPosition from = new GeoPosition(48.0, 2.0, 0);
        GeoPosition north = new GeoPosition(48.001, 2.0, 1000);
        GeoPosition south = new GeoPosition(47.999, 2.0, 1000);
        assertEquals(0.0, GeoUtils.initialBearingDegrees(from, north), 0.001);
        assertEquals(180.0, GeoUtils.initialBearingDegrees(from, south), 0.001);
        assertEquals(270.0, GeoUtils.normalizeBearing(-90.0), 0.0);
    }
}
