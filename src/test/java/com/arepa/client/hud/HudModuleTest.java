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
        assertEquals(1.0, coordinates.getScale());
        assertEquals(0xFFFFD43B, coordinates.getColorArgb());
        assertEquals(1.0, fps.getScale());
        assertEquals(0xFF0057B8, fps.getColorArgb());
        assertEquals(2, coordinates.getSettings().size());
        assertEquals(2, fps.getSettings().size());
    }
}
