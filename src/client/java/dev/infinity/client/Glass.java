package dev.infinity.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Yumaloq burchakli shaffof "glass" panellar chizish uchun yordamchi funksiyalar. */
final class Glass {
    private Glass() {
    }

    private static int inset(int r, int i) {
        double dy = r - i - 0.5;
        return (int) Math.round(r - Math.sqrt(r * r - dy * dy));
    }

    /** Yumaloq burchakli to'ldirilgan to'rtburchak. */
    static void fill(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int color) {
        r = Math.max(1, Math.min(r, Math.min(w, h) / 2));
        for (int i = 0; i < r; i++) {
            int in = inset(r, i);
            g.fill(x + in, y + i, x + w - in, y + i + 1, color);
            g.fill(x + in, y + h - i - 1, x + w - in, y + h - i, color);
        }
        g.fill(x, y + r, x + w, y + h - r, color);
    }

    /** Yumaloq burchakli ingichka chegara (1 piksel). */
    static void border(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int color) {
        r = Math.max(1, Math.min(r, Math.min(w, h) / 2));
        int in0 = inset(r, 0);
        g.fill(x + in0, y, x + w - in0, y + 1, color);
        g.fill(x + in0, y + h - 1, x + w - in0, y + h, color);
        int prev = in0;
        for (int i = 1; i < r; i++) {
            int in = inset(r, i);
            int end = Math.max(in + 1, prev);
            g.fill(x + in, y + i, x + end, y + i + 1, color);
            g.fill(x + w - end, y + i, x + w - in, y + i + 1, color);
            g.fill(x + in, y + h - i - 1, x + end, y + h - i, color);
            g.fill(x + w - end, y + h - i - 1, x + w - in, y + h - i, color);
            prev = in;
        }
        g.fill(x, y + r, x + 1, y + h - r, color);
        g.fill(x + w - 1, y + r, x + w, y + h - r, color);
    }

    /** Glass panel: shaffof tanasi, yengil yorug'lik va chegara. */
    static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h, int r,
                      int body, int highlightTop, int borderColor) {
        fill(g, x, y, w, h, r, body);
        g.fillGradient(x + r, y + 1, x + w - r, y + Math.max(2, h / 2), highlightTop, 0x00FFFFFF);
        border(g, x, y, w, h, r, borderColor);
    }
}
