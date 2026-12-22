package de.maxi.underwatertorches.selftest;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

/** Test-Mod für den automatischen Spieltest. Nur in der Entwicklungsumgebung, nie im veröffentlichten Jar. */
@Mod(UnderwatertorchesSelftest.MOD_ID)
public class UnderwatertorchesSelftest {
    public static final String MOD_ID = "underwatertorches_selftest";

    public UnderwatertorchesSelftest() {
        if (System.getProperty("underwatertorches.selftest") == null) return;
        if (FMLEnvironment.dist == Dist.CLIENT) {
            Client.register();
        } else {
            ServerSelftest test = new ServerSelftest(modLoaded());
            TickEvent.ServerTickEvent.Post.BUS.addListener(event -> test.onServerTick(event.server()));
        }
    }

    private static boolean modLoaded() {
        return ModList.getModFileById("underwatertorches") != null;
    }

    /** Eigene Klasse, damit der Server nie Client-Klassen lädt. */
    private static final class Client {
        static void register() {
            ClientSelftest test = new ClientSelftest(modLoaded());
            TickEvent.ClientTickEvent.Post.BUS.addListener(event -> test.onClientTick(Minecraft.getInstance()));
        }
    }
}
