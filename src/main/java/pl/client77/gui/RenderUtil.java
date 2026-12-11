package pl.client77.gui;

import net.minecraft.client.gui.DrawContext;

public final class RenderUtil {
    private RenderUtil() {}

    public static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    /** Prostokąt z zaokrąglonymi (2 px) rogami - dla kolorów nieprzezroczystych. */
    public static void roundRect(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x + 2, y, x + w - 2, y + h, color);
        ctx.fill(x + 1, y + 1, x + w - 1, y + h - 1, color);
        ctx.fill(x, y + 2, x + w, y + h - 2, color);
    }

    public static void pill(DrawContext ctx, int x, int y, int w, int h, int color) {
        ctx.fill(x + 1, y, x + w - 1, y + h, color);
        ctx.fill(x, y + 1, x + w, y + h - 1, color);
    }

    /** Przełącznik ON/OFF 22x10, a = postęp animacji 0..1. */
    public static void toggleSwitch(DrawContext ctx, int x, int y, float a) {
        pill(ctx, x, y, 22, 10, Theme.lerpColor(0xFF2E2E36, Theme.ACCENT, a));
        int kx = x + 1 + Math.round(a * 12);
        pill(ctx, kx, y + 1, 8, 8, Theme.lerpColor(0xFF8E8E96, 0xFFFFFFFF, a));
    }

    /** Płynne dążenie wartości do celu (niezależne od FPS). */
    public static float approach(float current, float target, float speed, float dt) {
        float next = current + (target - current) * Math.min(1f, speed * dt);
        return Math.abs(target - next) < 0.002f ? target : next;
    }
}
