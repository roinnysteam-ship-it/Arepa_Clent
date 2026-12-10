package com.arepa.client.setting;

import java.util.Objects;

/** Base tipada para una opción configurable de un módulo. */
public abstract class Setting<T> {
    private final String id;
    private final String name;
    private final String description;
    private final T defaultValue;
    private T value;

    protected Setting(String id, String name, String description, T defaultValue) {
        this.id = requireText(id, "id");
        this.name = requireText(name, "name");
        this.description = Objects.requireNonNull(description, "description");
        this.defaultValue = Objects.requireNonNull(defaultValue, "defaultValue");
        this.value = this.defaultValue;
    }

    public final String getId() { return id; }
    public final String getName() { return name; }
    public final String getDescription() { return description; }
    public final T getDefaultValue() { return defaultValue; }
    public final T getValue() { return value; }

    public final T validateValue(T value) {
        return validate(Objects.requireNonNull(value, "value"));
    }

    public final void setValue(T value) {
        this.value = validateValue(value);
    }

    public final void reset() {
        value = defaultValue;
    }

    protected abstract T validate(T value);

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field);
        if (value.isBlank()) throw new IllegalArgumentException(field + " no puede estar vacío");
        return value;
    }
}
