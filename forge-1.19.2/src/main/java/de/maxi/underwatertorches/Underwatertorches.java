package de.maxi.underwatertorches;

import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Die eigentliche Arbeit machen die Mixins im Paket mixin. */
@Mod(Underwatertorches.MOD_ID)
public class Underwatertorches {
    public static final String MOD_ID = "underwatertorches";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public Underwatertorches() {
        LOGGER.info("UnderwaterTorches loaded - all torches are now waterloggable!");
    }
}
