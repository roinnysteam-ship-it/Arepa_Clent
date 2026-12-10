package com.arepa.client.setting;

/** Color ARGB de 32 bits (incluye transparencia). */
public final class ColorSetting extends Setting<Integer> {
    public ColorSetting(String id, String name, String description, int defaultArgb) {
        super(id, name, description, defaultArgb);
    }

    @Override
    protected Integer validate(Integer value) {
        return value;
    }
}
