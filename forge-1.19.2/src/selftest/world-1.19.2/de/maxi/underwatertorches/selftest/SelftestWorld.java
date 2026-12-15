package de.maxi.underwatertorches.selftest;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

import java.util.Random;

/** Versionsabhängig: flache Survival-Welt erstellen und betreten (Variante 1.19.2). */
final class SelftestWorld {
    private SelftestWorld() {
    }

    static void createFlat(Minecraft mc, String name) {
        LevelSettings settings = new LevelSettings(name, GameType.SURVIVAL, false, Difficulty.PEACEFUL,
                true, new GameRules(), DataPackConfig.DEFAULT);
        RegistryAccess registries = RegistryAccess.BUILTIN.get();
        WorldGenSettings generator = registries.registryOrThrow(Registry.WORLD_PRESET_REGISTRY)
                .getHolderOrThrow(WorldPresets.FLAT).value().createWorldGenSettings(new Random().nextLong(), false, false);
        mc.createWorldOpenFlows().createFreshLevel(name, settings, registries, generator);
    }
}
