package com.arepa.client;

import com.arepa.client.module.ModuleManager;
import com.arepa.client.module.impl.CoordinatesHudModule;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Punto de entrada del cliente Arepa Client.
 */
public final class ArepaClient implements ClientModInitializer {
    public static final String MOD_ID = "arepa_client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final ModuleManager MODULES = new ModuleManager();

    private static KeyBinding openHudKey;
    private static KeyBinding toggleCoordinatesKey;
    private static CoordinatesHudModule coordinatesHudModule;

    @Override
    public void onInitializeClient() {
        coordinatesHudModule = new CoordinatesHudModule();
        MODULES.register(coordinatesHudModule);

        openHudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.arepa_client.open_hud",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.arepa_client.controls"
        ));
        toggleCoordinatesKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.arepa_client.toggle_coordinates",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F8,
                "category.arepa_client.controls"
        ));

        HudRenderCallback.EVENT.register((drawContext, tickCounter) ->
                coordinatesHudModule.render(drawContext));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openHudKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ArepaHudScreen());
                } else if (client.currentScreen instanceof ArepaHudScreen) {
                    client.setScreen(null);
                }
            }

            while (toggleCoordinatesKey.wasPressed()) {
                coordinatesHudModule.setEnabled(!coordinatesHudModule.isEnabled());
                LOGGER.info("HUD de coordenadas: {}",
                        coordinatesHudModule.isEnabled() ? "activado" : "desactivado");
            }
        });

        LOGGER.info("Arepa Client iniciado. Menú: Shift derecho. Coordenadas: F8.");
    }
}
