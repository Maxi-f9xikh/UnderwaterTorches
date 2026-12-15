package de.maxi.underwatertorches.selftest;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;

/** Test-Mod für den automatischen Spieltest. Nur in der Entwicklungsumgebung, nie im veröffentlichten Jar. */
public class UnderwatertorchesSelftest implements ClientModInitializer, DedicatedServerModInitializer {
    private static boolean modLoaded() {
        return FabricLoader.getInstance().isModLoaded("underwatertorches");
    }

    @Override
    public void onInitializeClient() {
        if (System.getProperty("underwatertorches.selftest") == null) return;
        ClientTickEvents.END_CLIENT_TICK.register(new ClientSelftest(modLoaded())::onClientTick);
    }

    @Override
    public void onInitializeServer() {
        if (System.getProperty("underwatertorches.selftest") == null) return;
        ServerTickEvents.END_SERVER_TICK.register(new ServerSelftest(modLoaded())::onServerTick);
    }
}
