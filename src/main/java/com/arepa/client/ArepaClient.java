package com.arepa.client;

import com.arepa.client.config.ModuleConfigStore;
import com.arepa.client.hud.CoordinatesHudModule;
import com.arepa.client.hud.FpsHudModule;
import com.arepa.client.hud.HudRenderer;
import com.arepa.client.module.ModuleManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Punto de entrada del cliente Arepa Client.
 */
public final class ArepaClient implements ClientModInitializer {
    public static final String MOD_ID = "arepa_client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final ModuleManager MODULE_MANAGER = new ModuleManager();
    private static ModuleConfigStore configStore;
    private static KeyBinding openHudKey;

    /**
     * Registro central compartido por los sistemas del cliente.
     * Los módulos se registran antes de cargar sus estados persistidos.
     */
    public static ModuleManager getModuleManager() {
        return MODULE_MANAGER;
    }

    @Override
    public void onInitializeClient() {
        MODULE_MANAGER.register(new CoordinatesHudModule());
        MODULE_MANAGER.register(new FpsHudModule());
        HudRenderer.register();

        Path configFile = FabricLoader.getInstance().getConfigDir().resolve("arepa-client.json");
        configStore = new ModuleConfigStore(configFile, MODULE_MANAGER);

        try {
            configStore.load();
        } catch (IOException | RuntimeException exception) {
            LOGGER.warn("No se pudo cargar la configuración de Arepa Client; se usarán los valores predeterminados.",
                    exception);
        }

        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> saveConfig());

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

    private static void saveConfig() {
        if (configStore == null) return;

        try {
            configStore.save();
        } catch (IOException exception) {
            LOGGER.error("No se pudo guardar la configuración de Arepa Client.", exception);
        }
    }
}
