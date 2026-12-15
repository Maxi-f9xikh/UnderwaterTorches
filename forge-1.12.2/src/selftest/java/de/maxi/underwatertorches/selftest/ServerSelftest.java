package de.maxi.underwatertorches.selftest;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Test auf dem dedizierten Server: Becken bauen, Fackeln setzen, warten, prüfen, herunterfahren. */
public class ServerSelftest {
    private static final String RESULT_FILE = "selftest-server.txt";
    // Zeitpunkte in Ticks nach dem Serverstart
    private static final int BUILD = 20;
    private static final int PLACE = 60;
    private static final int CHECK = 160;

    private final boolean modLoaded;
    private final List<String> problems = new ArrayList<>();
    private TorchPool pool;
    private int ticks;

    ServerSelftest(boolean modLoaded) {
        this.modLoaded = modLoaded;
    }

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ++ticks > CHECK) return;
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        try {
            if (ticks == BUILD) {
                WorldServer world = server.getWorld(0);
                BlockPos spawn = world.getSpawnPoint(); // die Blöcke dort sind immer geladen
                pool = new TorchPool(world, new BlockPos(spawn.getX(), 150, spawn.getZ()));
                pool.build();
            } else if (ticks == PLACE) {
                pool.placeAllWithoutPlayer();
                pool.startDryChannel();
            } else if (ticks == CHECK) {
                problems.addAll(pool.check(SelftestResult.expectMod()));
                finish(server, pool.details);
            }
        } catch (Throwable t) {
            t.printStackTrace();
            problems.add("Fehler: " + t);
            ticks = CHECK;
            finish(server, Collections.<String>emptyList());
        }
    }

    private void finish(MinecraftServer server, List<String> details) {
        SelftestResult.write(RESULT_FILE, modLoaded, problems, details);
        server.initiateShutdown();
    }
}
