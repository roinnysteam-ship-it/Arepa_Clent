package com.arepa.client.setting;

/** Opción activada/desactivada. */
public final class BooleanSetting extends Setting<Boolean> {
    public BooleanSetting(String id, String name, String description, boolean defaultValue) {
        super(id, name, description, defaultValue);
    }

    @Override
    protected Boolean validate(Boolean value) {
        return value;
    }
}
