package de.maxi.underwatertorches.selftest;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

/** Test-Mod für den automatischen Spieltest, nie im veröffentlichten Jar. */
@Mod(modid = UnderwatertorchesSelftest.MOD_ID, name = "UnderwaterTorches Selftest", version = "1.0.0",
        acceptableRemoteVersions = "*")
public class UnderwatertorchesSelftest {
    public static final String MOD_ID = "underwatertorches_selftest";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        if (System.getProperty("underwatertorches.selftest") == null) return;
        boolean modLoaded = Loader.isModLoaded("underwatertorches");
        if (event.getSide().isClient()) {
            MinecraftForge.EVENT_BUS.register(new ClientSelftest(modLoaded));
        } else {
            MinecraftForge.EVENT_BUS.register(new ServerSelftest(modLoaded));
        }
    }
}
