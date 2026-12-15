package de.maxi.underwatertorches;

import de.maxi.underwatertorches.core.TorchTransformer;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

/**
 * Minecraft 1.12.2 kennt noch keine Blöcke mit Wasser darin ("waterlogged"). Die Mod sorgt hier deshalb nur dafür,
 * dass Wasser die Fackeln nicht wegspült; um die Fackel bleibt eine kleine Luftblase.
 * Das Wasser rechnet der Server, darum dürfen auch Spieler ohne die Mod mitspielen.
 */
@Mod(modid = Underwatertorches.MOD_ID, name = "UnderwaterTorches", useMetadata = true,
        acceptedMinecraftVersions = "[1.12.2]", acceptableRemoteVersions = "*")
public class Underwatertorches {
    public static final String MOD_ID = "underwatertorches";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        if (TorchTransformer.isPatched()) {
            event.getModLog().info("UnderwaterTorches loaded - water no longer washes away torches!");
        } else {
            event.getModLog().error("UnderwaterTorches could not change the water, torches will still be washed away.");
        }
    }
}
