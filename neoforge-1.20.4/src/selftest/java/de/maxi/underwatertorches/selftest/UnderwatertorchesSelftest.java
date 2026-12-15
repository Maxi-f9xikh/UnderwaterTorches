package de.maxi.underwatertorches.selftest;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

/** Test-Mod für den automatischen Spieltest. Nur in der Entwicklungsumgebung, nie im veröffentlichten Jar. */
@Mod(UnderwatertorchesSelftest.MOD_ID)
public class UnderwatertorchesSelftest {
    public static final String MOD_ID = "underwatertorches_selftest";

    public UnderwatertorchesSelftest() {
        if (System.getProperty("underwatertorches.selftest") == null) return;
        if (FMLEnvironment.dist == Dist.CLIENT) {
            NeoForge.EVENT_BUS.register(new ClientTickHandler());
        } else {
            NeoForge.EVENT_BUS.register(new ServerTickHandler());
        }
    }
}
