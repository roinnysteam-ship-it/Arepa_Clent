package com.arepa.client.config;

import com.arepa.client.module.Module;
import com.arepa.client.module.ModuleCategory;
import com.arepa.client.module.ModuleManager;
import com.arepa.client.setting.BooleanSetting;
import com.arepa.client.setting.ColorSetting;
import com.arepa.client.setting.NumberSetting;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ModuleConfigStoreTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void savesAndRestoresModuleStates() throws IOException {
        ModuleManager source = new ModuleManager();
        TestModule sourceModule = new TestModule("coordinates");
        source.register(sourceModule);
        sourceModule.setEnabled(true);

        Path configFile = temporaryDirectory.resolve("nested/arepa-client.json");
        new ModuleConfigStore(configFile, source).save();

        ModuleManager target = new ModuleManager();
        TestModule targetModule = new TestModule("coordinates");
        target.register(targetModule);
        new ModuleConfigStore(configFile, target).load();

        assertTrue(Files.exists(configFile));
        assertTrue(targetModule.isEnabled());
    }

    @Test
    void ignoresUnknownModuleIds() throws IOException {
        Path configFile = temporaryDirectory.resolve("arepa-client.json");
        Files.writeString(configFile,
                """
                {
                  "schemaVersion": 1,
                  "modules": {
                    "removed_module": true
                  }
                }
                """);

        ModuleManager manager = new ModuleManager();
        TestModule knownModule = new TestModule("known");
        manager.register(knownModule);

        assertDoesNotThrow(() -> new ModuleConfigStore(configFile, manager).load());
        assertFalse(knownModule.isEnabled());
    }

    @Test
    void validatesWholeDocumentBeforeChangingAnyModule() throws IOException {
        Path configFile = temporaryDirectory.resolve("arepa-client.json");
        Files.writeString(configFile,
                """
                {
                  "schemaVersion": 1,
                  "modules": {
                    "first": true,
                    "second": "not-a-boolean"
                  }
                }
                """);

        ModuleManager manager = new ModuleManager();
        TestModule first = new TestModule("first");
        TestModule second = new TestModule("second");
        manager.register(first);
        manager.register(second);

        assertThrows(IOException.class,
                () -> new ModuleConfigStore(configFile, manager).load());
        assertFalse(first.isEnabled());
        assertFalse(second.isEnabled());
    }

    @Test
    void rollsBackEarlierModulesWhenALifecycleHookFails() throws IOException {
        Path configFile = temporaryDirectory.resolve("arepa-client.json");
        Files.writeString(configFile,
                """
                {
                  "schemaVersion": 1,
                  "modules": {
                    "first": true,
                    "broken": true
                  }
                }
                """);

        ModuleManager manager = new ModuleManager();
        TestModule first = new TestModule("first");
        Module broken = new TestModule("broken") {
            @Override
            protected void onEnable() {
                throw new IllegalStateException("simulated hook failure");
            }
        };
        manager.register(first);
        manager.register(broken);

        assertThrows(IOException.class,
                () -> new ModuleConfigStore(configFile, manager).load());
        assertFalse(first.isEnabled(), "Earlier module must be rolled back");
        assertFalse(broken.isEnabled(), "Failing module must retain its previous state");
    }

    @Test
    void rejectsUnsupportedSchemaVersions() throws IOException {
        Path configFile = temporaryDirectory.resolve("arepa-client.json");
        Files.writeString(configFile,
                """
                {
                  "schemaVersion": 99,
                  "modules": {}
                }
                """);

        assertThrows(IOException.class,
                () -> new ModuleConfigStore(configFile, new ModuleManager()).load());
    }

    @Test
    void rejectsFractionalSchemaVersions() throws IOException {
        Path configFile = temporaryDirectory.resolve("fractional-version.json");
        Files.writeString(configFile,
                """
                {
                  "schemaVersion": 1.5,
                  "modules": {}
                }
                """);

        assertThrows(IOException.class,
                () -> new ModuleConfigStore(configFile, new ModuleManager()).load());
    }

    @Test
    void rejectsMalformedJson() throws IOException {
        Path configFile = temporaryDirectory.resolve("malformed.json");
        Files.writeString(configFile, "{ not valid json");

        assertThrows(IOException.class,
                () -> new ModuleConfigStore(configFile, new ModuleManager()).load());
    }

    @Test
    void missingFileKeepsDefaultModuleStates() throws IOException {
        ModuleManager manager = new ModuleManager();
        TestModule module = new TestModule("coordinates");
        manager.register(module);

        assertDoesNotThrow(() -> new ModuleConfigStore(
                temporaryDirectory.resolve("missing.json"), manager).load());
        assertFalse(module.isEnabled());
    }


    @Test
    void savesAndRestoresTypedSettings() throws IOException {
        Path configFile = temporaryDirectory.resolve("settings.json");
        ModuleManager source = new ModuleManager();
        ConfigurableModule sourceModule = new ConfigurableModule("hud");
        source.register(sourceModule);
        sourceModule.visible.setValue(false);
        sourceModule.scale.setValue(1.5);
        sourceModule.tint.setValue(0x80F0C020);
        sourceModule.setEnabled(true);
        new ModuleConfigStore(configFile, source).save();

        String json = Files.readString(configFile);
        assertTrue(json.contains("\\"schemaVersion\\": 2"));

        ModuleManager target = new ModuleManager();
        ConfigurableModule targetModule = new ConfigurableModule("hud");
        target.register(targetModule);
        new ModuleConfigStore(configFile, target).load();

        assertTrue(targetModule.isEnabled());
        assertFalse(targetModule.visible.getValue());
        assertEquals(1.5, targetModule.scale.getValue());
        assertEquals(0x80F0C020, targetModule.tint.getValue());
    }

    @Test
    void migratesLegacySchemaOneModuleStatesAndKeepsSettingDefaults() throws IOException {
        Path configFile = temporaryDirectory.resolve("legacy.json");
        Files.writeString(configFile, """
                {
                  "schemaVersion": 1,
                  "modules": { "hud": true }
                }
                """);
        ModuleManager manager = new ModuleManager();
        ConfigurableModule module = new ConfigurableModule("hud");
        manager.register(module);

        new ModuleConfigStore(configFile, manager).load();

        assertTrue(module.isEnabled());
        assertTrue(module.visible.getValue());
        assertEquals(1.0, module.scale.getValue());
    }

    @Test
    void rejectsInvalidSettingBeforeChangingAnyValue() throws IOException {
        Path configFile = temporaryDirectory.resolve("invalid-setting.json");
        Files.writeString(configFile, """
                {
                  "schemaVersion": 2,
                  "modules": {
                    "hud": {
                      "enabled": true,
                      "settings": { "scale": 9.0 }
                    }
                  }
                }
                """);
        ModuleManager manager = new ModuleManager();
        ConfigurableModule module = new ConfigurableModule("hud");
        manager.register(module);

        assertThrows(IOException.class, () -> new ModuleConfigStore(configFile, manager).load());
        assertFalse(module.isEnabled());
        assertEquals(1.0, module.scale.getValue());
    }

    @Test
    void rollsBackSettingsWhenModuleLifecycleFails() throws IOException {
        Path configFile = temporaryDirectory.resolve("rollback-setting.json");
        Files.writeString(configFile, """
                {
                  "schemaVersion": 2,
                  "modules": {
                    "hud": {
                      "enabled": true,
                      "settings": { "scale": 1.5 }
                    }
                  }
                }
                """);
        ModuleManager manager = new ModuleManager();
        ConfigurableModule module = new ConfigurableModule("hud") {
            @Override
            protected void onEnable() {
                throw new IllegalStateException("simulated lifecycle failure");
            }
        };
        module.scale.setValue(0.75);
        manager.register(module);

        assertThrows(IOException.class, () -> new ModuleConfigStore(configFile, manager).load());
        assertFalse(module.isEnabled());
        assertEquals(0.75, module.scale.getValue());
    }

    private static class ConfigurableModule extends Module {
        private final BooleanSetting visible;
        private final NumberSetting scale;
        private final ColorSetting tint;

        private ConfigurableModule(String id) {
            super(id, id, "Configurable test module", ModuleCategory.HUD, false);
            visible = registerSetting(new BooleanSetting("visible", "Visible", "", true));
            scale = registerSetting(new NumberSetting("scale", "Scale", "", 1.0, 0.5, 2.0, 0.25));
            tint = registerSetting(new ColorSetting("tint", "Tint", "", 0xFFFFFFFF));
        }
    }

    private static class TestModule extends Module {
        private TestModule(String id) {
            super(id, id, "Test module", ModuleCategory.HUD, false);
        }
    }
}
