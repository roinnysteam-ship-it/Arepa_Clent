package com.arepa.client.module;

import java.util.Objects;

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

    /**
     * Cambia el estado del módulo y ejecuta el callback correspondiente.
     * Si el callback falla, restaura el estado anterior para no dejar el
     * registro del módulo indicando una transición que no se completó.
     */
    public final void setEnabled(boolean enabled) {
        if (this.enabled == enabled) return;

        if (enabled) {
            this.enabled = true;
            try {
                onEnable();
            } catch (RuntimeException | Error exception) {
                this.enabled = false;
                throw exception;
            }
            return;
        }

        this.enabled = false;
        try {
            onDisable();
        } catch (RuntimeException | Error exception) {
            this.enabled = true;
            throw exception;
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
