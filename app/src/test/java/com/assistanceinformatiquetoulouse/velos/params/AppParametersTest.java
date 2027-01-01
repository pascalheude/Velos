package com.assistanceinformatiquetoulouse.velos.params;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AppParametersTest {
    @Test
    public void defaultsAreValid() {
        assertTrue(AppParameters.defaults().isValid());
    }

    @Test
    public void valuesOutsideRangesAreRejected() {
        assertFalse(new AppParameters(0, 30, 150, 50, 2, true).isValid());
        assertFalse(new AppParameters(1, 10, 150, 50, 2, false).isValid());
        assertFalse(new AppParameters(1, 30, 140, 50, 2, true).isValid());
        assertFalse(new AppParameters(1, 30, 150, 101, 2, false).isValid());
        assertFalse(new AppParameters(1, 30, 150, 50, 11, true).isValid());
    }
}
