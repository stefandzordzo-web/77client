package pl.client77.notification;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Util;
import pl.client77.gui.Theme;

import java.util.ArrayList;
import java.util.List;

/** Powiadomienia w lewym górnym rogu: wjazd, 2 s widoczności łącznie, wyjazd. */
public final class NotificationManager {
    public static final long DURATION_MS = 2000L;
    private static final long IN_MS = 180L;
    private static final long OUT_MS = 220L;
    private static final int MAX = 5;

    private static final List<Notification> ACTIVE = new ArrayList<>();

    private NotificationManager() {}

    public static void push(String text) {
        ACTIVE.add(new Notification(text, Util.getMeasuringTimeMs()));
        while (ACTIVE.size() > MAX) ACTIVE.remove(0);
    }

    public static void render(DrawContext ctx) {
        long now = Util.getMeasuringTimeMs();
        ACTIVE.removeIf(n -> now - n.start() >= DURATION_MS);
        if (ACTIVE.isEmpty()) return;

        MinecraftClient mc = MinecraftClient.getInstance();
        // Nie zasłaniamy ekranu debug (F3), który zajmuje lewy górny róg.
        if (mc.getDebugHud().shouldShowDebugHud()) return;

        TextRenderer tr = mc.textRenderer;
        float y = 6f;
        for (Notification n : ACTIVE) {
            long age = now - n.start();
            float p;
            if (age < IN_MS) p = age / (float) IN_MS;
            else if (age > DURATION_MS - OUT_MS) p = (DURATION_MS - age) / (float) OUT_MS;
            else p = 1f;
            p = Math.max(0f, Math.min(1f, p));
            float e = 1f - (float) Math.pow(1f - p, 3);

            int w = 17 + tr.getWidth(n.text()) + 8;
            int h = 16;
            int x = Math.round(-w - 4 + (w + 10) * e);
            int iy = Math.round(y);

            ctx.fill(x, iy, x + w, iy + h, Theme.withAlpha(0xE0100C16, e));
            float remaining = 1f - age / (float) DURATION_MS;
            ctx.fill(x, iy + h - 1, x + Math.round(w * remaining), iy + h, Theme.withAlpha(Theme.ACCENT, e));
            ctx.fill(x + 6, iy + 5, x + 12, iy + 11, Theme.withAlpha(Theme.NOTIF_BLUE, e));
            ctx.drawText(tr, n.text(), x + 17, iy + 4, Theme.textAlpha(Theme.TEXT, e), false);

            y += (h + 3) * e;
        }
    }
}
