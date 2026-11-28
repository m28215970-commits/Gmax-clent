package gmax.client.client.module;

import net.minecraft.item.Items;
import net.minecraft.screen.slot.SlotActionType;
import org.lwjgl.glfw.GLFW;

public class TotemSwap extends Module {
    
    private int cooldown;

    public TotemSwap() { super("TotemSwap", GLFW.GLFW_KEY_G); }

    @Override
    public void onTick() {
        if (cooldown-- > 0) return;
        cooldown = 10;

        if (mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING)) return;

        var inv = mc.player.getInventory();
        for (int i = 0; i < inv.main.size(); i++) {
            if (!inv.main.get(i).isOf(Items.TOTEM_OF_UNDYING)) continue;
            int slot = i < 9 ? i + 36 : i;
            mc.interactionManager.clickSlot(
                    mc.player.currentScreenHandler.syncId, slot, 40,
                    SlotActionType.SWAP, mc.player);
            return;
        }
    }
}
