package com.arepa.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * Primera pantalla funcional de Arepa Client.
 * Se mantiene ligera para no interferir con el rendimiento en PvP.
 */
public final class ArepaHudScreen extends Screen {
    public ArepaHudScreen() {
        super(Text.literal("Arepa Client"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("AREPA CLIENT"),
                centerX,
                centerY - 35,
                0xFFFFD43B
        );
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("HUD en desarrollo"),
                centerX,
                centerY - 10,
                0xFFFFFFFF
        );
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Pulsa ESC para volver al juego"),
                centerX,
                centerY + 20,
                0xFFB8C7D9
        );

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
