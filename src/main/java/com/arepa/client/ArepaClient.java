package com.arepa.client;

import com.arepa.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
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

    private static final ModuleManager MODULE_MANAGER = new ModuleManager();
    private static KeyBinding openHudKey;

    /**
     * Registro central compartido por los sistemas del cliente.
     * Los módulos deben registrarse durante la inicialización del cliente.
     */
    public static ModuleManager getModuleManager() {
        return MODULE_MANAGER;
    }

    @Override
    public void onInitializeClient() {
        openHudKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.arepa_client.open_hud",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "category.arepa_client.controls"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openHudKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new ArepaHudScreen());
                } else if (client.currentScreen instanceof ArepaHudScreen) {
                    client.setScreen(null);
                }
            }
        });

        LOGGER.info("Arepa Client iniciado. HUD: Shift derecho. Módulos registrados: {}",
                MODULE_MANAGER.size());
    }
}
