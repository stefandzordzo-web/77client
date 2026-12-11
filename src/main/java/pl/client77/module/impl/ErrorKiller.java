package pl.client77.module.impl;

import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.toast.RecipeToast;
import net.minecraft.client.toast.Toast;
import net.minecraft.client.toast.TutorialToast;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import pl.client77.module.Module;

import java.util.HashMap;
import java.util.Map;

/**
 * Ukrywa POWTÓRZENIA tego samego komunikatu systemowego w oknie 3 s oraz toasty
 * receptur i samouczka. Pierwsze wystąpienie każdego komunikatu (w tym ostrzeżeń)
 * zawsze jest pokazywane. Toasty systemowe i osiągnięć nie są ruszane.
 */
public class ErrorKiller extends Module {
    public static final ErrorKiller INSTANCE = new ErrorKiller();
    private static final long WINDOW_MS = 3000L;

    private final Map<String, Long> lastShown = new HashMap<>();

    private ErrorKiller() {
        super("error_killer", "Error Killer", "Error Killera",
                "Ukrywa powtórzenia komunikatów systemowych (3 s) i toasty receptur/samouczka. Ostrzeżenia zawsze raz.");
    }

    public static void registerEvents() {
        ClientReceiveMessageEvents.ALLOW_GAME.register(INSTANCE::allowGameMessage);
    }

    private boolean allowGameMessage(Text message, boolean overlay) {
        if (!isEnabled() || overlay) return true;
        String key = message.getString();
        if (key.isBlank()) return true;

        long now = Util.getMeasuringTimeMs();
        Long last = lastShown.get(key);
        if (last != null && now - last < WINDOW_MS) return false;

        if (lastShown.size() > 256) lastShown.entrySet().removeIf(e -> now - e.getValue() > WINDOW_MS);
        lastShown.put(key, now);
        return true;
    }

    public boolean shouldBlockToast(Toast toast) {
        return isEnabled() && (toast instanceof RecipeToast || toast instanceof TutorialToast);
    }

    @Override
    public void onDisable() {
        lastShown.clear();
    }
}
