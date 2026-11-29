package gmax.client.client.module;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.text.Text;

public class GmaxCommand {

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) ->
            dispatcher.register(ClientCommandManager.literal("gmax")
                .then(ClientCommandManager.literal("esp")
                    .then(ClientCommandManager.literal("color")
                        .then(ClientCommandManager.argument("hex", StringArgumentType.word())
                            .executes(ctx -> {
                                try {
                                    int c = Integer.parseInt(
                                        StringArgumentType.getString(ctx, "hex").replace("#", ""), 16);
                                    ModuleManager.esp.r = (c >> 16) & 255;
                                    ModuleManager.esp.g = (c >> 8) & 255;
                                    ModuleManager.esp.b = c & 255;
                                    ctx.getSource().sendFeedback(Text.literal("§aESP цвет обновлён"));
                                } catch (Exception e) {
                                    ctx.getSource().sendFeedback(Text.literal("§cПример: /gmax esp color ff0000"));
                                }
                                return 1;
                            }))))
                .then(ClientCommandManager.literal("triggerbot")
                    .then(ClientCommandManager.literal("crit")
                        .executes(ctx -> {
                            ModuleManager.triggerBot.critMode = !ModuleManager.triggerBot.critMode;
                            ctx.getSource().sendFeedback(Text.literal(
                                "§eTriggerBot крит: " + (ModuleManager.triggerBot.critMode ? "вкл" : "выкл")));
                            return 1;
                        })))
                .then(ClientCommandManager.literal("killaura")
                    .then(ClientCommandManager.literal("range")
                        .then(ClientCommandManager.argument("n", DoubleArgumentType.doubleArg(1, 6))
                            .executes(ctx -> {
                                ModuleManager.killAura.range = DoubleArgumentType.getDouble(ctx, "n");
                                ctx.getSource().sendFeedback(Text.literal("§aKillAura радиус обновлён"));
                                return 1;
                            })))
                    .then(ClientCommandManager.literal("delay")
                        .then(ClientCommandManager.argument("ticks", IntegerArgumentType.integer(0, 10))
                            .executes(ctx -> {
                                ModuleManager.killAura.maxDelay = IntegerArgumentType.getInteger(ctx, "ticks");
                                ctx.getSource().sendFeedback(Text.literal("§aKillAura задержка обновлена"));
                                return 1;
                            }))))
            ));
    }
}
