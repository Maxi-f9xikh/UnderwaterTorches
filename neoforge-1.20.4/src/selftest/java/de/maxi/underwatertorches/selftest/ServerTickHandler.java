package de.maxi.underwatertorches.selftest;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.TickEvent;

/** Reicht die Spiel-Ticks an den Test weiter. Eigene Klasse, damit der Server nie Client-Klassen lädt. */
public class ServerTickHandler {
    private final ServerSelftest test = new ServerSelftest(ModList.get().isLoaded("underwatertorches"));

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        test.onServerTick(event.getServer());
    }
}
