package gmax.client.client.module;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public class TriggerBot extends Module {

    public boolean critMode = false;

    public TriggerBot() {
        super("TriggerBot", GLFW.GLFW_KEY_V);
    }

    @Override
    public void onTick() {
        if (!(mc.crosshairTarget instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof PlayerEntity p)) return;
        if (p == mc.player || !p.isAlive()) return;
        if (mc.player.getAttackCooldownProgress(0.0f) < 1.0f) return;
        if (critMode && !isCritWindow()) return; // крит-режим: бьём только на падении
        mc.interactionManager.attackEntity(mc.player, p);
        mc.player.swingHand(Hand.MAIN_HAND);
    }
    @Override
    public java.util.List<Setting> getSettings() {
        return java.util.List.of(new Setting.Bool("Crit", () -> critMode, v -> critMode = v));
    }
}
