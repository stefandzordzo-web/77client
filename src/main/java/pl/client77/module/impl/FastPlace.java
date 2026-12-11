package pl.client77.module.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.HitResult;
import pl.client77.gui.Theme;
import pl.client77.module.Module;
import pl.client77.util.InventoryUtil;

/**
 * Pomoc przy stawianiu bloków w granicach vanilla: licznik bloków przy celowniku,
 * ostrzeżenie o kończących się blokach i wskaźnik, czy celujesz w blok.
 * NIE zmienia opóźnienia prawego przycisku (to byłby cheat wykrywany przez anticheaty).
 */
public class FastPlace extends Module {
    private static final int LOW = 8;

    public FastPlace() {
        super("fast_place", "Fast Place", "Fast Place",
                "Licznik bloków przy celowniku i alarm o kończących się blokach. Nie zmienia opóźnienia stawiania.");
    }

    @Override
    public void onHud(DrawContext ctx, MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        ItemStack held = p.getMainHandStack();
        if (!(held.getItem() instanceof BlockItem)) return;

        TextRenderer tr = mc.textRenderer;
        int total = InventoryUtil.count(p, held.getItem());
        boolean targeting = mc.crosshairTarget != null && mc.crosshairTarget.getType() == HitResult.Type.BLOCK;

        int cx = ctx.getScaledWindowWidth() / 2;
        int cy = ctx.getScaledWindowHeight() / 2;
        String txt = String.valueOf(total);
        int w = tr.getWidth(txt);
        int x1 = cx - w / 2 - 3;
        int x2 = cx + (w + 1) / 2 + 3;

        ctx.fill(x1, cy + 8, x2, cy + 19, 0x90101014);
        ctx.fill(x1, cy + 18, x2, cy + 19, targeting ? Theme.ACCENT : Theme.OFF);
        ctx.drawText(tr, txt, cx - w / 2, cy + 10, total <= LOW ? Theme.WARN : Theme.TEXT, false);

        if (total <= LOW) {
            String warn = "Kończą się bloki!";
            ctx.drawText(tr, warn, cx - tr.getWidth(warn) / 2, cy + 22, Theme.WARN, true);
        }
    }
}
