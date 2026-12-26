package com.premiumlook;

import net.minecraft.client.gui.DrawContext;

/** Rang aur shape yahan se badlein. Rang ka format: 0xAARRGGBB */
public final class Theme {
    public static final int TOP = 0xE61A1A1C, BOTTOM = 0xE6060607;
    public static final int HOVER_TOP = 0xF248484E, HOVER_BOTTOM = 0xF21E1E22;
    public static final int BORDER = 0x66FFFFFF, HOVER_BORDER = 0xFFFFFFFF;
    public static final int TEXT = 0xFFFFFF, TEXT_OFF = 0x777C8C;
    public static final int RADIUS = 6;        // kone kitne gol hon
    public static final float ZOOM = 0.06f;    // hover par 6% bara

    public static int mix(int a, int b, float t) {
        int out = 0;
        for (int s = 0; s <= 24; s += 8) {
            int x = (a >>> s) & 255, y = (b >>> s) & 255;
            out |= (int) (x + (y - x) * t) << s;
        }
        return out;
    }

    public static int fade(int color, float alpha) {
        return ((int) ((color >>> 24) * alpha) << 24) | (color & 0xFFFFFF);
    }

    /** Gol konon wala gradient box, line by line */
    public static void roundRect(DrawContext ctx, int x, int y, int w, int h,
                                 int radius, int top, int bottom) {
        int r = Math.min(radius, Math.min(w, h) / 2);
        for (int row = 0; row < h; row++) {
            int edge = Math.min(row, h - 1 - row);
            int inset = 0;
            if (edge < r) {
                double d = r - edge - 0.5;
                inset = (int) Math.round(r - Math.sqrt(r * r - d * d));
            }
            int color = mix(top, bottom, h <= 1 ? 0 : row / (float) (h - 1));
            ctx.fill(x + inset, y + row, x + w - inset, y + row + 1, color);
        }
    }
}
