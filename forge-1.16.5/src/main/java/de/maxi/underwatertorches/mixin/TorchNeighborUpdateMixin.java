package de.maxi.underwatertorches.mixin;

import de.maxi.underwatertorches.TorchWater;
import net.minecraft.block.BlockState;
import net.minecraft.block.RedstoneWallTorchBlock;
import net.minecraft.block.TorchBlock;
import net.minecraft.block.WallTorchBlock;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ändert sich ein Nachbarblock, muss das Wasser in der Fackel weiterfließen können. */
@Mixin({TorchBlock.class, WallTorchBlock.class, RedstoneWallTorchBlock.class})
public abstract class TorchNeighborUpdateMixin {
    @Inject(method = "updateShape", at = @At("HEAD"))
    private void underwatertorches$flow(BlockState state, Direction direction, BlockState neighborState,
            IWorld level, BlockPos pos, BlockPos neighborPos, CallbackInfoReturnable<BlockState> cir) {
        if (TorchWater.isWaterlogged(state)) {
            level.getLiquidTicks().scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
    }
}
