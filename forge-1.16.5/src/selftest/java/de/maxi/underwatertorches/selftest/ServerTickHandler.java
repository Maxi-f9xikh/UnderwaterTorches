package de.maxi.underwatertorches.selftest;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.server.ServerLifecycleHooks;

/** Reicht die Spiel-Ticks an den Test weiter. Eigene Klasse, damit der Server nie Client-Klassen lädt. */
public class ServerTickHandler {
    private final ServerSelftest test = new ServerSelftest(ModList.get().isLoaded("underwatertorches"));

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        test.onServerTick(ServerLifecycleHooks.getCurrentServer());
    }
}
