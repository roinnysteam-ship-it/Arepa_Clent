package com.arepa.client.config;

import com.arepa.client.module.Module;
import com.arepa.client.module.ModuleManager;
import com.arepa.client.setting.BooleanSetting;
import com.arepa.client.setting.ColorSetting;
import com.arepa.client.setting.NumberSetting;
import com.arepa.client.setting.Setting;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Persiste estados y ajustes de módulos en JSON versionado. */
public final class ModuleConfigStore {
    private static final int CURRENT_SCHEMA_VERSION = 2;
    private static final int LEGACY_SCHEMA_VERSION = 1;

    private final Path file;
    private final ModuleManager moduleManager;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public ModuleConfigStore(Path file, ModuleManager moduleManager) {
        this.file = Objects.requireNonNull(file, "file");
        this.moduleManager = Objects.requireNonNull(moduleManager, "moduleManager");
    }

    /**
     * Acepta schema 1 (módulos como booleanos) y schema 2 (estado + ajustes).
     * Todo el documento se valida antes de cambiar cualquier módulo o ajuste.
     */
    public void load() throws IOException {
        if (Files.notExists(file)) return;

        JsonElement parsed;
        try {
            parsed = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8));
        } catch (JsonParseException exception) {
            throw new IOException("La configuración de Arepa Client no contiene JSON válido", exception);
        }
        if (!parsed.isJsonObject()) {
            throw new IOException("La raíz de la configuración debe ser un objeto JSON");
        }

        JsonObject root = parsed.getAsJsonObject();
        int schemaVersion = readSchemaVersion(root);
        if (schemaVersion != LEGACY_SCHEMA_VERSION && schemaVersion != CURRENT_SCHEMA_VERSION) {
            throw new IOException("Versión de configuración no compatible: " + schemaVersion);
        }

        JsonElement modulesElement = root.get("modules");
        if (modulesElement == null || !modulesElement.isJsonObject()) {
            throw new IOException("La propiedad 'modules' debe ser un objeto JSON");
        }

        Map<Module, Boolean> requestedStates = new LinkedHashMap<>();
        Map<Setting<?>, Object> requestedSettings = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : modulesElement.getAsJsonObject().entrySet()) {
            Module module = moduleManager.get(entry.getKey()).orElse(null);
            JsonElement moduleData = entry.getValue();
            if (schemaVersion == LEGACY_SCHEMA_VERSION) {
                if (!isBoolean(moduleData)) {
                    throw new IOException("El estado del módulo '" + entry.getKey() + "' debe ser booleano");
                }
                if (module != null) requestedStates.put(module, moduleData.getAsBoolean());
                continue;
            }

            if (!moduleData.isJsonObject()) {
                throw new IOException("El módulo '" + entry.getKey() + "' debe ser un objeto JSON");
            }
            JsonObject moduleObject = moduleData.getAsJsonObject();
            JsonElement enabledElement = moduleObject.get("enabled");
            if (enabledElement == null || !isBoolean(enabledElement)) {
                throw new IOException("El estado del módulo '" + entry.getKey() + "' debe ser booleano");
            }
            if (module != null) requestedStates.put(module, enabledElement.getAsBoolean());

            JsonElement settingsElement = moduleObject.get("settings");
            if (settingsElement == null) continue;
            if (!settingsElement.isJsonObject()) {
                throw new IOException("Los ajustes del módulo '" + entry.getKey() + "' deben ser un objeto JSON");
            }
            if (module == null) continue;

            JsonObject settingsObject = settingsElement.getAsJsonObject();
            for (Map.Entry<String, JsonElement> settingEntry : settingsObject.entrySet()) {
                Setting<?> setting = module.getSetting(settingEntry.getKey()).orElse(null);
                if (setting == null) continue;
                requestedSettings.put(setting, decodeSetting(setting, settingEntry.getValue(),
                        entry.getKey(), settingEntry.getKey()));
            }
        }

        Map<Module, Boolean> previousStates = new LinkedHashMap<>();
        requestedStates.keySet().forEach(module -> previousStates.put(module, module.isEnabled()));
        Map<Setting<?>, Object> previousSettings = new LinkedHashMap<>();
        requestedSettings.keySet().forEach(setting -> previousSettings.put(setting, setting.getValue()));

        try {
            requestedSettings.forEach(ModuleConfigStore::applySetting);
            requestedStates.forEach(Module::setEnabled);
        } catch (RuntimeException applyFailure) {
            List<Map.Entry<Module, Boolean>> moduleChanges =
                    new ArrayList<>(previousStates.entrySet());
            for (int index = moduleChanges.size() - 1; index >= 0; index--) {
                Map.Entry<Module, Boolean> previous = moduleChanges.get(index);
                try {
                    previous.getKey().setEnabled(previous.getValue());
                } catch (RuntimeException rollbackFailure) {
                    applyFailure.addSuppressed(rollbackFailure);
                }
            }
            List<Map.Entry<Setting<?>, Object>> settingChanges =
                    new ArrayList<>(previousSettings.entrySet());
            for (int index = settingChanges.size() - 1; index >= 0; index--) {
                Map.Entry<Setting<?>, Object> previous = settingChanges.get(index);
                try {
                    applySetting(previous.getKey(), previous.getValue());
                } catch (RuntimeException rollbackFailure) {
                    applyFailure.addSuppressed(rollbackFailure);
                }
            }
            throw new IOException(
                    "No se pudo aplicar la configuración; se intentó restaurar el estado anterior",
                    applyFailure);
        }
    }

    /** Guarda en schema 2 sin perder los ajustes registrados por cada módulo. */
    public void save() throws IOException {
        Path absoluteFile = file.toAbsolutePath();
        Path parent = absoluteFile.getParent();
        Files.createDirectories(parent);

        JsonObject root = new JsonObject();
        root.addProperty("schemaVersion", CURRENT_SCHEMA_VERSION);
        JsonObject modules = new JsonObject();
        for (Module module : moduleManager.getAll()) {
            JsonObject moduleObject = new JsonObject();
            moduleObject.addProperty("enabled", module.isEnabled());
            JsonObject settings = new JsonObject();
            for (Setting<?> setting : module.getSettings()) {
                settings.add(setting.getId(), encodeSetting(setting));
            }
            moduleObject.add("settings", settings);
            modules.add(module.getId(), moduleObject);
        }
        root.add("modules", modules);

        Path temporaryFile = Files.createTempFile(parent, "arepa-client-", ".tmp");
        try {
            Files.writeString(temporaryFile, gson.toJson(root), StandardCharsets.UTF_8);
            try {
                Files.move(temporaryFile, absoluteFile,
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile, absoluteFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    private static JsonElement encodeSetting(Setting<?> setting) throws IOException {
        Object value = setting.getValue();
        if (setting instanceof BooleanSetting && value instanceof Boolean booleanValue) {
            return new com.google.gson.JsonPrimitive(booleanValue);
        }
        if (setting instanceof NumberSetting && value instanceof Double numberValue
                && Double.isFinite(numberValue)) {
            return new com.google.gson.JsonPrimitive(numberValue);
        }
        if (setting instanceof ColorSetting && value instanceof Integer colorValue) {
            return new com.google.gson.JsonPrimitive(colorValue);
        }
        throw new IOException("Tipo de ajuste no compatible: " + setting.getId());
    }

    private static Object decodeSetting(Setting<?> setting, JsonElement value,
                                        String moduleId, String settingId) throws IOException {
        try {
            if (setting instanceof BooleanSetting && isBoolean(value)) {
                return value.getAsBoolean();
            }
            if (setting instanceof NumberSetting && value.isJsonPrimitive()
                    && value.getAsJsonPrimitive().isNumber()) {
                double number = value.getAsDouble();
                if (!Double.isFinite(number)) throw new IllegalArgumentException("Número no finito");
                return validateSettingValue(setting, number);
            }
            if (setting instanceof ColorSetting && value.isJsonPrimitive()
                    && value.getAsJsonPrimitive().isNumber()) {
                return validateSettingValue(setting, value.getAsInt());
            }
        } catch (RuntimeException exception) {
            throw new IOException("Valor inválido para el ajuste '" + moduleId + "." + settingId + "'", exception);
        }
        throw new IOException("Tipo de valor incorrecto para el ajuste '" + moduleId + "." + settingId + "'");
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static Object validateSettingValue(Setting setting, Object value) {
        return setting.validateValue(value);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void applySetting(Setting setting, Object value) {
        setting.setValue(value);
    }

    private static boolean isBoolean(JsonElement element) {
        return element != null && element.isJsonPrimitive()
                && element.getAsJsonPrimitive().isBoolean();
    }

    private static int readSchemaVersion(JsonObject root) throws IOException {
        JsonElement version = root.get("schemaVersion");
        if (version == null || !version.isJsonPrimitive()
                || !version.getAsJsonPrimitive().isNumber()) {
            throw new IOException("Falta una versión de esquema válida en la configuración");
        }
        try {
            return version.getAsBigDecimal().intValueExact();
        } catch (ArithmeticException | NumberFormatException exception) {
            throw new IOException("La versión de esquema debe ser un entero válido", exception);
        }
    }
}
