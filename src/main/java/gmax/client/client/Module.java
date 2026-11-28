package gmax.client.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;

import java.util.List;

public abstract class Module {

    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    public final String name;
    public final int key;
    public boolean enabled;
    public KeyBinding keyBinding;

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

    protected boolean isCritWindow() {
        var p = mc.player;
        return !p.isOnGround() && p.fallDistance > 0
                && p.getVelocity().y < 0 && !p.isTouchingWater();
    }

    public List<Setting> getSettings() { return List.of(); }

    protected void onEnable() {}
    protected void onDisable() {}
    public void onTick() {}
    public void onHud(DrawContext ctx) {}
}
