package pl.client77.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import pl.client77.config.ConfigManager;
import pl.client77.module.Module;
import pl.client77.module.ModuleManager;
import pl.client77.util.KeyNames;

import java.util.ArrayList;
import java.util.List;

/** Panel KEYBINDS na HUD: aktywne moduły i ich klawisze, odświeżany co klatkę. */
public final class KeybindsHud {
    private KeybindsHud() {}

    public static void render(DrawContext ctx, MinecraftClient mc) {
        if (!ConfigManager.isKeybindsHud()) return;
        if (mc.getDebugHud().shouldShowDebugHud()) return;

        List<Module> active = new ArrayList<>();
        for (Module m : ModuleManager.getModules()) if (m.isEnabled()) active.add(m);
        if (active.isEmpty()) return;

        TextRenderer tr = mc.textRenderer;
        int w = 110;
        for (Module m : active) {
            w = Math.max(w, tr.getWidth(m.getName()) + tr.getWidth("[" + KeyNames.name(m.getKey()) + "]") + 22);
        }
        int rowH = 12;
        int h = 16 + active.size() * rowH + 3;
        int x = 6;
        int y = ctx.getScaledWindowHeight() / 2 - h / 2 - 10;

        ctx.fill(x, y, x + w, y + h, 0xC80E0C12);
        ctx.fill(x, y, x + w, y + 14, 0xE0170F22);
        ctx.fill(x, y + 14, x + w, y + 15, Theme.ACCENT);
        ctx.fill(x, y, x + 1, y + h, Theme.ACCENT);
        ctx.drawText(tr, "KEYBINDS", x + 6, y + 3, Theme.ACCENT, false);

        int ry = y + 18;
        for (Module m : active) {
            ctx.drawText(tr, m.getName(), x + 6, ry, Theme.TEXT, false);
            String key = "[" + KeyNames.name(m.getKey()) + "]";
            ctx.drawText(tr, key, x + w - 5 - tr.getWidth(key), ry, m.getKey() >= 0 ? Theme.ACCENT : Theme.TEXT_DIM, false);
            ry += rowH;
        }
    }
}
