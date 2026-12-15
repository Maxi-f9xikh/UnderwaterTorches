package de.maxi.underwatertorches.selftest;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Test auf dem dedizierten Server: Becken bauen, Fackeln setzen, warten, prüfen, herunterfahren. */
final class ServerSelftest {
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

    void onServerTick(MinecraftServer server) {
        ticks++;
        if (ticks > CHECK) return;
        try {
            if (ticks == BUILD) {
                ServerWorld level = server.overworld();
                level.setChunkForced(0, 0, true); // ohne Spieler tickt das Wasser sonst nicht
                level.getChunk(0, 0);
                pool = new TorchPool(level, new BlockPos(2, 150, 2));
                pool.build();
            } else if (ticks == PLACE) {
                pool.placeAllWithoutPlayer();
                pool.startDryChannel(problems);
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
        server.halt(false);
    }
}
