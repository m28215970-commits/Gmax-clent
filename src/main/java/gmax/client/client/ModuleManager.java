package gmax.client.client.module;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class ModuleManager {

    public static final List<Module> MODULES = new ArrayList<>();
    private static final List<KeyBinding> BINDS = new ArrayList<>();
    private static KeyBinding openGui;

    public static Esp esp;
    public static Xray xray;
    public static TargetPlayer target;
    public static Near near;
    public static KillAura killAura;
    public static TriggerBot triggerBot;
    public static TotemSwap totemSwap;
    public static NightVision nightVision;

    public static void init() {
        esp = new Esp(); xray = new Xray(); target = new TargetPlayer();
        near = new Near(); killAura = new KillAura(); triggerBot = new TriggerBot();
        totemSwap = new TotemSwap(); nightVision = new NightVision();
        add(esp); add(xray); add(target); add(near);
        add(killAura); add(triggerBot); add(totemSwap); add(nightVision);

        openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.gmax.gui", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.gmax"));

        GmaxCommand.register();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openGui.wasPressed()) client.setScreen(new GmaxScreen());
            for (int i = 0; i < MODULES.size(); i++) {
                Module m = MODULES.get(i);
                while (BINDS.get(i).wasPressed()) m.toggle();
                if (m.enabled && client.player != null && client.world != null) m.onTick();
            }
        });

        HudRenderCallback.EVENT.register((ctx, tick) -> {
            int y = 4;
            for (Module m : MODULES) {
                if (m.enabled) {
                    ctx.drawTextWithShadow(MinecraftClient.getInstance().textRenderer,
                            m.name, 4, y, 0x55FF55);
                    y += 10;
                }
                m.onHud(ctx);
            }
        });
    }

    private static void add(Module m) {
        MODULES.add(m);
        KeyBinding kb = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.gmax." + m.name.toLowerCase(), InputUtil.Type.KEYSYM, m.key, "category.gmax"));
        m.keyBinding = kb;
        BINDS.add(kb);
    }
}
