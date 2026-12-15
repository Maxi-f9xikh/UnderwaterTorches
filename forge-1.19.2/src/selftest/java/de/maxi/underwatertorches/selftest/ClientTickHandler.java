package de.maxi.underwatertorches.selftest;

import net.minecraft.client.Minecraft;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;

/** Reicht die Spiel-Ticks an den Test weiter. Eigene Klasse, damit der Server nie Client-Klassen lädt. */
public class ClientTickHandler {
    private final ClientSelftest test = new ClientSelftest(ModList.get().isLoaded("underwatertorches"));

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        test.onClientTick(Minecraft.getInstance());
    }
}
