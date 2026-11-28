package gmax.client.client.module;

import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import org.lwjgl.glfw.GLFW;

import java.util.Random;

public class KillAura extends Module {

    public double range = 3.5;
    public int maxDelay = 3;        // случайная доп. задержка в тиках
    public boolean players = true;
    private final Random random = new Random();
    private int delay;

    public KillAura() {
        super("KillAura", GLFW.GLFW_KEY_R);
    }

    @Override
    public void onTick() {
        if (delay > 0) { delay--; return; }
        if (mc.player.isUsingItem()) return;
        if (mc.player.getAttackCooldownProgress(0.0f) < 1.0f) return;

        // на земле — обычный удар; в воздухе — только если падаем (крит)
        if (!mc.player.isOnGround() && !isCritWindow()) return;

        LivingEntity target = null;
        double best = range;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity le) || e == mc.player) continue;
            if (!le.isAlive() || le instanceof ArmorStandEntity) continue;
            if (!players && le instanceof PlayerEntity) continue;
            double d = mc.player.distanceTo(le);
            if (d < best) { best = d; target = le; }
        }
        if (target == null) return;

        // случайная точка хитбокса для проверки дистанции (разброс)
        Box bb = target.getBoundingBox();
        double px = bb.minX + random.nextDouble() * (bb.maxX - bb.minX);
        double py = bb.minY + random.nextDouble() * (bb.maxY - bb.minY);
        double pz = bb.minZ + random.nextDouble() * (bb.maxZ - bb.minZ);
        double dist = Math.sqrt(mc.player.getEyePos().squaredDistanceTo(px, py, pz));
        if (dist > range) return;

        mc.interactionManager.attackEntity(mc.player, target); // без поворота камеры
        mc.player.swingHand(Hand.MAIN_HAND);
        delay = random.nextInt(maxDelay + 1);
    }
    @Override
    public java.util.List<Setting> getSettings() {
        return java.util.List.of(
            new Setting.Slider("Range", 1, 6, 0.1, () -> range, v -> range = v),
            new Setting.Slider("Delay", 0, 10, 1, () -> (double) maxDelay, v -> maxDelay = v.intValue()),
            new Setting.Bool("Players", () -> players, v -> players = v)
        );
    }
}
