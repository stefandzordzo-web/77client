package pl.client77.util;

import net.minecraft.client.util.InputUtil;

import java.util.Locale;

public final class KeyNames {
    private KeyNames() {}

    public static String name(int key) {
        if (key < 0) return "-";
        try {
            return InputUtil.Type.KEYSYM.createFromCode(key).getLocalizedText().getString().toUpperCase(Locale.ROOT);
        } catch (Exception e) {
            return "KEY " + key;
        }
    }
}
