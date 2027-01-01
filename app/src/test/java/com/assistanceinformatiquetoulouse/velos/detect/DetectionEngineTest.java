package com.assistanceinformatiquetoulouse.velos.detect;

import com.assistanceinformatiquetoulouse.velos.data.Radar;
import com.assistanceinformatiquetoulouse.velos.geo.GeoPosition;
import com.assistanceinformatiquetoulouse.velos.params.AppParameters;

import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class DetectionEngineTest {
    private final AppParameters parameters = new AppParameters(1, 30, 150, 50, 2, true);
    private final Radar radar = new Radar(1, 48.0, 2.0015, 2, "Test", "Est", 50);

    @Test
    public void selectsRadarOnTrajectory() {
        DetectionEngine engine = new DetectionEngine();
        engine.process(new GeoPosition(48.0, 2.0, 0),
                Collections.singletonList(radar), parameters);
        DetectionResult second = engine.process(new GeoPosition(48.0, 2.001, 10000),
                Collections.singletonList(radar), parameters);
        assertTrue(second.getInstantSpeedKmh() > 0);
        DetectionResult third = engine.process(new GeoPosition(48.0, 2.001, 20000),
                Collections.singletonList(radar), parameters);
        assertNotNull(third.getSelectedRadar());
        assertEquals(1, third.getSelectedRadar().getId());
        assertEquals(0, third.getIndexSelectedRadar());
    }

    @Test
    public void zeroSpeedProducesEmptySegmentWithoutError() {
        DetectionEngine engine = new DetectionEngine();
        DetectionResult result = engine.process(new GeoPosition(48.0, 2.0, 0),
                Collections.singletonList(radar), parameters);
        assertEquals(0.0, result.getInstantSpeedKmh(), 0.0);
        assertEquals(0.0, result.getSegmentLengthMeters(), 0.0);
        assertEquals(-1, result.getIndexSelectedRadar());
    }

    @Test
    public void identicalPositionsDoNotCauseDivisionByZero() {
        DetectionEngine engine = new DetectionEngine();
        engine.process(new GeoPosition(48.0, 2.0, 0),
                Collections.singletonList(radar), parameters);
        DetectionResult result = engine.process(new GeoPosition(48.0, 2.0, 0),
                Collections.singletonList(radar), parameters);
        assertEquals(0.0, result.getInstantSpeedKmh(), 0.0);
        assertEquals(0.0, result.getSegmentLengthMeters(), 0.0);
    }
}
