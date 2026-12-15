package de.maxi.underwatertorches;

import net.fabricmc.api.ModInitializer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Die eigentliche Arbeit machen die Mixins im Paket mixin. */
public class Underwatertorches implements ModInitializer {
    public static final String MOD_ID = "underwatertorches";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("UnderwaterTorches loaded - all torches are now waterloggable!");
    }
}
