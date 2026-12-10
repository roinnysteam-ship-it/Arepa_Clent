package com.arepa.client.hud;

import com.arepa.client.module.Module;
import com.arepa.client.module.ModuleCategory;

public final class CoordinatesHudModule extends Module {
    public CoordinatesHudModule() {
        super("coordinates_hud", "Coordenadas", "Muestra la posición del jugador.", ModuleCategory.HUD, true);
    }
}
