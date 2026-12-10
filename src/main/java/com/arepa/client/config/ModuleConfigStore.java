package com.arepa.client.config;

import com.arepa.client.module.Module;
import com.arepa.client.module.ModuleManager;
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

/**
 * Persiste el estado habilitado de los módulos en un archivo JSON versionado.
 * La clase recibe la ruta y el registro por constructor para poder probarse sin
 * iniciar Minecraft ni depender de rutas globales.
 */
public final class ModuleConfigStore {
    private static final int CURRENT_SCHEMA_VERSION = 1;

    private final Path file;
    private final ModuleManager moduleManager;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public ModuleConfigStore(Path file, ModuleManager moduleManager) {
        this.file = Objects.requireNonNull(file, "file");
        this.moduleManager = Objects.requireNonNull(moduleManager, "moduleManager");
    }

    /**
     * Valida el documento completo y aplica los estados como una operación
     * transaccional: si un hook falla, intenta restaurar todos los estados
     * anteriores antes de informar del error.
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
        if (schemaVersion != CURRENT_SCHEMA_VERSION) {
            throw new IOException("Versión de configuración no compatible: " + schemaVersion);
        }

        JsonElement modulesElement = root.get("modules");
        if (modulesElement == null || !modulesElement.isJsonObject()) {
            throw new IOException("La propiedad 'modules' debe ser un objeto JSON");
        }

        Map<String, Boolean> requestedStates = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry
                : modulesElement.getAsJsonObject().entrySet()) {
            JsonElement value = entry.getValue();
            if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isBoolean()) {
                throw new IOException("El estado del módulo '" + entry.getKey() + "' debe ser booleano");
            }
            requestedStates.put(entry.getKey(), value.getAsBoolean());
        }

        Map<Module, Boolean> previousStates = new LinkedHashMap<>();
        for (Map.Entry<String, Boolean> entry : requestedStates.entrySet()) {
            moduleManager.get(entry.getKey()).ifPresent(module ->
                    previousStates.put(module, module.isEnabled()));
        }

        List<Map.Entry<Module, Boolean>> changes = new ArrayList<>(previousStates.entrySet());
        try {
            for (Map.Entry<String, Boolean> entry : requestedStates.entrySet()) {
                moduleManager.get(entry.getKey())
                        .ifPresent(module -> module.setEnabled(entry.getValue()));
            }
        } catch (RuntimeException applyFailure) {
            for (int index = changes.size() - 1; index >= 0; index--) {
                Map.Entry<Module, Boolean> previous = changes.get(index);
                try {
                    previous.getKey().setEnabled(previous.getValue());
                } catch (RuntimeException rollbackFailure) {
                    applyFailure.addSuppressed(rollbackFailure);
                }
            }
            throw new IOException(
                    "No se pudo aplicar la configuración; se intentó restaurar el estado anterior",
                    applyFailure);
        }
    }

    /**
     * Escribe en un temporal y reemplaza el archivo final al terminar, para
     * reducir el riesgo de dejar una configuración truncada si el proceso falla.
     */
    public void save() throws IOException {
        Path absoluteFile = file.toAbsolutePath();
        Path parent = absoluteFile.getParent();
        Files.createDirectories(parent);

        JsonObject root = new JsonObject();
        root.addProperty("schemaVersion", CURRENT_SCHEMA_VERSION);

        JsonObject modules = new JsonObject();
        for (Module module : moduleManager.getAll()) {
            modules.addProperty(module.getId(), module.isEnabled());
        }
        root.add("modules", modules);

        Path temporaryFile = Files.createTempFile(parent, "arepa-client-", ".tmp");
        try {
            Files.writeString(temporaryFile, gson.toJson(root), StandardCharsets.UTF_8);
            try {
                Files.move(temporaryFile, absoluteFile,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryFile, absoluteFile, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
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
