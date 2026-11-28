package gmax.client.client.module;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShulkerBoxBlock;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class Xray extends Module {

    public static boolean active = false;
    public static boolean showChest = true, showEnder = true, showShulker = true;

    public Xray() { super("Xray", GLFW.GLFW_KEY_X); }

    public static boolean show(Block b) {
        if (b == Blocks.CHEST || b == Blocks.TRAPPED_CHEST) return showChest;
        if (b == Blocks.ENDER_CHEST) return showEnder;
        if (b instanceof ShulkerBoxBlock) return showShulker;
        return false;
    }

    @Override
    protected void onEnable() { active = true; if (mc.worldRenderer != null) mc.worldRenderer.reload(); }

    @Override
    protected void onDisable() { active = false; if (mc.worldRenderer != null) mc.worldRenderer.reload(); }

    @Override
    public List<Setting> getSettings() {
        return List.of(
            new Setting.Bool("Chest", () -> showChest, v -> showChest = v),
            new Setting.Bool("Ender", () -> showEnder, v -> showEnder = v),
            new Setting.Bool("Shulker", () -> showShulker, v -> showShulker = v)
        );
    }
}
