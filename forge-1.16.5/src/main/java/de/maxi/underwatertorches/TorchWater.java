package de.maxi.underwatertorches;

import net.minecraft.block.BlockState;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.state.properties.BlockStateProperties;

/**
 * Wasser-Logik, die alle Fackel-Mixins gemeinsam nutzen. Fackeln anderer Mods erben von den Minecraft-Fackeln,
 * haben die Eigenschaft "waterlogged" aber nicht immer. Darum wird sie überall erst geprüft.
 */
public final class TorchWater {
    private TorchWater() {
    }

    public static boolean isWaterlogged(BlockState state) {
        return state.hasProperty(BlockStateProperties.WATERLOGGED) && state.getValue(BlockStateProperties.WATERLOGGED);
    }

    /** Standard-Zustand ohne Wasser; Minecraft nimmt sonst den ersten Wert, und das ist waterlogged=true. */
    public static BlockState dry(BlockState state) {
        return state.hasProperty(BlockStateProperties.WATERLOGGED)
                ? state.setValue(BlockStateProperties.WATERLOGGED, false) : state;
    }

    /** Beim Platzieren in einer Wasserquelle bleibt das Wasser im Block. */
    public static BlockState placedIn(BlockItemUseContext context, BlockState state) {
        if (state == null || !state.hasProperty(BlockStateProperties.WATERLOGGED)) return state;
        FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
        return state.setValue(BlockStateProperties.WATERLOGGED, fluid.getType() == Fluids.WATER);
    }
}
