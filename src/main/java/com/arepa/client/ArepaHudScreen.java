package com.arepa.client;

import com.arepa.client.module.Module;
import com.arepa.client.setting.BooleanSetting;
import com.arepa.client.setting.ColorSetting;
import com.arepa.client.setting.NumberSetting;
import com.arepa.client.setting.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Panel inicial de Arepa Client. Permite activar módulos y modificar sus
 * ajustes básicos sin pausar el juego.
 */
public final class ArepaHudScreen extends Screen {
    private static final int BUTTON_WIDTH = 260;
    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_GAP = 23;
    private static final int[] VENEZUELAN_PALETTE = {
            0xFFFFD43B, 0xFF0057B8, 0xFFEF3340, 0xFFFFFFFF
    };

    private final List<Module> displayedModules = new ArrayList<>();

    public ArepaHudScreen() {
        super(Text.literal("Arepa Client"));
    }

    @Override
    protected void init() {
        displayedModules.clear();
        displayedModules.addAll(ArepaClient.getModuleManager().getAll());

        int rowCount = displayedModules.stream()
                .mapToInt(module -> 1 + (int) module.getSettings().stream()
                        .filter(ArepaHudScreen::isEditable).count())
                .sum();
        int contentHeight = Math.max(0, rowCount * BUTTON_GAP);
        int firstButtonY = Math.max(58, (this.height - contentHeight) / 2);
        int centerX = this.width / 2;
        int currentY = firstButtonY;

        for (Module module : displayedModules) {
            addDrawableChild(ButtonWidget.builder(moduleStatus(module), button -> {
                try {
                    module.setEnabled(!module.isEnabled());
                    button.setMessage(moduleStatus(module));
                } catch (RuntimeException exception) {
                    ArepaClient.LOGGER.warn("No se pudo cambiar el estado del módulo {}.",
                            module.getId(), exception);
                    button.setMessage(Text.literal(module.getName() + ": error"));
                }
            }).dimensions(centerX - BUTTON_WIDTH / 2, currentY, BUTTON_WIDTH, BUTTON_HEIGHT).build());
            currentY += BUTTON_GAP;

            for (Setting<?> setting : module.getSettings()) {
                if (!isEditable(setting)) continue;
                addDrawableChild(ButtonWidget.builder(settingStatus(module, setting), button -> {
                    try {
                        cycleSetting(setting);
                        button.setMessage(settingStatus(module, setting));
                    } catch (RuntimeException exception) {
                        ArepaClient.LOGGER.warn("No se pudo cambiar el ajuste {}.{}.",
                                module.getId(), setting.getId(), exception);
                        button.setMessage(Text.literal(setting.getName() + ": error"));
                    }
                }).dimensions(centerX - BUTTON_WIDTH / 2, currentY, BUTTON_WIDTH, BUTTON_HEIGHT).build());
                currentY += BUTTON_GAP;
            }
        }

        addDrawableChild(ButtonWidget.builder(Text.literal("Cerrar"), button -> close())
                .dimensions(centerX - 60, this.height - 30, 120, 20)
                .build());
    }

    private static boolean isEditable(Setting<?> setting) {
        return setting instanceof BooleanSetting
                || setting instanceof NumberSetting
                || setting instanceof ColorSetting;
    }

    private static Text moduleStatus(Module module) {
        return Text.literal(module.getName() + ": "
                + (module.isEnabled() ? "Activado" : "Desactivado"));
    }

    private static Text settingStatus(Module module, Setting<?> setting) {
        String value;
        if (setting instanceof BooleanSetting booleanSetting) {
            value = booleanSetting.getValue() ? "Activado" : "Desactivado";
        } else if (setting instanceof NumberSetting numberSetting) {
            value = String.format(Locale.ROOT, "%.2f", numberSetting.getValue());
        } else if (setting instanceof ColorSetting colorSetting) {
            value = String.format(Locale.ROOT, "#%08X", colorSetting.getValue());
        } else {
            value = "No compatible";
        }
        return Text.literal("  " + module.getName() + " / "
                + setting.getName() + ": " + value);
    }

    private static void cycleSetting(Setting<?> setting) {
        if (setting instanceof BooleanSetting booleanSetting) {
            booleanSetting.setValue(!booleanSetting.getValue());
        } else if (setting instanceof NumberSetting numberSetting) {
            double current = numberSetting.getValue();
            double next = current >= numberSetting.getMaximum() - 1.0e-8
                    ? numberSetting.getMinimum()
                    : Math.min(numberSetting.getMaximum(), current + numberSetting.getStep());
            numberSetting.setValue(Math.round(next * 1.0e8) / 1.0e8);
        } else if (setting instanceof ColorSetting colorSetting) {
            int current = colorSetting.getValue();
            int nextIndex = 0;
            for (int index = 0; index < VENEZUELAN_PALETTE.length; index++) {
                if (VENEZUELAN_PALETTE[index] == current) {
                    nextIndex = (index + 1) % VENEZUELAN_PALETTE.length;
                    break;
                }
            }
            colorSetting.setValue(VENEZUELAN_PALETTE[nextIndex]);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("AREPA CLIENT"),
                this.width / 2,
                22,
                0xFFFFD43B
        );
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal("MÓDULOS Y AJUSTES"),
                this.width / 2,
                38,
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
