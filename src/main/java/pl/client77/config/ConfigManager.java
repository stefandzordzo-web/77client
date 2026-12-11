package pl.client77.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;
import pl.client77.Client77;
import pl.client77.module.Module;
import pl.client77.module.ModuleManager;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Zapis/odczyt ustawień do config/77client.json. */
public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("77client.json");

    private static int guiKey = GLFW.GLFW_KEY_N;
    private static boolean keybindsHud = true;
    private static boolean loading = false;

    private ConfigManager() {}

    public static int getGuiKey() { return guiKey; }

    public static void setGuiKey(int key) {
        if (key < 0) return; // GUI musi mieć zawsze klawisz
        guiKey = key;
        save();
    }

    public static boolean isKeybindsHud() { return keybindsHud; }

    public static void setKeybindsHud(boolean value) {
        keybindsHud = value;
        save();
    }

    public static void load() {
        loading = true;
        try {
            if (Files.exists(PATH)) {
                try (Reader reader = Files.newBufferedReader(PATH, StandardCharsets.UTF_8)) {
                    Data data = GSON.fromJson(reader, Data.class);
                    if (data != null) apply(data);
                }
            }
        } catch (Exception e) {
            Client77.LOGGER.error("Nie udalo sie wczytac konfiguracji 77 CLIENT - uzywam domyslnej", e);
        } finally {
            loading = false;
        }
        save();
    }

    private static void apply(Data data) {
        guiKey = data.guiKey >= 0 ? data.guiKey : GLFW.GLFW_KEY_N;
        keybindsHud = data.keybindsHud;
        if (data.modules == null) return;
        for (Module m : ModuleManager.getModules()) {
            ModuleData md = data.modules.get(m.getId());
            if (md == null) continue;
            m.loadState(md.enabled);
            m.setKey(md.key);
            m.setActionKey(md.actionKey);
        }
    }

    public static void save() {
        if (loading) return;
        Data data = new Data();
        data.guiKey = guiKey;
        data.keybindsHud = keybindsHud;
        for (Module m : ModuleManager.getModules()) {
            ModuleData md = new ModuleData();
            md.enabled = m.isEnabled();
            md.key = m.getKey();
            md.actionKey = m.getActionKey();
            data.modules.put(m.getId(), md);
        }
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(PATH, StandardCharsets.UTF_8)) {
                GSON.toJson(data, writer);
            }
        } catch (IOException e) {
            Client77.LOGGER.error("Nie udalo sie zapisac konfiguracji 77 CLIENT", e);
        }
    }

    static class Data {
        int guiKey = GLFW.GLFW_KEY_N;
        boolean keybindsHud = true;
        Map<String, ModuleData> modules = new LinkedHashMap<>();
    }

    static class ModuleData {
        boolean enabled;
        int key = -1;
        int actionKey = -1;
    }
}
