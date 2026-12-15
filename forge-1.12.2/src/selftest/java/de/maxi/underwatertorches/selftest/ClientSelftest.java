package de.maxi.underwatertorches.selftest;

import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * Test im echten Spiel: Welt erstellen, Spieler ins Wasserbecken stellen und ihn jede Fackel per Rechtsklick
 * setzen lassen. Danach müssen alle Fackeln stehen und Client und Server denselben Block sehen.
 */
public class ClientSelftest {
    private static final String RESULT_FILE = "selftest-client.txt";
    private static final int TIMEOUT_TICKS = 20 * 60 * 5;
    private static final int TICKS_PER_GIVE = 20;
    private static final int TICKS_FOR_ITEM = 200;
    private static final int TICKS_AFTER_CLICK = 3;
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

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || step == Step.DONE) return;
        Minecraft mc = Minecraft.getMinecraft();
        totalTicks++;
        if (pool != null && totalTicks <= TIMEOUT_TICKS) {
            // Ab hier zählen nur Ticks, in denen auch der Server weitergekommen ist: Der PC darf langsam sein
            if (mc.currentScreen != null) mc.displayGuiScreen(null);
            long serverTime = pool.world.getTotalWorldTime();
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
        if (mc.currentScreen == null || stepTicks < 40) return;
        mc.gameSettings.pauseOnLostFocus = false; // Test läuft auch, wenn das Fenster nicht aktiv ist
        mc.gameSettings.hideGUI = true; // freie Sicht auf dem Bildschirmfoto
        String name = "selftest-" + System.currentTimeMillis();
        WorldSettings settings = new WorldSettings(new Random().nextLong(), GameType.SURVIVAL, false, false, WorldType.FLAT)
                .enableCommands();
        next(Step.WAIT_WORLD);
        mc.launchIntegratedServer(name, name, settings);
    }

    private void waitWorld(Minecraft mc) throws Exception {
        if (mc.player == null || mc.world == null || mc.getIntegratedServer() == null) {
            stepTicks = 0;
            return;
        }
        if (mc.currentScreen != null) {
            // Der Ladebildschirm geht von selbst zu. Was länger offen bleibt, ist das Pausenmenü
            if (++screenTicks % 100 == 0) mc.displayGuiScreen(null);
            stepTicks = 0;
            return;
        }
        if (stepTicks < 40) return; // Chunks laden lassen
        MinecraftServer server = mc.getIntegratedServer();
        BlockPos origin = new BlockPos(mc.player).up(30);
        onServer(server, () -> {
            pool = new TorchPool(server.getWorld(0), origin);
            pool.build();
            BlockPos stand = pool.playerPos();
            String[] commands = {
                    "time set 18000", // nachts sieht man auf dem Bild das Licht
                    "gamemode creative @p",
                    "tp @p " + (stand.getX() + 0.5) + " " + stand.getY() + " " + (stand.getZ() + 0.5) + " 0 25"
            };
            for (String command : commands) {
                server.getCommandManager().executeCommand(server, command);
            }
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
        MinecraftServer server = mc.getIntegratedServer();
        if (spotIndex >= pool.spots.size()) {
            onServer(server, pool::startDryChannel);
            next(Step.WAIT_WATER);
            return;
        }
        TorchPool.Spot spot = pool.spots.get(spotIndex);
        if (clickTick == 0 && stepTicks % TICKS_PER_GIVE == 1) {
            // Wiederholen, falls das Mausrad inzwischen einen anderen Platz der Leiste gewählt hat
            onServer(server, () -> {
                EntityPlayerMP player = server.getPlayerList().getPlayers().get(0);
                player.setHeldItem(EnumHand.MAIN_HAND, new ItemStack(spot.torch, 8));
            });
        } else if (clickTick == 0) {
            if (mc.player.getHeldItemMainhand().getItem() == Item.getItemFromBlock(spot.torch)) {
                clickTick = stepTicks;
                // Rechtsklick des Spielers: der Client schickt ihn wie im echten Spiel an den Server
                Vec3d hit = new Vec3d(
                        spot.support.getX() + 0.5 + spot.face.getXOffset() * 0.5,
                        spot.support.getY() + 0.5 + spot.face.getYOffset() * 0.5,
                        spot.support.getZ() + 0.5 + spot.face.getZOffset() * 0.5);
                mc.playerController.processRightClickBlock(mc.player, mc.world, spot.support, spot.face, hit,
                        EnumHand.MAIN_HAND);
            } else if (stepTicks > TICKS_FOR_ITEM) {
                problems.add(spot.name + " kam nicht in der Hand des Spielers an");
                nextSpot();
            }
        } else if (stepTicks >= clickTick + TICKS_AFTER_CLICK) {
            nextSpot();
        }
    }

    private void nextSpot() {
        spotIndex++;
        clickTick = 0;
        stepTicks = 0;
    }

    private void checkPool(Minecraft mc) throws Exception {
        if (stepTicks < TICKS_FOR_WATER) return;
        List<IBlockState> serverStates = new ArrayList<>();
        onServer(mc.getIntegratedServer(), () -> {
            problems.addAll(pool.check(SelftestResult.expectMod()));
            details.addAll(pool.details);
            for (TorchPool.Spot spot : pool.spots) {
                serverStates.add(pool.world.getBlockState(spot.pos));
            }
        });
        for (int i = 0; i < serverStates.size(); i++) {
            TorchPool.Spot spot = pool.spots.get(i);
            IBlockState seen = mc.world.getBlockState(spot.pos);
            if (seen != serverStates.get(i)) {
                problems.add(spot.name + ": Client sieht " + seen + " statt " + serverStates.get(i));
            }
        }
        ScreenShotHelper.saveScreenshot(mc.gameDir, "selftest.png", mc.displayWidth, mc.displayHeight, mc.getFramebuffer());
        next(Step.SCREENSHOT);
    }

    private static void onServer(MinecraftServer server, Runnable task) throws Exception {
        server.callFromMainThread(() -> {
            task.run();
            return null;
        }).get(30, TimeUnit.SECONDS);
    }

    private void next(Step nextStep) {
        step = nextStep;
        stepTicks = 0;
    }

    private void finish(Minecraft mc) {
        step = Step.DONE;
        SelftestResult.write(RESULT_FILE, modLoaded, problems, details);
        // Beim Beenden verlässt Minecraft die Welt selbst (wie beim Schließen des Fensters)
        mc.shutdown();
    }
}
