package de.maxi.underwatertorches.mixin;

import de.maxi.underwatertorches.TorchWater;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Stehende Fackeln (normale, Seelen- und Kupferfackel). */
@Mixin(TorchBlock.class)
public abstract class TorchBlockMixin extends Block implements SimpleWaterloggedBlock {
    private TorchBlockMixin(Properties properties) {
        super(properties);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void underwatertorches$dryByDefault(CallbackInfo ci) {
        this.registerDefaultState(TorchWater.dry(this.defaultBlockState()));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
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
