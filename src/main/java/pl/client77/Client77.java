package pl.client77;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.client77.config.ConfigManager;
import pl.client77.gui.ClickGuiScreen;
import pl.client77.gui.KeybindsHud;
import pl.client77.gui.KeybindsScreen;
import pl.client77.input.KeyHandler;
import pl.client77.module.Module;
import pl.client77.module.ModuleManager;
import pl.client77.module.impl.ErrorKiller;
import pl.client77.notification.NotificationManager;

public class Client77 implements ClientModInitializer {
    public static final String MOD_ID = "client77";
    public static final Logger LOGGER = LoggerFactory.getLogger("77 CLIENT");

    @Override
    public void onInitializeClient() {
        ModuleManager.init();
        ConfigManager.load();
        ErrorKiller.registerEvents();

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            KeyHandler.tick(client);
            if (client.player != null && client.world != null) {
                for (Module m : ModuleManager.getModules()) {
                    if (m.isEnabled()) m.onTick(client);
                }
            }
        });

        HudRenderCallback.EVENT.register((context, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.player == null) return;

            if (!client.options.hudHidden) {
                for (Module m : ModuleManager.getModules()) {
                    if (m.isEnabled()) m.onHud(context, client);
                }
                KeybindsHud.render(context, client);
            }

            // Ekrany 77 CLIENT rysują powiadomienia same (nad swoim oknem).
            if (!(client.currentScreen instanceof ClickGuiScreen)
                    && !(client.currentScreen instanceof KeybindsScreen)) {
                NotificationManager.render(context);
            }
        });

        LOGGER.info("77 CLIENT zaladowany ({} modulow)", ModuleManager.getModules().size());
    }
}
