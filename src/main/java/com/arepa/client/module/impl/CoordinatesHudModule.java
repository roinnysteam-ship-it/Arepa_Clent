package com.arepa.client.module.impl;

import com.arepa.client.module.Module;
import com.arepa.client.module.ModuleCategory;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;

/** HUD sencillo de coordenadas del jugador, sin alterar el juego. */
public final class CoordinatesHudModule extends Module {
    public CoordinatesHudModule() {
        super("coordinates", "Coordenadas", "Muestra la posición XYZ del jugador.", ModuleCategory.VISUAL, true);
    }

    public void render(DrawContext context) {
        if (!isEnabled()) return;

        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        BlockPos position = client.player.getBlockPos();
        String coordinates = "XYZ: " + position.getX() + " "
                + position.getY() + " " + position.getZ();
        context.drawTextWithShadow(client.textRenderer, coordinates, 8, 8, 0xFFFFD43B);
    }
}
