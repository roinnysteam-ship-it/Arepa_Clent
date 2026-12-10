package com.arepa.client.module;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModuleManagerTest {

    @Test
    void registersAndFindsModulesById() {
        ModuleManager manager = new ModuleManager();
        Module module = new TestModule("coordinates", ModuleCategory.HUD);

        manager.register(module);

        assertEquals(1, manager.size());
        assertSame(module, manager.get("coordinates").orElseThrow());
        assertEquals(List.of(module), manager.getAll());
    }

    @Test
    void rejectsDuplicateIds() {
        ModuleManager manager = new ModuleManager();
        manager.register(new TestModule("coordinates", ModuleCategory.HUD));

        assertThrows(IllegalArgumentException.class,
                () -> manager.register(new TestModule("coordinates", ModuleCategory.VISUAL)));
        assertEquals(1, manager.size());
    }

    @Test
    void filtersModulesByCategoryAndEnabledState() {
        ModuleManager manager = new ModuleManager();
        Module hud = new TestModule("coordinates", ModuleCategory.HUD);
        Module visual = new TestModule("fullbright", ModuleCategory.VISUAL);
        visual.setEnabled(true);
        manager.register(hud);
        manager.register(visual);

        assertEquals(List.of(hud), manager.getByCategory(ModuleCategory.HUD));
        assertEquals(List.of(visual), manager.getEnabled());
    }

    @Test
    void returnedCollectionsAreImmutableSnapshots() {
        ModuleManager manager = new ModuleManager();
        manager.register(new TestModule("coordinates", ModuleCategory.HUD));

        assertThrows(UnsupportedOperationException.class,
                () -> manager.getAll().clear());
        assertThrows(UnsupportedOperationException.class,
                () -> manager.getByCategory(ModuleCategory.HUD).clear());
    }

    @Test
    void lifecycleHooksRunOnlyWhenStateChanges() {
        CountingModule module = new CountingModule();

        module.setEnabled(true);
        module.setEnabled(true);
        module.setEnabled(false);
        module.setEnabled(false);

        assertEquals(1, module.enableCalls);
        assertEquals(1, module.disableCalls);
        assertFalse(module.isEnabled());
    }

    @Test
    void failedLifecycleHookDoesNotCommitNewState() {
        Module module = new TestModule("broken", ModuleCategory.UTILITIES) {
            @Override
            protected void onEnable() {
                throw new IllegalStateException("expected test failure");
            }
        };

        assertThrows(IllegalStateException.class, () -> module.setEnabled(true));
        assertFalse(module.isEnabled());
    }

    private static class TestModule extends Module {
        private TestModule(String id, ModuleCategory category) {
            super(id, id, "Test module", category, false);
        }
    }

    private static final class CountingModule extends TestModule {
        private int enableCalls;
        private int disableCalls;

        private CountingModule() {
            super("counter", ModuleCategory.UTILITIES);
        }

        @Override
        protected void onEnable() {
            enableCalls++;
        }

        @Override
        protected void onDisable() {
            disableCalls++;
        }
    }
}
