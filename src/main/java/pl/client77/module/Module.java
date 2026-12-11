package pl.client77.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import pl.client77.config.ConfigManager;
import pl.client77.notification.NotificationManager;

public abstract class Module {
    private final String id;
    private final String name;
    private final String genitive;
    private final String description;
    private boolean enabled;
    private int key = -1;
    private int actionKey = -1;

    /** Stan animacji przełącznika w GUI (0 = OFF, 1 = ON). */
    public float guiAnim;

    protected Module(String id, String name, String genitive, String description) {
        this.id = id;
        this.name = name;
        this.genitive = genitive;
        this.description = description;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public boolean isEnabled() { return enabled; }
    public int getKey() { return key; }
    public int getActionKey() { return actionKey; }

    public void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        if (value) onEnable(); else onDisable();
        NotificationManager.push((value ? "Włączono " : "Wyłączono ") + genitive);
        ConfigManager.save();
    }

    public void toggle() { setEnabled(!enabled); }

    /** Ustawienie stanu przy wczytywaniu konfiguracji (bez powiadomienia). */
    public void loadState(boolean value) {
        enabled = value;
        guiAnim = value ? 1f : 0f;
    }

    public void setKey(int key) {
        this.key = key;
        ConfigManager.save();
    }

    public void setActionKey(int key) {
        this.actionKey = key;
        ConfigManager.save();
    }

    /** Czy moduł ma dodatkowy klawisz akcji (np. wybór wiadra). */
    public boolean hasAction() { return false; }
    public String getActionName() { return ""; }
    public void onAction(MinecraftClient client) {}

    public void onEnable() {}
    public void onDisable() {}
    public void onTick(MinecraftClient client) {}
    public void onHud(DrawContext ctx, MinecraftClient client) {}
}
