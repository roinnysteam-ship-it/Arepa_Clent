package com.arepa.client.setting;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SettingTest {
    @Test
    void booleanSettingCanChangeAndReset() {
        BooleanSetting setting = new BooleanSetting("shadow", "Sombra", "", true);
        setting.setValue(false);
        assertFalse(setting.getValue());
        setting.reset();
        assertTrue(setting.getValue());
    }

    @Test
    void numberSettingEnforcesRangeAndStep() {
        NumberSetting setting = new NumberSetting("scale", "Escala", "", 1.0, 0.5, 2.0, 0.25);
        setting.setValue(1.75);
        assertEquals(1.75, setting.getValue());
        assertThrows(IllegalArgumentException.class, () -> setting.setValue(2.25));
        assertThrows(IllegalArgumentException.class, () -> setting.setValue(1.1));
        assertThrows(IllegalArgumentException.class, () -> setting.setValue(Double.NaN));
    }

    @Test
    void colorSettingPreservesArgbValue() {
        ColorSetting setting = new ColorSetting("tint", "Color", "", 0x80F0C020);
        assertEquals(0x80F0C020, setting.getValue());
    }

    @Test
    void rejectsInvalidNumberDefinition() {
        assertThrows(IllegalArgumentException.class,
                () -> new NumberSetting("scale", "Escala", "", 1, 0, 2, 0));
    }
}
