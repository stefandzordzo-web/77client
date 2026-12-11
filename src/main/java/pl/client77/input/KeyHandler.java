package pl.client77.input;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import pl.client77.config.ConfigManager;
import pl.client77.gui.ClickGuiScreen;
import pl.client77.module.Module;
import pl.client77.module.ModuleManager;

import java.util.HashSet;
import java.util.Set;

/**
 * Obsługa własnych bindów (GUI + moduły). Wykrywa wciśnięcie (zbocze), działa tylko
 * w grze, gdy nie jest otwarty żaden ekran (czat, ekwipunek itd.).
 */
public final class KeyHandler {
    private static final Set<Integer> HELD = new HashSet<>();

    private KeyHandler() {}

    public static void tick(MinecraftClient client) {
        long handle = client.getWindow().getHandle();

        Set<Integer> keys = new HashSet<>();
        keys.add(ConfigManager.getGuiKey());
        for (Module m : ModuleManager.getModules()) {
            if (m.getKey() >= 0) keys.add(m.getKey());
            if (m.hasAction() && m.getActionKey() >= 0) keys.add(m.getActionKey());
        }

        Set<Integer> justPressed = new HashSet<>();
        for (int key : keys) {
            boolean down = InputUtil.isKeyPressed(handle, key);
            if (down && !HELD.contains(key)) justPressed.add(key);
            if (down) HELD.add(key); else HELD.remove(key);
        }
        HELD.retainAll(keys);

        if (client.currentScreen != null || client.player == null) return;
        // F3 + klawisz to skróty debug (np. F3+N) - nie reagujemy.
        if (InputUtil.isKeyPressed(handle, GLFW.GLFW_KEY_F3)) return;

        if (justPressed.contains(ConfigManager.getGuiKey())) {
            client.setScreen(new ClickGuiScreen());
            return;
        }

        for (Module m : ModuleManager.getModules()) {
            if (m.getKey() >= 0 && justPressed.contains(m.getKey())) {
                m.toggle();
            }
            if (m.isEnabled() && m.hasAction() && m.getActionKey() >= 0
                    && justPressed.contains(m.getActionKey())) {
                m.onAction(client);
            }
        }
    }
}
