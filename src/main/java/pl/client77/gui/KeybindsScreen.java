package pl.client77.gui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.lwjgl.glfw.GLFW;
import pl.client77.config.ConfigManager;
import pl.client77.module.Module;
import pl.client77.module.ModuleManager;
import pl.client77.notification.NotificationManager;
import pl.client77.util.KeyNames;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/** Panel KEYBINDS: lista bindów, podświetlenie aktywnych modułów, zmiana klawiszy. */
public class KeybindsScreen extends Screen {
    private static final int W = 260;
    private static final int HEADER = 26;
    private static final int PAD = 8;
    private static final int ROW_H = 18;
    private static final int GAP = 2;
    private static final int KEY_W = 58;
    private static final int BTN_H = 16;

    private final Screen parent;
    private final List<Entry> entries = new ArrayList<>();
    private Entry listening;
    private int x, y, h;

    private record Entry(String label, Module module, IntSupplier getter, IntConsumer setter, boolean clearable) {}

    public KeybindsScreen(Screen parent) {
        super(Text.literal("KEYBINDS"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        entries.clear();
        listening = null;
        entries.add(new Entry("Otwieranie GUI", null, ConfigManager::getGuiKey, ConfigManager::setGuiKey, false));
        for (Module m : ModuleManager.getModules()) {
            entries.add(new Entry(m.getName(), m, m::getKey, m::setKey, true));
            if (m.hasAction()) {
                entries.add(new Entry(m.getActionName(), m, m::getActionKey, m::setActionKey, true));
            }
        }
        h = HEADER + PAD + entries.size() * (ROW_H + GAP) + 4 + 12 + BTN_H + PAD;
        x = (width - W) / 2;
        y = (height - h) / 2;
    }

    private int rowY(int i) { return y + HEADER + PAD + i * (ROW_H + GAP); }
    private int hintY() { return rowY(entries.size()) + 4; }
    private int backY() { return hintY() + 12; }
    private int keyX() { return x + W - PAD - KEY_W; }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x80000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        TextRenderer tr = textRenderer;

        ctx.fill(x - 1, y - 1, x + W + 1, y + h + 1, Theme.ACCENT_DARK);
        ctx.fill(x, y, x + W, y + h, Theme.BG);
        ctx.fill(x, y, x + W, y + HEADER, Theme.HEADER);
        ctx.fill(x, y + HEADER - 1, x + W, y + HEADER, Theme.ACCENT);
        ctx.drawText(tr, "KEYBINDS", x + PAD, y + 9, Theme.ACCENT, false);
        String act = "Aktywne: " + ModuleManager.enabledCount() + "/" + ModuleManager.getModules().size();
        ctx.drawText(tr, act, x + W - PAD - tr.getWidth(act), y + 9, Theme.TEXT_DIM, false);

        // Wykrywanie konfliktów (ten sam klawisz w kilku miejscach)
        Map<Integer, Integer> uses = new HashMap<>();
        for (Entry e : entries) {
            int k = e.getter().getAsInt();
            if (k >= 0) uses.merge(k, 1, Integer::sum);
        }

        int rx = x + PAD, rw = W - 2 * PAD;
        boolean blink = (Util.getMeasuringTimeMs() / 400) % 2 == 0;
        for (int i = 0; i < entries.size(); i++) {
            Entry e = entries.get(i);
            int ry = rowY(i);
            boolean active = e.module() == null || e.module().isEnabled();
            boolean rowHover = RenderUtil.inside(mouseX, mouseY, rx, ry, rw, ROW_H);

            RenderUtil.roundRect(ctx, rx, ry, rw, ROW_H, active && e.module() != null ? Theme.ROW_ON
                    : (rowHover ? Theme.ROW_HOVER : Theme.ROW));
            ctx.fill(rx, ry + 3, rx + 2, ry + ROW_H - 3, active ? Theme.ACCENT : Theme.OFF);
            ctx.drawText(tr, e.label(), rx + 8, ry + 5, active ? Theme.TEXT : Theme.TEXT_DIM, false);

            int key = e.getter().getAsInt();
            boolean conflict = key >= 0 && uses.getOrDefault(key, 0) > 1;
            boolean isListening = e == listening;
            boolean keyHover = RenderUtil.inside(mouseX, mouseY, keyX(), ry + 2, KEY_W, ROW_H - 4);

            int boxColor = isListening ? Theme.ACCENT : (keyHover ? 0xFF2C2638 : 0xFF221E2B);
            RenderUtil.roundRect(ctx, keyX(), ry + 2, KEY_W, ROW_H - 4, boxColor);
            if (conflict && !isListening) ctx.drawBorder(keyX(), ry + 2, KEY_W, ROW_H - 4, Theme.WARN);

            String label = isListening ? (blink ? "..." : "") : KeyNames.name(key);
            label = tr.trimToWidth(label, KEY_W - 6);
            int color = isListening ? Theme.TEXT : (conflict ? Theme.WARN : (key >= 0 ? Theme.ACCENT : Theme.TEXT_DIM));
            ctx.drawText(tr, label, keyX() + (KEY_W - tr.getWidth(label)) / 2, ry + 5, color, false);
        }

        String hint = listening != null
                ? "Naciśnij klawisz  |  ESC: anuluj  |  DEL: usuń bind"
                : "Kliknij pole klawisza, aby zmienić bind";
        ctx.getMatrices().push();
        ctx.getMatrices().translate(rx, hintY(), 0f);
        ctx.getMatrices().scale(0.75f, 0.75f, 1f);
        ctx.drawText(tr, hint, 0, 0, Theme.TEXT_DIM, false);
        ctx.getMatrices().pop();

        int by = backY();
        boolean backHover = RenderUtil.inside(mouseX, mouseY, rx, by, 70, BTN_H);
        RenderUtil.roundRect(ctx, rx, by, 70, BTN_H, backHover ? Theme.ACCENT : Theme.ACCENT_DARK);
        ctx.drawText(tr, "< Wstecz", rx + (70 - tr.getWidth("< Wstecz")) / 2, by + 4, Theme.TEXT, false);

        NotificationManager.render(ctx);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            for (int i = 0; i < entries.size(); i++) {
                if (RenderUtil.inside(mouseX, mouseY, keyX(), rowY(i) + 2, KEY_W, ROW_H - 4)) {
                    listening = entries.get(i);
                    click();
                    return true;
                }
            }
            if (RenderUtil.inside(mouseX, mouseY, x + PAD, backY(), 70, BTN_H)) {
                click();
                close();
                return true;
            }
        }
        listening = null;
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (listening != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                // anulowanie
            } else if (keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                if (listening.clearable()) listening.setter().accept(-1);
            } else if (keyCode != GLFW.GLFW_KEY_UNKNOWN) {
                listening.setter().accept(keyCode);
                NotificationManager.push("Bind: " + listening.label() + " -> " + KeyNames.name(keyCode));
            }
            listening = null;
            return true;
        }
        if (keyCode == ConfigManager.getGuiKey()) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private void click() {
        if (client != null) {
            client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.0f));
        }
    }
}
