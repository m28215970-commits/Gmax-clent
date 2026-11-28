package gmax.client.client.module;

import java.util.function.Consumer;
import java.util.function.Supplier;

public abstract class Setting {

    public final String name;
    protected Setting(String name) { this.name = name; }

    public abstract String display();
    public void click(double mouseX, double rowX, double rowW, int button) {}
    public void drag(double mouseX, double rowX, double rowW) {}
    public boolean slider() { return false; }

    public static class Bool extends Setting {
        private final Supplier<Boolean> get;
        private final Consumer<Boolean> set;
        public Bool(String n, Supplier<Boolean> g, Consumer<Boolean> s) {
            super(n); get = g; set = s;
        }
        public String display() { return name + ": " + (get.get() ? "§aON" : "§cOFF"); }
        public void click(double mx, double rx, double rw, int b) { set.accept(!get.get()); }
    }

    public static class Slider extends Setting {
        public final double min, max, step;
        private final Supplier<Double> get;
        private final Consumer<Double> set;
        public Slider(String n, double min, double max, double step,
                      Supplier<Double> g, Consumer<Double> s) {
            super(n); this.min = min; this.max = max; this.step = step; get = g; set = s;
        }
        public double value() { return get.get(); }
        public boolean slider() { return true; }
        public String display() {
            double v = value();
            String val = step >= 1 ? String.valueOf((int) v) : String.format("%.1f", v);
            return name + ": §e" + val;
        }
        private void apply(double mx, double rx, double rw) {
            double ratio = Math.max(0, Math.min(1, (mx - rx) / rw));
            double v = min + ratio * (max - min);
            v = Math.round(v / step) * step;
            set.accept(Math.max(min, Math.min(max, v)));
        }
        public void click(double mx, double rx, double rw, int b) { apply(mx, rx, rw); }
        public void drag(double mx, double rx, double rw) { apply(mx, rx, rw); }
    }
    public static class Button extends Setting {
        private final java.util.function.Supplier<String> label;
        private final Runnable action;
        public Button(String n, java.util.function.Supplier<String> label, Runnable action) {
            super(n); this.label = label; this.action = action;
        }
        public String display() { return name + ": §b" + label.get(); }
        public void click(double mx, double rx, double rw, int b) { action.run(); }
    }
}
