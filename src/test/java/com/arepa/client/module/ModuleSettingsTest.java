package com.arepa.client.module;

import com.arepa.client.setting.BooleanSetting;
import com.arepa.client.setting.NumberSetting;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModuleSettingsTest {
    @Test
    void moduleExposesRegisteredSettingsInStableOrder() {
        TestModule module = new TestModule();
        assertEquals(2, module.getSettings().size());
        assertEquals("visible", module.getSettings().get(0).getId());
        assertTrue(module.getSetting("visible").isPresent());
        assertTrue(module.getSetting("missing").isEmpty());
    }

    @Test
    void rejectsDuplicateSettingIds() {
        assertThrows(IllegalArgumentException.class, DuplicateSettingModule::new);
    }

    private static final class TestModule extends Module {
        private TestModule() {
            super("test", "Test", "", ModuleCategory.HUD, false);
            registerSetting(new BooleanSetting("visible", "Visible", "", true));
            registerSetting(new NumberSetting("scale", "Scale", "", 1.0, 0.5, 2.0, 0.25));
        }
    }

    private static final class DuplicateSettingModule extends Module {
        private DuplicateSettingModule() {
            super("duplicate", "Duplicate", "", ModuleCategory.HUD, false);
            registerSetting(new BooleanSetting("same", "One", "", true));
            registerSetting(new BooleanSetting("same", "Two", "", false));
        }
    }
}
