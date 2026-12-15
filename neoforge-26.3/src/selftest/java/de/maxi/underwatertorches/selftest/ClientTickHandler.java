package de.maxi.underwatertorches.selftest;

import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Reicht die Spiel-Ticks an den Test weiter. Eigene Klasse, damit der Server nie Client-Klassen lädt. */
public class ClientTickHandler {
    private final ClientSelftest test = new ClientSelftest(ModList.get().isLoaded("underwatertorches"));

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        test.onClientTick(Minecraft.getInstance());
    }
}
