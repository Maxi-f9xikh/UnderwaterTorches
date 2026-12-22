package de.maxi.underwatertorches.selftest;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Test im echten Spiel: Welt erstellen, Spieler ins Wasserbecken stellen und ihn jede Fackel per Rechtsklick
 * setzen lassen. Danach müssen alle Fackeln stehen und Client und Server denselben Block sehen.
 */
final class ClientSelftest {
    private static final String RESULT_FILE = "selftest-client.txt";
    private static final int TIMEOUT_TICKS = 20 * 60 * 5;
    private static final int TICKS_PER_GIVE = 20;
    private static final int TICKS_FOR_ITEM = 200;
    private static final int TICKS_AFTER_CLICK = 3;
    private static final int TICKS_FOR_CLICK = 60;
    private static final int TICKS_FOR_WATER = 80;

    private enum Step { WAIT_MENU, WAIT_WORLD, ENTER_POOL, PLACE, WAIT_WATER, SCREENSHOT, DONE }

    private final boolean modLoaded;
    private final List<String> problems = new ArrayList<>();
    private final List<String> details = new ArrayList<>();
    private Step step = Step.WAIT_MENU;
    private int stepTicks;
    private int totalTicks;
    private TorchPool pool;
    private long lastServerTime;
    private int screenTicks;
    private int spotIndex;
    private int clickTick;

    ClientSelftest(boolean modLoaded) {
        this.modLoaded = modLoaded;
    }

    void onClientTick(Minecraft mc) {
        if (step == Step.DONE) return;
        if (totalTicks == 0) Unsichtbar.an(mc);
        totalTicks++;
        if (pool != null && totalTicks <= TIMEOUT_TICKS) {
            // Ab hier zählen nur Ticks, in denen auch der Server weitergekommen ist: Der PC darf langsam sein
            if (GameApi.isScreenOpen(mc)) GameApi.closeScreen(mc);
            long serverTime = pool.level.getGameTime();
            if (serverTime == lastServerTime) return;
            lastServerTime = serverTime;
        }
        stepTicks++;
        try {
            if (totalTicks > TIMEOUT_TICKS) {
                problems.add("Zeitüberschreitung in Schritt " + step);
                finish(mc);
            } else if (step == Step.WAIT_MENU) {
                waitMenu(mc);
            } else if (step == Step.WAIT_WORLD) {
                waitWorld(mc);
            } else if (step == Step.ENTER_POOL) {
                enterPool(mc);
            } else if (step == Step.PLACE) {
                placeTorches(mc);
            } else if (step == Step.WAIT_WATER) {
                checkPool(mc);
            } else if (stepTicks == 20) {
                finish(mc);
            }
        } catch (Throwable t) {
            t.printStackTrace();
            problems.add("Fehler in Schritt " + step + ": " + t);
            finish(mc);
        }
    }

    private void waitMenu(Minecraft mc) {
        // Warten, bis der Ladebildschirm weg ist und ein Menü offen ist
        if (GameApi.isLoading(mc) || !GameApi.isScreenOpen(mc) || stepTicks < 20) return;
        mc.options.pauseOnLostFocus = false; // Test läuft auch, wenn das Fenster nicht aktiv ist
        next(Step.WAIT_WORLD);
        SelftestWorld.createFlat(mc, "selftest-" + System.currentTimeMillis());
    }

    private void waitWorld(Minecraft mc) throws Exception {
        GameApi.confirmExperimentalWorld(mc);
        if (mc.player == null || mc.level == null || mc.getSingleplayerServer() == null) {
            stepTicks = 0;
            return;
        }
        if (GameApi.isScreenOpen(mc)) {
            // Der Ladebildschirm geht von selbst zu. Was länger offen bleibt, ist das Pausenmenü
            if (++screenTicks % 100 == 0) GameApi.closeScreen(mc);
            stepTicks = 0;
            return;
        }
        if (stepTicks < 40) return; // Chunks laden lassen
        MinecraftServer server = mc.getSingleplayerServer();
        BlockPos origin = mc.player.blockPosition().above(30);
        onServer(server, () -> {
            pool = new TorchPool(server.overworld(), origin);
            pool.build();
            BlockPos stand = pool.playerPos();
            GameApi.command(server, "time set 18000"); // nachts sieht man auf dem Bild das Licht
            GameApi.command(server, "gamemode creative @p");
            GameApi.command(server, "tp @p " + (stand.getX() + 0.5) + " " + stand.getY() + " " + (stand.getZ() + 0.5) + " 0 25");
            return null;
        });
        next(Step.ENTER_POOL);
    }

