package de.maxi.underwatertorches.selftest;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

/** Test-Mod für den automatischen Spieltest. Nur in der Entwicklungsumgebung, nie im veröffentlichten Jar. */
@Mod(UnderwatertorchesSelftest.MOD_ID)
public class UnderwatertorchesSelftest {
    public static final String MOD_ID = "underwatertorches_selftest";

    public UnderwatertorchesSelftest() {
        if (System.getProperty("underwatertorches.selftest") == null) return;
        if (FMLEnvironment.dist == Dist.CLIENT) {
            MinecraftForge.EVENT_BUS.register(new ClientTickHandler());
        } else {
            MinecraftForge.EVENT_BUS.register(new ServerTickHandler());
        }
    }
}
