package pl.client77.gui;

/** Paleta fioletowo-czarna 77 CLIENT (ARGB). */
public final class Theme {
    public static final int BG = 0xFF0E0C12;
    public static final int HEADER = 0xFF170F22;
    public static final int ROW = 0xFF18161E;
    public static final int ROW_HOVER = 0xFF211D2A;
    public static final int ROW_ON = 0xFF2A1A40;
    public static final int DIVIDER = 0xFF2A2433;
    public static final int ACCENT = 0xFF9B4DFF;
    public static final int ACCENT_DARK = 0xFF4E2785;
    public static final int OFF = 0xFF3A3A42;
    public static final int TEXT = 0xFFEDE7F6;
    public static final int TEXT_DIM = 0xFF8A8494;
    public static final int WARN = 0xFFFF5A6E;
    public static final int NOTIF_BLUE = 0xFF3B82F6;

    private Theme() {}

    /** Mnoży kanał alfa koloru przez a (0-1). */
    public static int withAlpha(int color, float a) {
        int al = Math.round(((color >>> 24) & 0xFF) * Math.max(0f, Math.min(1f, a)));
        return (al << 24) | (color & 0x00FFFFFF);
    }

    /** Jak withAlpha, ale min. alfa 5 - przy niższej TextRenderer rysuje tekst w pełni kryjący. */
    public static int textAlpha(int color, float a) {
        int c = withAlpha(color, a);
        int al = Math.max(5, (c >>> 24) & 0xFF);
        return (al << 24) | (c & 0x00FFFFFF);
    }

    public static int lerpColor(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = (a >>> 24) & 0xFF, ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int ba = (b >>> 24) & 0xFF, br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        return (Math.round(aa + (ba - aa) * t) << 24)
                | (Math.round(ar + (br - ar) * t) << 16)
                | (Math.round(ag + (bg - ag) * t) << 8)
                | Math.round(ab + (bb - ab) * t);
    }
}
