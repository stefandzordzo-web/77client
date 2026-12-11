package pl.client77.module.impl;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import pl.client77.gui.Theme;
import pl.client77.module.Module;
import pl.client77.notification.NotificationManager;
import pl.client77.util.InventoryUtil;

/**
 * Wskaźnik pajęczyn obok celownika (liczba + slot) i klawisz akcji przełączający
 * cyklicznie sloty paska z pajęczynami. Niczego nie stawia automatycznie.
 */
public class CobwebAssist extends Module {
    private ItemStack icon;

    public CobwebAssist() {
        super("cobweb_assist", "Cobweb Assist", "Cobweb Assista",
                "Pokazuje liczbę pajęczyn, klawisz akcji przełącza po slotach z pajęczynami.");
    }

    @Override public boolean hasAction() { return true; }
    @Override public String getActionName() { return "Cobweb Assist: następny slot"; }

    @Override
    public void onAction(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null) return;
        int slot = InventoryUtil.findHotbar(p, Items.COBWEB, p.getInventory().selectedSlot);
        if (slot < 0) NotificationManager.push("Brak pajęczyn na pasku");
        else InventoryUtil.select(p, slot);
    }

    @Override
    public void onHud(DrawContext ctx, MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) return;
        int total = InventoryUtil.count(p, Items.COBWEB);
        if (total == 0) return;
        if (icon == null) icon = new ItemStack(Items.COBWEB);

        TextRenderer tr = mc.textRenderer;
        int slot = InventoryUtil.findHotbar(p, Items.COBWEB, -1);
        boolean holding = p.getMainHandStack().isOf(Items.COBWEB);
        int x = ctx.getScaledWindowWidth() / 2 + 18;
        int y = ctx.getScaledWindowHeight() / 2 - 8;

        ctx.fill(x - 1, y - 1, x + 17, y + 17, 0x90101014);
        if (holding) ctx.drawBorder(x - 2, y - 2, 20, 20, Theme.ACCENT);
        ctx.drawItem(icon, x, y);

        String count = String.valueOf(total);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0f, 0f, 200f);
        ctx.drawText(tr, count, x + 17 - tr.getWidth(count), y + 9, Theme.TEXT, true);
        String s = slot >= 0 ? "slot " + (slot + 1) : "w EQ";
        ctx.drawText(tr, s, x + 20, y + 4, slot >= 0 ? Theme.TEXT_DIM : Theme.WARN, true);
        ctx.getMatrices().pop();
    }
}
