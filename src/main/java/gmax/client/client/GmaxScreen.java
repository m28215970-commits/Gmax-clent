package gmax.client.client.module;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GmaxScreen extends Screen {

    private static final int PANEL_W = 110;
    private static final int ROW_H = 12;
    private final Set<Module> expanded = new HashSet<>();
    private Module binding;
    private Setting.Slider dragging;
    private int scroll;

    public GmaxScreen() { super(Text.literal("Gmax")); }

    @Override public boolean shouldPause() { return false; }

    private static class Row {
        int type; Module module; Setting setting;
        Row(int t, Module m, Setting s) { type = t; module = m; setting = s; }
    }

    private List<Row> rows() {
        List<Row> list = new ArrayList<>();
        for (Module m : ModuleManager.MODULES) {
            list.add(new Row(0, m, null));
            if (expanded.contains(m)) {
                for (Setting s : m.getSettings()) list.add(new Row(1, m, s));
                list.add(new Row(2, m, null));
            }
        }
        return list;
    }

    private int panelX() { return width / 2 - PANEL_W / 2; }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        List<Row> rows = rows();
        int x = panelX(), y = 4;
        int total = rows.size() * ROW_H + 4;
        int panelH = Math.min(total, height - 8);
        scroll = Math.max(0, Math.min(scroll, Math.max(0, total - panelH)));

        ctx.fill(x - 1, y - 1, x + PANEL_W + 1, y + panelH + 1, 0xFF000000);
        ctx.fill(x, y, x + PANEL_W, y + panelH, 0xC0101014);

        ctx.enableScissor(x, y, x + PANEL_W, y + panelH);
        int ry = y + 2 - scroll;
        for (Row r : rows) {
            if (r.type == 0) {
                int col = r.module.enabled ? 0xFF55FF55 : 0xFFFF5555;
                ctx.drawTextWithShadow(textRenderer, r.module.name, x + 4, ry + 2, col);
                ctx.drawTextWithShadow(textRenderer,
                        expanded.contains(r.module) ? "-" : "+",
                        x + PANEL_W - 8, ry + 2, 0xFF888888);
            } else if (r.type == 1) {
                ctx.drawTextWithShadow(textRenderer, r.setting.display(), x + 8, ry + 2, 0xFFCCCCCC);
                if (r.setting.slider()) {
                    Setting.Slider s = (Setting.Slider) r.setting;
                    double ratio = (s.value() - s.min) / (s.max - s.min);
                    int bx = x + 8, bw = PANEL_W - 16;
                    ctx.fill(bx, ry + ROW_H - 2, bx + bw, ry + ROW_H - 1, 0xFF444444);
                    ctx.fill(bx, ry + ROW_H - 2, bx + (int) (bw * ratio), ry + ROW_H - 1, 0xFF55AAFF);
                }
            } else {
                String key = binding == r.module ? "§e..."
                        : r.module.keyBinding.getBoundKeyLocalizedText().getString();
                ctx.drawTextWithShadow(textRenderer, "Bind: " + key, x + 8, ry + 2, 0xFFAAAAFF);
            }
            ry += ROW_H;
        }
        ctx.disableScissor();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int x = panelX(), y = 4;
        List<Row> rows = rows();
        int panelH = Math.min(rows.size() * ROW_H + 4, height - 8);
        if (mouseX < x || mouseX > x + PANEL_W || mouseY < y || mouseY > y + panelH)
            return super.mouseClicked(mouseX, mouseY, button);
        int idx = (int) (mouseY - (y + 2) + scroll) / ROW_H;
        if (idx < 0 || idx >= rows.size()) return true;
        Row r = rows.get(idx);
        int rowX = x + 8, rowW = PANEL_W - 16;
        if (r.type == 0) {
            if (button == 0) r.module.toggle();
            else if (button == 1) {
                if (!expanded.add(r.module)) expanded.remove(r.module);
            }
        } else if (r.type == 1) {
            r.setting.click(mouseX, rowX, rowW, button);
            if (r.setting.slider() && button == 0) dragging = (Setting.Slider) r.setting;
        } else {
            binding = r.module;
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (dragging != null && button == 0) {
            dragging.drag(mouseX, panelX() + 8, PANEL_W - 16);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        dragging = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double h, double v) {
        scroll = Math.max(0, scroll - (int) (v * ROW_H));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (binding != null) {
            if (keyCode != 256) { // ESC = отмена
                binding.keyBinding.setBoundKey(InputUtil.Type.KEYSYM.createFromCode(keyCode));
                KeyBinding.updateKeysByCode();
            }
            binding = null;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
          }
