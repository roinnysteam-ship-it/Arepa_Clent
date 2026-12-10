package com.arepa.client;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Punto de entrada del cliente Arepa Client.
 */
public final class ArepaClient implements ClientModInitializer {
    public static final String MOD_ID = "arepa_client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitializeClient() {
        LOGGER.info("Arepa Client iniciado. ¡Saludos desde Venezuela!");
    }
}
