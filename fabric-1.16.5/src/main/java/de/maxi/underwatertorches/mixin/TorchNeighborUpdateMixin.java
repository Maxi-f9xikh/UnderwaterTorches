package de.maxi.underwatertorches.mixin;

import de.maxi.underwatertorches.TorchWater;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.RedstoneWallTorchBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ändert sich ein Nachbarblock, muss das Wasser in der Fackel weiterfließen können. */
@Mixin({TorchBlock.class, WallTorchBlock.class, RedstoneWallTorchBlock.class})
public abstract class TorchNeighborUpdateMixin {
    @Inject(method = "updateShape", at = @At("HEAD"))
    private void underwatertorches$flow(BlockState state, Direction direction, BlockState neighborState,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos, CallbackInfoReturnable<BlockState> cir) {
        if (TorchWater.isWaterlogged(state)) {
            level.getLiquidTicks().scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
    }
}
