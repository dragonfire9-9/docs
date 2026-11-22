package dev.nclient.module;

public class Setting {
    public final String name; public final boolean bool; public final double min, max, step; public double value;
    private Setting(String n, boolean b, double v, double mn, double mx, double st) { name = n; bool = b; value = v; min = mn; max = mx; step = st; }
    public static Setting bool(String n, boolean def) { return new Setting(n, true, def ? 1 : 0, 0, 1, 1); }
    public static Setting num(String n, double def, double min, double max, double step) { return new Setting(n, false, def, min, max, step); }
    public boolean b() { return value > 0.5; }
    public double d() { return value; }
    public float f() { return (float) value; }
    public int i() { return (int) Math.round(value); }
    public void set(double v) { value = Math.max(min, Math.min(max, Math.round(v / step) * step)); }
}
