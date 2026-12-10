package com.arepa.client.hud;

import com.arepa.client.ArepaClient;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/**
 * Renderizador inicial de widgets HUD. Los módulos solo describen su estado;
 * esta clase centraliza el dibujo para mantener separadas lógica y presentación.
 */
public final class HudRenderer {
    private HudRenderer() { }

    public static void register() {
        HudRenderCallback.EVENT.register(HudRenderer::render);
    }

    private static void render(DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;

        ArepaClient.getModuleManager().get("coordinates_hud")
                .filter(module -> module.isEnabled())
                .ifPresent(module -> {
                    String coordinates = "XYZ: " + client.player.getBlockX()
                            + " " + client.player.getBlockY()
                            + " " + client.player.getBlockZ();
                    context.drawText(client.textRenderer, Text.literal(coordinates),
                            8, 8, 0xFFFFFF, true);
                });

        ArepaClient.getModuleManager().get("fps_hud")
                .filter(module -> module.isEnabled())
                .ifPresent(module -> context.drawText(client.textRenderer,
                        Text.literal("FPS: " + client.getCurrentFps()),
                        8, 20, 0x55FFFF, true));
    }
}
