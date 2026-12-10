package com.arepa.client.module;

import java.util.Objects;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.arepa.client.setting.Setting;

/**
 * Base para los módulos propios de Arepa Client.
 * No depende de Minecraft para separar la lógica de la UI y del HUD.
 */
public abstract class Module {
    private final String id;
    private final String name;
    private final String description;
    private final ModuleCategory category;
    private boolean enabled;
    private final Map<String, Setting<?>> settings = new LinkedHashMap<>();

    protected Module(String id, String name, String description,
                     ModuleCategory category, boolean enabledByDefault) {
        this.id = requireText(id, "id");
        this.name = requireText(name, "name");
        this.description = Objects.requireNonNull(description, "description");
        this.category = Objects.requireNonNull(category, "category");
        this.enabled = enabledByDefault;
    }

    public final String getId() { return id; }
    public final String getName() { return name; }
    public final String getDescription() { return description; }
    public final ModuleCategory getCategory() { return category; }
    public final boolean isEnabled() { return enabled; }

    /** Registra una opción propia del módulo; los identificadores deben ser únicos. */
    protected final <T extends Setting<?>> T registerSetting(T setting) {
        Objects.requireNonNull(setting, "setting");
        if (settings.putIfAbsent(setting.getId(), setting) != null) {
            throw new IllegalArgumentException("Ya existe un ajuste con id: " + setting.getId());
        }
        return setting;
    }

    public final List<Setting<?>> getSettings() {
        return List.copyOf(settings.values());
    }

    public final java.util.Optional<Setting<?>> getSetting(String id) {
        return java.util.Optional.ofNullable(settings.get(Objects.requireNonNull(id, "id")));
    }

    /**
     * Cambia el estado solo después de que el hook correspondiente termine.
     * Si un hook falla, el estado lógico anterior se conserva.
     */
    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;

        if (enabled) {
            onEnable();
            this.enabled = true;
        } else {
            onDisable();
            this.enabled = false;
        }
    }

    protected void onEnable() { }
    protected void onDisable() { }

    private static String requireText(String value, String fieldName) {
        Objects.requireNonNull(value, fieldName);
        if (value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " no puede estar vacío");
        }
        return value;
    }
}
