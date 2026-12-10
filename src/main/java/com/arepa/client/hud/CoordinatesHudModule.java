package com.arepa.client.hud;

import com.arepa.client.module.Module;
import com.arepa.client.module.ModuleCategory;
import com.arepa.client.setting.ColorSetting;
import com.arepa.client.setting.NumberSetting;

public final class CoordinatesHudModule extends Module {
    private final NumberSetting scale;
    private final NumberSetting opacity;
    private final ColorSetting color;

    public CoordinatesHudModule() {
        super("coordinates_hud", "Coordenadas", "Muestra la posición del jugador.", ModuleCategory.HUD, true);
        scale = registerSetting(new NumberSetting(
                "scale", "Tamaño", "Escala del texto de coordenadas.", 1.0, 0.5, 2.0, 0.1));
        opacity = registerSetting(new NumberSetting(
                "opacity", "Opacidad", "Transparencia del texto de coordenadas.", 1.0, 0.0, 1.0, 0.1));
        color = registerSetting(new ColorSetting(
                "color", "Color", "Color ARGB del texto.", 0xFFFFD43B));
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
