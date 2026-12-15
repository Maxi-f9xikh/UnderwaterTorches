package de.maxi.underwatertorches.selftest;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.DataPackConfig;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;

import java.util.Random;

/** Versionsabhängig: flache Survival-Welt erstellen und betreten (Variante 1.18.2). */
final class SelftestWorld {
    private SelftestWorld() {
    }

    static void createFlat(Minecraft mc, String name) {
        LevelSettings settings = new LevelSettings(name, GameType.SURVIVAL, false, Difficulty.PEACEFUL,
                true, new GameRules(), DataPackConfig.DEFAULT);
        RegistryAccess registries = RegistryAccess.BUILTIN.get();
        FlatLevelSource flat = new FlatLevelSource(registries.registryOrThrow(Registry.STRUCTURE_SET_REGISTRY),
                FlatLevelGeneratorSettings.getDefault(registries.registryOrThrow(Registry.BIOME_REGISTRY),
                        registries.registryOrThrow(Registry.STRUCTURE_SET_REGISTRY)));
        WorldGenSettings generator = new WorldGenSettings(new Random().nextLong(), false, false,
                WorldGenSettings.withOverworld(registries.registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY),
                        WorldGenSettings.makeDefault(registries).dimensions(), flat));
        mc.createLevel(name, settings, registries, generator);
    }
}
