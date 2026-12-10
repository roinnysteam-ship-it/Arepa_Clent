package com.arepa.client.hud;

import com.arepa.client.module.Module;
import com.arepa.client.module.ModuleCategory;
import com.arepa.client.setting.ColorSetting;
import com.arepa.client.setting.NumberSetting;

public final class FpsHudModule extends Module {
    private final NumberSetting scale;
    private final NumberSetting opacity;
    private final ColorSetting color;

    public FpsHudModule() {
        super("fps_hud", "FPS", "Muestra los fotogramas por segundo.", ModuleCategory.HUD, true);
        scale = registerSetting(new NumberSetting(
                "scale", "Tamaño", "Escala del contador FPS.", 1.0, 0.5, 2.0, 0.1));
        opacity = registerSetting(new NumberSetting(
                "opacity", "Opacidad", "Transparencia del contador FPS.", 1.0, 0.0, 1.0, 0.1));
        color = registerSetting(new ColorSetting(
                "color", "Color", "Color ARGB del contador FPS.", 0xFF0057B8));
    }

    public double getScale() {
        return scale.getValue();
    }

    public double getOpacity() {
        return opacity.getValue();
    }

    public int getColorArgb() {
        return color.getValue();
    }
}
