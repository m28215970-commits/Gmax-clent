package gmax.client.client.module;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.lwjgl.glfw.GLFW;

public class Esp extends Module {

    public int r = 255, g = 60, b = 60;
    private WorldRenderEvents.WorldRenderCallback hook;

    public Esp() {
        super("ESP", GLFW.GLFW_KEY_Y);
    }

    @Override
    protected void onEnable() {
        hook = ctx -> {
            if (mc.world == null || ctx.consumers() == null) return;
            Vec3d cam = ctx.camera().getPos();
            ctx.matrixStack().push();
            ctx.matrixStack().translate(-cam.x, -cam.y, -cam.z);
            VertexConsumerProvider.Immediate imm =
                    (VertexConsumerProvider.Immediate) ctx.consumers();
            VertexConsumer buf = imm.getBuffer(RenderLayer.getLines());
            for (PlayerEntity p : mc.world.getPlayers()) {
                if (p == mc.player) continue;
                WorldRenderer.drawBox(ctx.matrixStack(), buf, p.getBoundingBox(),
                        r / 255f, g / 255f, b / 255f, 1f);
            }
            imm.draw();
            ctx.matrixStack().pop();
        };
        WorldRenderEvents.AFTER_TRANSLUCENT.register(hook);
    }

    @Override
    protected void onDisable() {
        if (hook != null) WorldRenderEvents.AFTER_TRANSLUCENT.unregister(hook);
    }
    @Override
    public java.util.List<Setting> getSettings() {
        return java.util.List.of(
            new Setting.Slider("Red", 0, 255, 1, () -> (double) r, v -> r = v.intValue()),
            new Setting.Slider("Green", 0, 255, 1, () -> (double) g, v -> g = v.intValue()),
            new Setting.Slider("Blue", 0, 255, 1, () -> (double) b, v -> b = v.intValue())
        );
    }
}
