package de.maxi.underwatertorches.selftest;

import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;

import java.lang.reflect.Field;

/** Die wenigen Minecraft-Aufrufe des Tests, die je nach Version anders heißen (Variante 1.16.5). */
final class GameApi {
    private GameApi() {
    }

    static boolean isLoading(Minecraft mc) {
        return mc.getOverlay() != null;
    }

    static boolean isScreenOpen(Minecraft mc) {
        return mc.screen != null;
    }

    static void closeScreen(Minecraft mc) {
        mc.setScreen(null);
    }

    /** Bis 1.18 fragt Minecraft bei selbst erzeugten Welten nach "experimentellen Einstellungen": bestätigen. */
    static void confirmExperimentalWorld(Minecraft mc) throws ReflectiveOperationException {
        if (!(mc.screen instanceof ConfirmScreen)) return;
        for (Field field : ConfirmScreen.class.getDeclaredFields()) {
            if (field.getType() != BooleanConsumer.class) continue; // der Name ist im fertigen Spiel ein anderer
            field.setAccessible(true);
            ((BooleanConsumer) field.get(mc.screen)).accept(true);
        }
    }

    static void command(MinecraftServer server, String command) {
        server.getCommands().performCommand(server.createCommandSourceStack(), command);
    }

    static void useItemOn(Minecraft mc, BlockHitResult hit) {
        mc.gameMode.useItemOn(mc.player, mc.level, InteractionHand.MAIN_HAND, hit);
    }

    static void screenshot(Minecraft mc, String fileName) {
        Screenshot.grab(mc.gameDirectory, fileName, mc.getWindow().getWidth(), mc.getWindow().getHeight(),
                mc.getMainRenderTarget(), message -> {
        });
    }
}
