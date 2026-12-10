package com.arepa.client.hud;

import com.arepa.client.module.Module;
import com.arepa.client.module.ModuleCategory;

public final class FpsHudModule extends Module {
    public FpsHudModule() {
        super("fps_hud", "FPS", "Muestra los fotogramas por segundo.", ModuleCategory.HUD, true);
    }
}
