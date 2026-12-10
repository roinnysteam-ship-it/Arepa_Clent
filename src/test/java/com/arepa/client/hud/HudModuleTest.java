package com.arepa.client.hud;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HudModuleTest {
    @Test
    void hudModulesAreEnabledByDefaultAndHaveStableIds() {
        CoordinatesHudModule coordinates = new CoordinatesHudModule();
        FpsHudModule fps = new FpsHudModule();

        assertEquals("coordinates_hud", coordinates.getId());
        assertEquals("fps_hud", fps.getId());
        assertTrue(coordinates.isEnabled());
        assertTrue(fps.isEnabled());
    }
}
