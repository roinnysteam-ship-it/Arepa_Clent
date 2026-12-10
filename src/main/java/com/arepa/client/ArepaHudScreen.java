package com.arepa.client;

import com.arepa.client.module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * Pantalla inicial de Arepa Client con el estado de los módulos registrados.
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
        Module coordinates = ArepaClient.MODULES.get("coordinates").orElse(null);
        String coordinatesStatus = coordinates == null
                ? "No registrado"
                : coordinates.isEnabled() ? "ACTIVADO" : "DESACTIVADO";

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("AREPA CLIENT"),
                centerX,
                centerY - 48,
                0xFFFFD43B
        );
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Módulos registrados: " + ArepaClient.MODULES.size()),
                centerX,
                centerY - 20,
                0xFFFFFFFF
        );
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("Coordenadas: " + coordinatesStatus),
                centerX,
                centerY,
                0xFF55D6FF
        );
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("F8: activar/desactivar coordenadas"),
                centerX,
                centerY + 24,
                0xFFFFD43B
        );
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("ESC o Shift derecho para volver al juego"),
                centerX,
                centerY + 48,
                0xFFB8C7D9
        );

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
