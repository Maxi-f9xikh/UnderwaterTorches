package de.maxi.underwatertorches;

import net.minecraft.block.BlockTorch;
import net.minecraft.block.state.IBlockState;

/** Wird vom geänderten Wasser aufgerufen, siehe TorchTransformer. */
public final class TorchWater {
    private TorchWater() {
    }

    /** Gilt auch für Redstone-Fackeln und für Fackeln anderer Mods, die davon erben. */
    public static boolean isTorch(IBlockState state) {
        return state.getBlock() instanceof BlockTorch;
    }
}
