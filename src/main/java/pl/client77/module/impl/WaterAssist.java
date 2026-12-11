package pl.client77.module.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Util;
import pl.client77.gui.Theme;
import pl.client77.module.Module;
import pl.client77.notification.NotificationManager;
import pl.client77.util.InventoryUtil;

/**
 * Wskaźnik wiadra z wodą obok celownika, ostrzeżenie przy upadku z wysokości
 * i klawisz akcji wybierający slot z wiadrem. Niczego nie używa automatycznie.
 */
public class WaterAssist extends Module {
    private ItemStack icon;

    public WaterAssist() {
        super("water_assist", "Water Assist", "Water Assista",
                "Pokazuje wiadro z wodą, ostrzega przy upadku, klawisz akcji wybiera wiadro na pasku.");
    }

    @Override public boolean hasAction() { return true; }
    @Override public String getActionName() { return "Water Assist: wybierz wiadro"; }

    @Override
    public void onAction(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null) return;
        int slot = InventoryUtil.findHotbar(p, Items.WATER_BUCKET, -1);
        if (slot < 0) NotificationManager.push("Brak wiadra z wodą na pasku");
        else InventoryUtil.select(p, slot);
    }

    @Override
    public void onHud(DrawContext ctx, MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        int total = InventoryUtil.count(p, Items.WATER_BUCKET);
        if (total == 0) return;
        if (icon == null) icon = new ItemStack(Items.WATER_BUCKET);

        TextRenderer tr = mc.textRenderer;
        int slot = InventoryUtil.findHotbar(p, Items.WATER_BUCKET, -1);
        int x = ctx.getScaledWindowWidth() / 2 - 34;
        int y = ctx.getScaledWindowHeight() / 2 - 8;

        boolean falling = !p.isOnGround() && p.fallDistance > 3f
                && !p.isTouchingWater() && !p.getAbilities().flying;

        ctx.fill(x - 1, y - 1, x + 17, y + 17, 0x90101014);
        if (falling) {
            float pulse = (float) (Math.sin(Util.getMeasuringTimeMs() / 80.0) * 0.5 + 0.5);
            ctx.drawBorder(x - 2, y - 2, 20, 20, Theme.lerpColor(Theme.ACCENT_DARK, Theme.ACCENT, pulse));
        }
        ctx.drawItem(icon, x, y);

        String label = slot >= 0 ? String.valueOf(slot + 1) : "EQ";
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0f, 0f, 200f);
        ctx.drawText(tr, label, x + 17 - tr.getWidth(label), y + 9, slot >= 0 ? Theme.TEXT : Theme.TEXT_DIM, true);
        if (falling) {
            String f = String.format("%.0f bl", p.fallDistance);
            ctx.drawText(tr, f, x + 8 - tr.getWidth(f) / 2, y + 20, Theme.ACCENT, true);
        }
        ctx.getMatrices().pop();
    }
}
