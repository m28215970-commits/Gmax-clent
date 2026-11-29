package gmax.client.client.mixin;

import gmax.client.client.module.Xray;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
public class XrayBlockMixin {

    @Inject(method = "shouldDrawSide", at = @At("HEAD"), cancellable = true)
    private void gmax$xray(BlockState state, BlockView world, BlockPos pos,
                           Direction direction, CallbackInfoReturnable<Boolean> cir) {
        if (!Xray.active) return;
        cir.setReturnValue(Xray.ORES.contains(state.getBlock()));
    }
}
