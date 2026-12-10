package com.arepa.client;

import com.arepa.client.module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla inicial interactiva de Arepa Client.
 * Permite consultar y alternar los módulos registrados sin pausar el juego.
 */
public final class ArepaHudScreen extends Screen {
    private static final int BUTTON_WIDTH = 220;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_GAP = 26;

    private final List<Module> displayedModules = new ArrayList<>();

    public ArepaHudScreen() {
        super(Text.literal("Arepa Client"));
    }

    @Override
    protected void init() {
        displayedModules.clear();
        displayedModules.addAll(ArepaClient.getModuleManager().getAll());

        int centerX = this.width / 2;
        int firstButtonY = Math.max(54, this.height / 2 - displayedModules.size() * BUTTON_GAP / 2);

        for (int index = 0; index < displayedModules.size(); index++) {
            Module module = displayedModules.get(index);
            int buttonY = firstButtonY + index * BUTTON_GAP;
            addDrawableChild(ButtonWidget.builder(moduleStatus(module), button -> {
                try {
                    module.setEnabled(!module.isEnabled());
                    button.setMessage(moduleStatus(module));
                } catch (RuntimeException exception) {
                    ArepaClient.LOGGER.warn("No se pudo cambiar el estado del módulo {}.",
                            module.getId(), exception);
                    button.setMessage(Text.literal(module.getName() + ": error"));
                }
            }).dimensions(centerX - BUTTON_WIDTH / 2, buttonY, BUTTON_WIDTH, BUTTON_HEIGHT).build());
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Cerrar"), button -> close())
                .dimensions(centerX - 60, this.height - 34, 120, 20)
                .build());
    }

    private static Text moduleStatus(Module module) {
        return Text.literal(module.getName() + ": " + (module.isEnabled() ? "Activado" : "Desactivado"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("AREPA CLIENT"),
                this.width / 2,
                24,
                0xFFFFD43B
        );
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("MÓDULOS"),
                this.width / 2,
                40,
                0xFFFFFFFF
        );

        if (displayedModules.isEmpty()) {
            context.drawCenteredTextWithShadow(
                    this.textRenderer,
                    Text.literal("Todavía no hay módulos registrados."),
                    this.width / 2,
                    this.height / 2,
                    0xFFB8C7D9
            );
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
