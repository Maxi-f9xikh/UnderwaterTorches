package de.maxi.underwatertorches.mixin;

import de.maxi.underwatertorches.TorchWater;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.IWaterLoggable;
import net.minecraft.block.RedstoneTorchBlock;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.BlockItemUseContext;
import net.minecraft.state.StateContainer;
import net.minecraft.state.properties.BlockStateProperties;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Stehende Redstone-Fackel. */
@Mixin(RedstoneTorchBlock.class)
public abstract class RedstoneTorchBlockMixin extends Block implements IWaterLoggable {
    private RedstoneTorchBlockMixin(Properties properties) {
        super(properties);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void underwatertorches$dryByDefault(CallbackInfo ci) {
        this.registerDefaultState(TorchWater.dry(this.defaultBlockState()));
    }

    @Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
    private void underwatertorches$addWaterlogged(StateContainer.Builder<Block, BlockState> builder, CallbackInfo ci) {
        builder.add(BlockStateProperties.WATERLOGGED);
    }

    @Override
    public BlockState getStateForPlacement(BlockItemUseContext context) {
        return TorchWater.placedIn(context, super.getStateForPlacement(context));
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return TorchWater.isWaterlogged(state) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }
}
