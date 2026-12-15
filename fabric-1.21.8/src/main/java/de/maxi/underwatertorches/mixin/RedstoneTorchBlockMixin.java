package de.maxi.underwatertorches.mixin;

import de.maxi.underwatertorches.TorchWater;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Stehende Redstone-Fackel. */
@Mixin(RedstoneTorchBlock.class)
public abstract class RedstoneTorchBlockMixin extends Block implements SimpleWaterloggedBlock {
    private RedstoneTorchBlockMixin(Properties properties) {
        super(properties);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void underwatertorches$dryByDefault(CallbackInfo ci) {
        this.registerDefaultState(TorchWater.dry(this.defaultBlockState()));
    }

    @Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
    private void underwatertorches$addWaterlogged(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo ci) {
        builder.add(BlockStateProperties.WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return TorchWater.placedIn(context, super.getStateForPlacement(context));
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return TorchWater.isWaterlogged(state) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
}
