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
        assertEquals(1.0, coordinates.getOpacity());
        assertEquals(0xFFFFD43B, coordinates.getColorArgb());
        assertEquals(1.0, fps.getScale());
        assertEquals(1.0, fps.getOpacity());
        assertEquals(0xFF0057B8, fps.getColorArgb());
        assertEquals(3, coordinates.getSettings().size());
        assertEquals(3, fps.getSettings().size());
    }

    @Test
    void opacityAdjustsOnlyTheAlphaChannelAndClampsItsInput() {
        assertEquals(0x80FFD43B, HudRenderer.applyOpacity(0xFFFFD43B, 0.5));
        assertEquals(0x000057B8, HudRenderer.applyOpacity(0xFF0057B8, 0.0));
        assertEquals(0xFF0057B8, HudRenderer.applyOpacity(0xFF0057B8, 1.5));
        assertEquals(0x000057B8, HudRenderer.applyOpacity(0xFF0057B8, -0.5));
    }
}
