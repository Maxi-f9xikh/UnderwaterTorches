package de.maxi.underwatertorches.selftest;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;

/** Die wenigen Minecraft-Aufrufe des Tests, die je nach Version anders heißen (Variante 26.2). */
final class GameApi {
    private GameApi() {
    }

    static boolean isLoading(Minecraft mc) {
        return mc.gui.overlay() != null;
    }

    static boolean isScreenOpen(Minecraft mc) {
        return mc.gui.screen() != null;
    }

    static void closeScreen(Minecraft mc) {
        mc.gui.setScreen(null);
    }

    /** Nur bis 1.18 nötig, dort fragt Minecraft nach "experimentellen Einstellungen". */
    static void confirmExperimentalWorld(Minecraft mc) {
    }

    static void command(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
    }

    static void useItemOn(Minecraft mc, BlockHitResult hit) {
        mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, hit);
    }

    static void screenshot(Minecraft mc, String fileName) {
        Screenshot.grab(mc.gameDirectory, fileName, mc.gameRenderer.mainRenderTarget(), 1, message -> {
        });
    }
}
