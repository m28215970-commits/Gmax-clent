package gmax.client.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public abstract class Module {

    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    public final String name;
    public final int key;
    public boolean enabled;

    protected Module(String name, int key) {
        this.name = name;
        this.key = key;
    }

    public void toggle() {
        enabled = !enabled;
        if (enabled) onEnable(); else onDisable();
        if (mc.player != null) {
            mc.player.sendMessage(Text.literal(
                    (enabled ? "§a[+] " : "§c[-] ") + name), true);
        }
    }

    // окно крита: в воздухе, падаем, не в воде
    protected boolean isCritWindow() {
        var p = mc.player;
        return !p.isOnGround() && p.fallDistance > 0
                && p.getVelocity().y < 0 && !p.isTouchingWater();
    }

    protected void onEnable() {}
    protected void onDisable() {}
    public void onTick() {}
    public void onHud(DrawContext ctx) {}
}