    private void enterPool(Minecraft mc) {
        if (stepTicks > 200) {
            problems.add("Spieler ist nicht im Wasserbecken angekommen");
            finish(mc);
        } else if (stepTicks >= 40 && mc.player.isInWater()) {
            next(Step.PLACE);
        }
    }

    /** Pro Fackel: Item geben, warten bis der Client es in der Hand hat, klicken, dem Server Zeit lassen. */
    private void placeTorches(Minecraft mc) throws Exception {
        MinecraftServer server = mc.getSingleplayerServer();
        if (spotIndex >= pool.spots.size()) {
            onServer(server, () -> {
                pool.startDryChannel(problems);
                return null;
            });
            next(Step.WAIT_WATER);
            return;
        }
        TorchPool.Spot spot = pool.spots.get(spotIndex);
        if (clickTick == 0 && stepTicks % TICKS_PER_GIVE == 1) {
            // Wiederholen, falls das Mausrad inzwischen einen anderen Platz der Leiste gewählt hat
            onServer(server, () -> {
                ServerPlayer player = server.getPlayerList().getPlayers().get(0);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(spot.torch, 8));
                return null;
            });
        } else if (clickTick == 0) {
            if (mc.player.getMainHandItem().getItem() == spot.torch.asItem()) {
                clickTick = stepTicks;
                // Rechtsklick des Spielers: der Client schickt ihn wie im echten Spiel an den Server
                Vec3 hit = new Vec3(
                        spot.support.getX() + 0.5 + spot.face.getStepX() * 0.5,
                        spot.support.getY() + 0.5 + spot.face.getStepY() * 0.5,
                        spot.support.getZ() + 0.5 + spot.face.getStepZ() * 0.5);
                GameApi.useItemOn(mc, new BlockHitResult(hit, spot.face, spot.support, false));
            } else if (stepTicks > TICKS_FOR_ITEM) {
                problems.add(spot.name + " kam nicht in der Hand des Spielers an");
                nextSpot();
            }
        } else if (stepTicks >= clickTick + TICKS_AFTER_CLICK) {
            // Erst weiter, wenn der Klick beim Server angekommen ist: Sonst setzt er schon die nächste Fackel aus der Hand
            boolean[] placed = new boolean[1];
            onServer(server, () -> placed[0] = TorchPool.isTorch(pool.level.getBlockState(spot.pos)));
            if (placed[0] || stepTicks >= clickTick + TICKS_FOR_CLICK) nextSpot();
        }
    }

    private void nextSpot() {
        spotIndex++;
        clickTick = 0;
        stepTicks = 0;
    }

    private void checkPool(Minecraft mc) throws Exception {
        if (stepTicks < TICKS_FOR_WATER) return;
        MinecraftServer server = mc.getSingleplayerServer();
        List<BlockState> serverStates = new ArrayList<>();
        onServer(server, () -> {
            problems.addAll(pool.check(SelftestResult.expectMod()));
            details.addAll(pool.details);
            for (TorchPool.Spot spot : pool.spots) {
                serverStates.add(pool.level.getBlockState(spot.pos));
            }
            return null;
        });
        for (int i = 0; i < serverStates.size(); i++) {
            TorchPool.Spot spot = pool.spots.get(i);
            BlockState seen = mc.level.getBlockState(spot.pos);
            if (seen != serverStates.get(i)) {
                problems.add(spot.name + ": Client sieht " + seen + " statt " + serverStates.get(i));
            }
        }
        try {
            GameApi.screenshot(mc, "selftest.png");
        } catch (Throwable t) {
            details.add("Kein Bildschirmfoto: " + t); // nur zum Anschauen, zählt nicht für das Ergebnis
        }
        next(Step.SCREENSHOT);
    }

    private interface ServerTask {
        Object run() throws Exception;
    }

    private static void onServer(MinecraftServer server, ServerTask task) throws Exception {
        Throwable[] error = new Throwable[1];
        server.submit(() -> {
            try {
                task.run();
            } catch (Throwable t) {
                error[0] = t;
            }
        }).get(30, TimeUnit.SECONDS);
        if (error[0] != null) throw new RuntimeException(error[0]);
    }

    private void next(Step nextStep) {
        step = nextStep;
        stepTicks = 0;
    }

    private void finish(Minecraft mc) {
        step = Step.DONE;
        SelftestResult.write(RESULT_FILE, modLoaded, problems, details);
        // Beim Beenden verlässt Minecraft die Welt selbst (wie beim Schließen des Fensters)
        mc.stop();
    }
}
