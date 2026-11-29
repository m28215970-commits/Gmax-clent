package gmax.client.client.module;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.RotationAxis;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class TargetPlayer extends Module {

    public static PlayerEntity target;
    public double range = 64;
    public String selectedName = null; // null = авто-ближайший

    public TargetPlayer() { super("TargetPlayer", GLFW.GLFW_KEY_T); }

    @Override
    protected void onDisable() { target = null; }

    @Override
    public void onTick() {
        if (selectedName != null) {
            target = null;
            for (PlayerEntity p : mc.world.getPlayers())
                if (p != mc.player && p.getName().getString().equals(selectedName)) { target = p; break; }
        } else {
            PlayerEntity best = null; double bd = range;
            for (PlayerEntity p : mc.world.getPlayers()) {
                if (p == mc.player) continue;
                double d = mc.player.distanceTo(p);
                if (d < bd) { bd = d; best = p; }
            }
            target = best;
        }
    }

    private void cycle() {
        List<String> names = new ArrayList<>();
        for (PlayerEntity p : mc.world.getPlayers())
            if (p != mc.player) names.add(p.getName().getString());
        if (selectedName == null) {
            selectedName = names.isEmpty() ? null : names.get(0);
        } else {
            int i = names.indexOf(selectedName);
            selectedName = (i < 0 || i >= names.size() - 1) ? null : names.get(i + 1);
        }
    }

    @Override
    public void onHud(DrawContext ctx) {
        if (!enabled) return;
        int cx = mc.getWindow().getScaledWidth() / 2, cy = mc.getWindow().getScaledHeight() - 30; 
        if (target == null) {
            String s = "target: none";
            ctx.drawTextWithShadow(mc.textRenderer, s, cx - mc.textRenderer.getWidth(s) / 2, cy - 22, 0xAAAAAA);
            return;
        }
        double dx = target.getX() - mc.player.getX();
        double dz = target.getZ() - mc.player.getZ();
        double rel = Math.toDegrees(Math.atan2(dz, dx)) - 90 - mc.player.getYaw();
        String info = String.format("%s  %.0fm  (%.0f %.0f %.0f)",
                target.getName().getString(), mc.player.distanceTo(target),
                target.getX(), target.getY(), target.getZ());
        ctx.drawTextWithShadow(mc.textRenderer, info, cx - mc.textRenderer.getWidth(info) / 2, cy - 22, 0xFFFFFF);

        var m = ctx.getMatrices();
        m.push();
        m.translate(cx, cy, 0);
        m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees((float) rel));
        int c = 0xFF55FF55;
        ctx.fill(-1, -10, 1, -8, c);
        ctx.fill(-2, -8, 2, -6, c);
        ctx.fill(-3, -6, 3, -4, c);
        ctx.fill(-1, -4, 1, 6, c);
        m.pop();
    }

    @Override
    public List<Setting> getSettings() {
        return List.of(
            new Setting.Button("Target", () -> selectedName == null ? "auto" : selectedName, this::cycle),
            new Setting.Slider("Range", 8, 256, 4, () -> range, v -> range = v)
        );
    }
              }
