package pl.client77.util;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** Tylko odczyt ekwipunku + wybór slotu paska (to samo co klawisze 1-9). */
public final class InventoryUtil {
    private InventoryUtil() {}

    /** Suma przedmiotów w głównym ekwipunku (36 slotów) i drugiej ręce. */
    public static int count(PlayerEntity player, Item item) {
        PlayerInventory inv = player.getInventory();
        int total = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack s = inv.getStack(i);
            if (s.isOf(item)) total += s.getCount();
        }
        ItemStack off = player.getOffHandStack();
        if (off.isOf(item)) total += off.getCount();
        return total;
    }

    /** Pierwszy slot paska (0-8) z przedmiotem, szukając cyklicznie za slotem startAfter. */
    public static int findHotbar(PlayerEntity player, Item item, int startAfter) {
        PlayerInventory inv = player.getInventory();
        for (int k = 1; k <= 9; k++) {
            int i = Math.floorMod(startAfter + k, 9);
            if (inv.getStack(i).isOf(item)) return i;
        }
        return -1;
    }

    /** Zmiana wybranego slotu - synchronizowana z serwerem przez vanilla (jak scroll/1-9). */
    public static void select(PlayerEntity player, int slot) {
        if (slot >= 0 && slot < 9) player.getInventory().selectedSlot = slot;
    }
}
