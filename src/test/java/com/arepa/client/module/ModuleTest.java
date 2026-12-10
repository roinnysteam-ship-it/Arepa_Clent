package com.arepa.client.module;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModuleTest {

    @Test
    void lifecycleCallbacksObserveTheNewStateAndDoNotRunForNoOpTransitions() {
        RecordingModule module = new RecordingModule();

        module.setEnabled(true);
        module.setEnabled(true);

        assertTrue(module.isEnabled());
        assertEquals(1, module.enableCalls);
        assertTrue(module.enabledDuringEnable);

        module.setEnabled(false);
        module.setEnabled(false);

        assertFalse(module.isEnabled());
        assertEquals(1, module.disableCalls);
        assertFalse(module.disabledDuringDisable);
    }

    @Test
    void failedEnableRestoresTheDisabledState() {
        Module module = new Module(
                "failing-enable", "Failing enable", "Test module",
                ModuleCategory.UTILITIES, false
        ) {
            @Override
            protected void onEnable() {
                assertTrue(isEnabled(), "The callback should observe the requested state");
                throw new IllegalStateException("enable failed");
            }
        };

        assertThrows(IllegalStateException.class, () -> module.setEnabled(true));

        assertFalse(module.isEnabled());
    }

    @Test
    void failedDisableRestoresTheEnabledState() {
        Module module = new Module(
                "failing-disable", "Failing disable", "Test module",
                ModuleCategory.UTILITIES, true
        ) {
            @Override
            protected void onDisable() {
                assertFalse(isEnabled(), "The callback should observe the requested state");
                throw new IllegalStateException("disable failed");
            }
        };

        assertThrows(IllegalStateException.class, () -> module.setEnabled(false));

        assertTrue(module.isEnabled());
    }

    private static final class RecordingModule extends Module {
        private int enableCalls;
        private int disableCalls;
        private boolean enabledDuringEnable;
        private boolean disabledDuringDisable;

        private RecordingModule() {
            super("recording", "Recording", "Test module",
                    ModuleCategory.UTILITIES, false);
        }

        @Override
        protected void onEnable() {
            enableCalls++;
            enabledDuringEnable = isEnabled();
        }

        @Override
        protected void onDisable() {
            disableCalls++;
            disabledDuringDisable = isEnabled();
        }
    }
}
