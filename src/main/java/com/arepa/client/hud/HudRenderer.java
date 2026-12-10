package com.arepa.client.hud;

import com.arepa.client.ArepaClient;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/** Renderizado centralizado de los widgets HUD configurables. */
public final class HudRenderer {
    private HudRenderer() { }

    public static void register() {
        HudRenderCallback.EVENT.register(HudRenderer::render);
    }

    private static void render(DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        ArepaClient.getModuleManager().get("coordinates_hud")
                .filter(CoordinatesHudModule.class::isInstance)
                .map(CoordinatesHudModule.class::cast)
                .filter(CoordinatesHudModule::isEnabled)
                .ifPresent(module -> {
                    String coordinates = "XYZ: " + client.player.getBlockX()
                            + " " + client.player.getBlockY()
                            + " " + client.player.getBlockZ();
                    drawScaledText(context, client, coordinates, 8, 8,
                            applyOpacity(module.getColorArgb(), module.getOpacity()), module.getScale());
                });

        ArepaClient.getModuleManager().get("fps_hud")
                .filter(FpsHudModule.class::isInstance)
                .map(FpsHudModule.class::cast)
                .filter(FpsHudModule::isEnabled)
                .ifPresent(module -> drawScaledText(context, client,
                        "FPS: " + client.getCurrentFps(), 8, 20,
                        applyOpacity(module.getColorArgb(), module.getOpacity()), module.getScale()));
    }

    static int applyOpacity(int colorArgb, double opacity) {
        double clampedOpacity = Math.max(0.0, Math.min(1.0, opacity));
        int originalAlpha = (colorArgb >>> 24) & 0xFF;
        int adjustedAlpha = (int) Math.round(originalAlpha * clampedOpacity);
        return (colorArgb & 0x00FFFFFF) | (adjustedAlpha << 24);
    }

    private static void drawScaledText(DrawContext context, MinecraftClient client,
                                       String value, int x, int y, int color, double scaleValue) {
        float scale = (float) scaleValue;
        context.getMatrices().push();
        try {
            context.getMatrices().scale(scale, scale, 1.0F);
            context.drawText(client.textRenderer, Text.literal(value),
                    Math.round(x / scale), Math.round(y / scale), color, true);
        } finally {
            context.getMatrices().pop();
        }
    }
}
