package pl.client77.gui;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import pl.client77.config.ConfigManager;
import pl.client77.module.Module;
import pl.client77.module.ModuleManager;
import pl.client77.notification.NotificationManager;
import pl.client77.util.KeyNames;

import java.util.List;

/** Główne okno 77 CLIENT: moduły jako przełączniki ON/OFF. */
public class ClickGuiScreen extends Screen {
    private static final int W = 240;
    private static final int HEADER = 26;
    private static final int PAD = 8;
    private static final int ROW_H = 22;
    private static final int GAP = 3;
    private static final int BTN_H = 18;
    private static final int FOOTER_H = 20;

    private int x, y, h;
    private long openTime;
    private long lastFrame;
    private float hudAnim;

    public ClickGuiScreen() {
        super(Text.literal("77 CLIENT"));
    }

    @Override
    protected void init() {
        int n = ModuleManager.getModules().size();
        h = HEADER + PAD + n * (ROW_H + GAP) + 6 + ROW_H + GAP + BTN_H + 6 + FOOTER_H;
        x = (width - W) / 2;
        y = (height - h) / 2;
        if (openTime == 0L) {
            openTime = Util.getMeasuringTimeMs();
            hudAnim = ConfigManager.isKeybindsHud() ? 1f : 0f;
        }
        lastFrame = System.nanoTime();
    }

