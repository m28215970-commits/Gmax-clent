package gmax.client.client.mixin;

import gmax.client.client.module.Xray;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderer.class)
public class XrayBlockEntityMixin {

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void gmax$xrayBe(BlockEntity entity, float tickDelta, MatrixStack matrices,
                             VertexConsumerProvider vertexConsumers, int light, int overlay, CallbackInfo ci) {
        if (!Xray.active) return;
        if (!Xray.show(entity.getCachedState().getBlock())) ci.cancel();
    }
}
