package com.ecotrack;

import com.ecotrack.config.EcoTrackProperties;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EcoTrackPropertiesTest {
    @Test
    void recordHoldsValues() {
        var p = new EcoTrackProperties(80, 48, 90, true);
        assertEquals(80, p.overflowThreshold());
    }
}
