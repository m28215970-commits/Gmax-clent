package gmax.client.client.module;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Near extends Module {

    public double radius = 128;

    public Near() { super("Near", GLFW.GLFW_KEY_N); }

    @Override
    public void onHud(DrawContext ctx) {
        if (!enabled || mc.world == null || mc.player == null) return;
        List<PlayerEntity> list = new ArrayList<>();
        for (PlayerEntity p : mc.world.getPlayers())
            if (p != mc.player && mc.player.distanceTo(p) <= radius) list.add(p);
        list.sort(Comparator.comparingDouble(p -> mc.player.distanceTo(p)));
        int sw = mc.getWindow().getScaledWidth(), y = 4; 
        for (PlayerEntity p : list) {
            double d = mc.player.distanceTo(p);
            String line = String.format("%s §7%.0fm §f(%.0f %.0f %.0f)",
                    p.getName().getString(), d, p.getX(), p.getY(), p.getZ());
            int w = mc.textRenderer.getWidth(line);
            ctx.drawTextWithShadow(mc.textRenderer, line, sw - 4 - w, y, 0xFFFFFF);
            y += 10;
        }
    }

    @Override
    public List<Setting> getSettings() {
        return List.of(new Setting.Slider("Radius", 16, 1000, 16, () -> radius, v -> radius = v));
    }
}
