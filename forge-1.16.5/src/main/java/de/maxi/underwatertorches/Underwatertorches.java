package de.maxi.underwatertorches;

import net.minecraftforge.fml.common.Mod;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Die eigentliche Arbeit machen die Mixins im Paket mixin. */
@Mod(Underwatertorches.MOD_ID)
public class Underwatertorches {
    public static final String MOD_ID = "underwatertorches";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    public Underwatertorches() {
        LOGGER.info("UnderwaterTorches loaded - all torches are now waterloggable!");
    }
}
