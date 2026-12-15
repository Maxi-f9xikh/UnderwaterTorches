package de.maxi.underwatertorches.selftest;

import net.minecraft.client.Minecraft;
import net.minecraft.util.datafix.codec.DatapackCodec;
import net.minecraft.util.registry.DynamicRegistries;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameRules;
import net.minecraft.world.GameType;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.gen.FlatChunkGenerator;
import net.minecraft.world.gen.FlatGenerationSettings;
import net.minecraft.world.gen.settings.DimensionGeneratorSettings;

import java.util.Random;

/** Versionsabhängig: flache Survival-Welt erstellen und betreten (Variante 1.16.x). */
final class SelftestWorld {
    private SelftestWorld() {
    }

    static void createFlat(Minecraft mc, String name) {
        WorldSettings settings = new WorldSettings(name, GameType.SURVIVAL, false, Difficulty.PEACEFUL,
                true, new GameRules(), DatapackCodec.DEFAULT);
        DynamicRegistries.Impl registries = DynamicRegistries.builtin();
        FlatChunkGenerator flat = new FlatChunkGenerator(
                FlatGenerationSettings.getDefault(registries.registryOrThrow(Registry.BIOME_REGISTRY)));
        DimensionGeneratorSettings defaults = DimensionGeneratorSettings.makeDefault(
                registries.registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY),
                registries.registryOrThrow(Registry.BIOME_REGISTRY),
                registries.registryOrThrow(Registry.NOISE_GENERATOR_SETTINGS_REGISTRY));
        DimensionGeneratorSettings generator = new DimensionGeneratorSettings(new Random().nextLong(), false, false,
                DimensionGeneratorSettings.withOverworld(registries.registryOrThrow(Registry.DIMENSION_TYPE_REGISTRY),
                        defaults.dimensions(), flat));
        mc.createLevel(name, settings, registries, generator);
    }
}