    private int rowY(int i) { return y + HEADER + PAD + i * (ROW_H + GAP); }
    private int hudRowY() { return rowY(ModuleManager.getModules().size()) + 6; }
    private int buttonY() { return hudRowY() + ROW_H + GAP; }
    private int footerY() { return buttonY() + BTN_H + 6; }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x80000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);

        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastFrame) / 1_000_000_000f);
        lastFrame = now;
        float open = Math.min(1f, (Util.getMeasuringTimeMs() - openTime) / 160f);
        float ease = 1f - (float) Math.pow(1f - open, 3);

        TextRenderer tr = textRenderer;
        MatrixStack ms = ctx.getMatrices();
        ms.push();
        float s = 0.9f + 0.1f * ease;
        float cx = x + W / 2f, cy = y + h / 2f;
        ms.translate(cx, cy, 0f);
        ms.scale(s, s, 1f);
        ms.translate(-cx, -cy, 0f);

        // Okno
        ctx.fill(x - 1, y - 1, x + W + 1, y + h + 1, Theme.ACCENT_DARK);
        ctx.fill(x, y, x + W, y + h, Theme.BG);
        ctx.fill(x, y, x + W, y + HEADER, Theme.HEADER);
        ctx.fill(x, y + HEADER - 1, x + W, y + HEADER, Theme.ACCENT);

        ms.push();
        ms.translate(x + PAD, y + 8, 0f);
        ms.scale(1.25f, 1.25f, 1f);
        ctx.drawText(tr, "77", 0, 0, Theme.ACCENT, false);
        ctx.drawText(tr, " CLIENT", tr.getWidth("77"), 0, Theme.TEXT, false);
        ms.pop();
        String ver = "1.21.4";
        ctx.drawText(tr, ver, x + W - PAD - tr.getWidth(ver), y + 9, Theme.TEXT_DIM, false);

        // Moduły
        String info = null;
        List<Module> mods = ModuleManager.getModules();
        int rx = x + PAD, rw = W - 2 * PAD;
        for (int i = 0; i < mods.size(); i++) {
            Module m = mods.get(i);
            int ry = rowY(i);
            boolean hover = RenderUtil.inside(mouseX, mouseY, rx, ry, rw, ROW_H);
            if (hover) info = m.getDescription();
            m.guiAnim = RenderUtil.approach(m.guiAnim, m.isEnabled() ? 1f : 0f, 12f, dt);
            float a = m.guiAnim;

            int bg = Theme.lerpColor(hover ? Theme.ROW_HOVER : Theme.ROW, Theme.ROW_ON, a * 0.7f);
            RenderUtil.roundRect(ctx, rx, ry, rw, ROW_H, bg);
            ctx.fill(rx, ry + 3, rx + 2, ry + ROW_H - 3, Theme.lerpColor(Theme.OFF, Theme.ACCENT, a));
            ctx.drawText(tr, m.getName(), rx + 9, ry + 4, Theme.lerpColor(Theme.TEXT_DIM, Theme.TEXT, a), false);

            ms.push();
            ms.translate(rx + 9, ry + 14, 0f);
            ms.scale(0.75f, 0.75f, 1f);
            String sub = (m.isEnabled() ? "ON" : "OFF") + "  |  bind: " + KeyNames.name(m.getKey());
            ctx.drawText(tr, sub, 0, 0, m.isEnabled() ? Theme.ACCENT : Theme.TEXT_DIM, false);
            ms.pop();

            RenderUtil.toggleSwitch(ctx, rx + rw - 30, ry + (ROW_H - 10) / 2, a);
        }

        // Przełącznik panelu KEYBINDS na HUD
        int hy = hudRowY();
        ctx.fill(rx, hy - 4, rx + rw, hy - 3, Theme.DIVIDER);
        boolean hudHover = RenderUtil.inside(mouseX, mouseY, rx, hy, rw, ROW_H);
        if (hudHover) info = "Pokazuje na ekranie panel z aktywnymi modułami i ich klawiszami.";
        hudAnim = RenderUtil.approach(hudAnim, ConfigManager.isKeybindsHud() ? 1f : 0f, 12f, dt);
        RenderUtil.roundRect(ctx, rx, hy, rw, ROW_H, hudHover ? Theme.ROW_HOVER : Theme.ROW);
        ctx.drawText(tr, "Panel KEYBINDS na ekranie", rx + 9, hy + 7, Theme.lerpColor(Theme.TEXT_DIM, Theme.TEXT, hudAnim), false);
        RenderUtil.toggleSwitch(ctx, rx + rw - 30, hy + (ROW_H - 10) / 2, hudAnim);

        // Przycisk KEYBINDS
        int by = buttonY();
        boolean btnHover = RenderUtil.inside(mouseX, mouseY, rx, by, rw, BTN_H);
        if (btnHover) info = "Zmiana klawiszy GUI, modułów i akcji.";
        RenderUtil.roundRect(ctx, rx, by, rw, BTN_H, btnHover ? Theme.ACCENT : Theme.ACCENT_DARK);
        String btn = "KEYBINDS  >";
        ctx.drawText(tr, btn, x + (W - tr.getWidth(btn)) / 2, by + 5, Theme.TEXT, false);

        // Stopka z opisem
        int fy = footerY();
        if (info == null) {
            info = "LPM: włącz/wyłącz  |  PPM: bindy  |  " + KeyNames.name(ConfigManager.getGuiKey()) + ": zamknij";
        }
        List<OrderedText> lines = tr.wrapLines(Text.literal(info), (int) ((W - 2 * PAD) / 0.75f));
        ms.push();
        ms.translate(rx, fy + 1, 0f);
        ms.scale(0.75f, 0.75f, 1f);
        for (int l = 0; l < Math.min(2, lines.size()); l++) {
            ctx.drawText(tr, lines.get(l), 0, l * 10, Theme.TEXT_DIM, false);
        }
        ms.pop();

        ms.pop();
        NotificationManager.render(ctx);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int rx = x + PAD, rw = W - 2 * PAD;
        List<Module> mods = ModuleManager.getModules();
        for (int i = 0; i < mods.size(); i++) {
            if (RenderUtil.inside(mouseX, mouseY, rx, rowY(i), rw, ROW_H)) {
                if (button == 0) {
                    mods.get(i).toggle();
                    click();
                } else if (button == 1 && client != null) {
                    client.setScreen(new KeybindsScreen(this));
                }
                return true;
            }
        }
        if (button == 0 && RenderUtil.inside(mouseX, mouseY, rx, hudRowY(), rw, ROW_H)) {
            ConfigManager.setKeybindsHud(!ConfigManager.isKeybindsHud());
            click();
            return true;
        }
        if (button == 0 && RenderUtil.inside(mouseX, mouseY, rx, buttonY(), rw, BTN_H) && client != null) {
            click();
            client.setScreen(new KeybindsScreen(this));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == ConfigManager.getGuiKey()) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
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
