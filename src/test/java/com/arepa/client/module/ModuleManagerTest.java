package com.arepa.client.module;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModuleManagerTest {

    @Test
    void registersAndFindsModulesById() {
        ModuleManager manager = new ModuleManager();
        Module module = module("coordinates", ModuleCategory.VISUAL, true);

        manager.register(module);

        assertEquals(1, manager.size());
        assertTrue(manager.get("coordinates").isPresent());
        assertEquals(module, manager.get("coordinates").orElseThrow());
    }

    @Test
    void rejectsDuplicateIdsWithoutReplacingTheOriginalModule() {
        ModuleManager manager = new ModuleManager();
        Module original = module("coordinates", ModuleCategory.VISUAL, false);
        Module duplicate = module("coordinates", ModuleCategory.UTILITIES, true);
        manager.register(original);

        assertThrows(IllegalArgumentException.class, () -> manager.register(duplicate));

        assertEquals(1, manager.size());
        assertEquals(original, manager.get("coordinates").orElseThrow());
    }

    @Test
    void returnsIndependentImmutableListsForCategoriesAndEnabledModules() {
        ModuleManager manager = new ModuleManager();
        Module visualEnabled = module("coordinates", ModuleCategory.VISUAL, true);
        Module visualDisabled = module("armor", ModuleCategory.VISUAL, false);
        Module utilityEnabled = module("timer", ModuleCategory.UTILITIES, true);
        manager.register(visualEnabled);
        manager.register(visualDisabled);
        manager.register(utilityEnabled);

        List<Module> visualModules = manager.getByCategory(ModuleCategory.VISUAL);
        List<Module> enabledModules = manager.getEnabled();

        assertEquals(List.of(visualEnabled, visualDisabled), visualModules);
        assertEquals(List.of(visualEnabled, utilityEnabled), enabledModules);
        assertThrows(UnsupportedOperationException.class, visualModules::clear);
        assertThrows(UnsupportedOperationException.class, enabledModules::clear);
        assertEquals(3, manager.size());
    }

    @Test
    void rejectsNullInputs() {
        ModuleManager manager = new ModuleManager();

        assertThrows(NullPointerException.class, () -> manager.register(null));
        assertThrows(NullPointerException.class, () -> manager.get(null));
        assertThrows(NullPointerException.class, () -> manager.getByCategory(null));
        assertFalse(manager.get("missing").isPresent());
    }

    private static Module module(String id, ModuleCategory category, boolean enabled) {
        return new Module(id, id, "Test module", category, enabled) { };
    }
}
