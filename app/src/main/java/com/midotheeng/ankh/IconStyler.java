package com.midotheeng.ankh;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;

/**
 * Makes every app's icon unique: takes the app's own logo, repaints it in Egyptian enamel
 * colours (lapis, turquoise, malachite, carnelian, gold, linen) with black cloisonné lines
 * between the colours, and fuses it with the hieroglyph sign for the app's kind.
 * Everything is plain pixel work on small bitmaps, done once per app and cached.
 */
final class IconStyler {

    private static final int INK = 0xFF1A120B;
    // enamel palette of the chosen civilisation (see setStyle)
    private static int LAPIS = 0xFF2F63B8, TURQ = 0xFF35C2B0, MALA = 0xFF3C9A6A,
            CARN = 0xFFC24A2E, GOLD = 0xFFE9B44C, LINEN = 0xFFF4EBD6, PURPLE = 0xFFC24A2E;

    static void setStyle(String style) {
        switch (style) {
            case "roman":     // Tyrian purple, terracotta, olive, gold, marble
                LAPIS = 0xFF3E5C9A; TURQ = 0xFF6F7F3A; MALA = 0xFF6F7F3A;
                CARN = 0xFFB8502E; GOLD = 0xFFE3B043; LINEN = 0xFFF1EBDD; PURPLE = 0xFF6A2C70;
                break;
            case "islamic":   // cobalt, turquoise, emerald, crimson, gold
                LAPIS = 0xFF1F4FA8; TURQ = 0xFF2BB3B0; MALA = 0xFF1E8C5A;
                CARN = 0xFFB3263A; GOLD = 0xFFE2B24C; LINEN = 0xFFF6F1E4; PURPLE = 0xFF1F4FA8;
                break;
            default:          // Egypt: lapis, faience, malachite, carnelian, gold, linen
                LAPIS = 0xFF2F63B8; TURQ = 0xFF35C2B0; MALA = 0xFF3C9A6A;
                CARN = 0xFFC24A2E; GOLD = 0xFFE9B44C; LINEN = 0xFFF4EBD6; PURPLE = 0xFFC24A2E;
        }
    }

    private IconStyler() { }

    // ------------------------------------------------------------------ public

    /** Sign (may be null) + the app's own logo in enamel, with one shared rim and shadow. */
    static Bitmap build(Bitmap sign, Drawable original, int S) {
        Bitmap mark = trim(enamel(original, S));
        Paint p = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.ANTI_ALIAS_FLAG);
        if (sign == null) {
            Bitmap work = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888);
            drawFit(new Canvas(work), mark, new Rect((int) (S * 0.07f), (int) (S * 0.07f), (int) (S * 0.93f), (int) (S * 0.93f)), p);
            return finish(work, false);
        }
        // the sign leads (with its dark rim); the app's own logo is a small companion in the
        // lower corner with only a soft shadow, no outline
        Bitmap signLayer = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888);
        drawFit(new Canvas(signLayer), trim(sign), new Rect(0, 0, (int) (S * 0.84f), (int) (S * 0.84f)), p);
        Bitmap out = finish(signLayer, true);

        Bitmap markLayer = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888);
        Rect mr = fitRect(mark, new Rect((int) (S * 0.61f), (int) (S * 0.61f), (int) (S * 0.99f), (int) (S * 0.99f)));
        new Canvas(markLayer).drawBitmap(mark, null, mr, p);
        new Canvas(out).drawBitmap(finish(markLayer, false), 0, 0, p);
        return out;
    }

    // ------------------------------------------------------------------ enamel

    /** The app's logo, recoloured into the Egyptian palette with cloisonné lines. */
    static Bitmap enamel(Drawable icon, int S) {
        Bitmap src;
        int bg = 0;
        if (Build.VERSION.SDK_INT >= 26 && icon instanceof AdaptiveIconDrawable) {
            AdaptiveIconDrawable ad = (AdaptiveIconDrawable) icon;
            Drawable fg = ad.getForeground(), back = ad.getBackground();
            int L = S * 3 / 2;                        // layers are 108 units, 72 are visible
            Bitmap f = Bitmap.createBitmap(L, L, Bitmap.Config.ARGB_8888);
            if (fg != null) { fg.setBounds(0, 0, L, L); fg.draw(new Canvas(f)); }
            src = Bitmap.createBitmap(f, (L - S) / 2, (L - S) / 2, S, S);
            if (back != null) bg = average(render(back, 24));
            if (opaqueFraction(src) < 0.02f) {        // logo lives in the background layer
                src = render(icon, S);
                bg = 0;
            }
        } else {
            src = render(icon, S);
            int edge = edgeColour(src);
            if (edge != 0) { src = knockOut(src, edge); bg = edge; }
        }

        int w = src.getWidth(), h = src.getHeight();
        int[] px = new int[w * h];
        src.getPixels(px, 0, w, 0, 0, w, h);

        // colourful logo (Google, Instagram ...) keeps its colours; a one-colour logo on a
        // coloured tile (WhatsApp, banks ...) takes the tile's colour
        int sat = 0, opq = 0;
        float[] hsv = new float[3];
        for (int c : px) {
            if (Color.alpha(c) < 40) continue;
            opq++;
            Color.colorToHSV(c, hsv);
            if (hsv[1] > 0.35f && hsv[2] > 0.25f) sat++;
        }
        boolean colourful = opq > 0 && sat > opq * 0.25f;
        int mono = bg != 0 ? nearest(bg, true) : GOLD;
        if (mono == LINEN || mono == INK) mono = GOLD;

        int[] idx = new int[w * h];
        for (int i = 0; i < px.length; i++) {
            int c = px[i];
            int a = Color.alpha(c);
            if (a < 30) { idx[i] = -1; continue; }
            Color.colorToHSV(c, hsv);
            int t;
            if (hsv[2] < 0.22f) t = INK;
            else if (colourful && hsv[1] > 0.3f) t = nearest(c, false);
            else if (hsv[1] < 0.2f && hsv[2] > 0.8f) t = bg != 0 ? mono : LINEN;
            else t = colourful ? nearest(c, false) : mono;
            idx[i] = t;
        }

        int[] out = new int[w * h];
        for (int y = 0; y < h; y++) {
            float light = 1.14f - 0.30f * y / h;      // enamel sheen: lighter at the top
            for (int x = 0; x < w; x++) {
                int i = y * w + x;
                int t = idx[i];
                if (t == -1) continue;
                // cloisonné: a dark line where two colours meet
                boolean border = false;
                for (int d = 1; d <= 2 && !border; d++) {
                    if (x + d < w && idx[i + d] != -1 && idx[i + d] != t) border = true;
                    if (y + d < h && idx[i + d * w] != -1 && idx[i + d * w] != t) border = true;
                }
                int col = border || t == INK ? INK : shade(t, light);
                out[i] = (Math.min(255, Color.alpha(px[i]) * 2) << 24) | (col & 0xFFFFFF);
            }
        }
        Bitmap b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        b.setPixels(out, 0, w, 0, 0, w, h);
        return b;
    }

    /** Hue-based match to the Egyptian palette. */
    private static int nearest(int c, boolean forMono) {
        float[] hsv = new float[3];
        Color.colorToHSV(c, hsv);
        if (hsv[2] < 0.2f) return INK;
        if (hsv[1] < 0.18f) return hsv[2] > 0.7f ? LINEN : (forMono ? GOLD : INK);
        float hue = hsv[0];
        if (hue < 22 || hue >= 330) return CARN;
        if (hue < 68) return GOLD;
        if (hue < 160) return MALA;
        if (hue < 196) return TURQ;
        if (hue < 270) return LAPIS;
        if (hue < 330) return PURPLE;
        return CARN;
    }

    private static int shade(int c, float k) {
        int r = Math.min(255, (int) (Color.red(c) * k));
        int g = Math.min(255, (int) (Color.green(c) * k));
        int b = Math.min(255, (int) (Color.blue(c) * k));
        return Color.rgb(r, g, b);
    }

    // ------------------------------------------------------------------ helpers

    static Bitmap render(Drawable d, int S) {
        Bitmap b = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888);
        d.setBounds(0, 0, S, S);
        d.draw(new Canvas(b));
        return b;
    }

    private static int average(Bitmap b) {
        long r = 0, g = 0, bl = 0, n = 0;
        int[] px = new int[b.getWidth() * b.getHeight()];
        b.getPixels(px, 0, b.getWidth(), 0, 0, b.getWidth(), b.getHeight());
        for (int c : px) {
            if (Color.alpha(c) < 128) continue;
            r += Color.red(c); g += Color.green(c); bl += Color.blue(c); n++;
        }
        return n == 0 ? 0 : Color.rgb((int) (r / n), (int) (g / n), (int) (bl / n));
    }

    private static float opaqueFraction(Bitmap b) {
        int[] px = new int[b.getWidth() * b.getHeight()];
        b.getPixels(px, 0, b.getWidth(), 0, 0, b.getWidth(), b.getHeight());
        int n = 0;
        for (int c : px) if (Color.alpha(c) > 40) n++;
        return n / (float) px.length;
    }

    /** If the icon is a filled tile, the tile colour (sampled just inside the edge); else 0. */
    private static int edgeColour(Bitmap b) {
        int S = b.getWidth(), in = S / 8;
        long r = 0, g = 0, bl = 0;
        int n = 0, opaque = 0;
        int[][] pts = {{in, S / 2}, {S - in, S / 2}, {S / 2, in}, {S / 2, S - in},
                {in + S / 10, in + S / 10}, {S - in - S / 10, in + S / 10}};
        for (int[] p : pts) {
            int c = b.getPixel(Math.min(S - 1, p[0]), Math.min(S - 1, p[1]));
            if (Color.alpha(c) > 200) { opaque++; r += Color.red(c); g += Color.green(c); bl += Color.blue(c); }
            n++;
        }
        if (opaque < n - 1) return 0;
        return Color.rgb((int) (r / opaque), (int) (g / opaque), (int) (bl / opaque));
    }

    /** Remove the tile colour so only the logo is left. */
    private static Bitmap knockOut(Bitmap b, int tile) {
        int w = b.getWidth(), h = b.getHeight();
        int[] px = new int[w * h];
        b.getPixels(px, 0, w, 0, 0, w, h);
        int tr = Color.red(tile), tg = Color.green(tile), tb = Color.blue(tile);
        for (int i = 0; i < px.length; i++) {
            int c = px[i];
            int d = Math.abs(Color.red(c) - tr) + Math.abs(Color.green(c) - tg) + Math.abs(Color.blue(c) - tb);
            if (d < 70) px[i] = 0;
        }
        Bitmap o = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        o.setPixels(px, 0, w, 0, 0, w, h);
        return o;
    }

    /** Crop to the visible content. */
    static Bitmap trim(Bitmap b) {
        int w = b.getWidth(), h = b.getHeight();
        int[] px = new int[w * h];
        b.getPixels(px, 0, w, 0, 0, w, h);
        int x0 = w, y0 = h, x1 = -1, y1 = -1;
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++)
                if (Color.alpha(px[y * w + x]) > 24) {
                    if (x < x0) x0 = x; if (x > x1) x1 = x;
                    if (y < y0) y0 = y; if (y > y1) y1 = y;
                }
        if (x1 < 0) return b;
        return Bitmap.createBitmap(b, x0, y0, x1 - x0 + 1, y1 - y0 + 1);
    }

    private static Rect fitRect(Bitmap b, Rect box) {
        float k = Math.min(box.width() / (float) b.getWidth(), box.height() / (float) b.getHeight());
        int w = Math.max(1, (int) (b.getWidth() * k)), h = Math.max(1, (int) (b.getHeight() * k));
        int x = box.left + (box.width() - w) / 2, y = box.top + (box.height() - h) / 2;
        return new Rect(x, y, x + w, y + h);
    }

    private static void drawFit(Canvas c, Bitmap b, Rect box, Paint p) {
        c.drawBitmap(b, null, fitRect(b, box), p);
    }

    private static Bitmap scaled(Bitmap b, int w, int h) {
        return Bitmap.createScaledBitmap(b, Math.max(1, w), Math.max(1, h), true);
    }

    /** Alpha grown by r pixels, on a canvas r pixels larger on every side. */
    private static int[] dilateAlpha(int[] a, int w, int h, int r) {
        int W = w + 2 * r, H = h + 2 * r;
        int[] pad = new int[W * H];
        for (int y = 0; y < h; y++) System.arraycopy(a, y * w, pad, (y + r) * W + r, w);
        int[] tmp = new int[W * H], out = new int[W * H];
        for (int y = 0; y < H; y++)
            for (int x = 0; x < W; x++) {
                int m = 0;
                for (int k = Math.max(0, x - r); k <= Math.min(W - 1, x + r); k++) m = Math.max(m, pad[y * W + k]);
                tmp[y * W + x] = m;
            }
        for (int y = 0; y < H; y++)
            for (int x = 0; x < W; x++) {
                int m = 0;
                for (int k = Math.max(0, y - r); k <= Math.min(H - 1, y + r); k++) m = Math.max(m, tmp[k * W + x]);
                out[y * W + x] = m;
            }
        return out;
    }

    private static Bitmap dilate(Bitmap b, int r) {
        int w = b.getWidth(), h = b.getHeight();
        int[] px = new int[w * h];
        b.getPixels(px, 0, w, 0, 0, w, h);
        int[] a = new int[w * h];
        for (int i = 0; i < px.length; i++) a[i] = Color.alpha(px[i]) > 60 ? 255 : 0;
        int[] d = dilateAlpha(a, w, h, r);
        int W = w + 2 * r, H = h + 2 * r;
        int[] o = new int[W * H];
        for (int i = 0; i < o.length; i++) o[i] = d[i] << 24;
        Bitmap ob = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888);
        ob.setPixels(o, 0, W, 0, 0, W, H);
        return ob;
    }

    private static Bitmap solid(Bitmap alphaOnly, int colour) {
        int w = alphaOnly.getWidth(), h = alphaOnly.getHeight();
        int[] px = new int[w * h];
        alphaOnly.getPixels(px, 0, w, 0, 0, w, h);
        for (int i = 0; i < px.length; i++) px[i] = (px[i] & 0xFF000000) | (colour & 0xFFFFFF);
        Bitmap o = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        o.setPixels(px, 0, w, 0, 0, w, h);
        return o;
    }

    private static int[] boxBlur(int[] a, int w, int h, int r) {
        int[] t = new int[w * h], o = new int[w * h];
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) {
                int s = 0, n = 0;
                for (int k = x - r; k <= x + r; k++) if (k >= 0 && k < w) { s += a[y * w + k]; n++; }
                t[y * w + x] = s / n;
            }
        for (int y = 0; y < h; y++)
            for (int x = 0; x < w; x++) {
                int s = 0, n = 0;
                for (int k = y - r; k <= y + r; k++) if (k >= 0 && k < h) { s += t[k * w + x]; n++; }
                o[y * w + x] = s / n;
            }
        return o;
    }

    /** One dark rim and one soft shadow around the whole group. */
    private static Bitmap finish(Bitmap work, boolean withRim) {
        int S = work.getWidth();
        int[] px = new int[S * S];
        work.getPixels(px, 0, S, 0, 0, S, S);
        int[] a = new int[S * S];
        for (int i = 0; i < px.length; i++) a[i] = Color.alpha(px[i]) > 70 ? 255 : 0;
        int r = Math.max(2, S / 64);
        int[] rimPad = dilateAlpha(a, S, S, r);
        int W = S + 2 * r;
        int[] rim = new int[S * S];
        for (int y = 0; y < S; y++) System.arraycopy(rimPad, (y + r) * W + r, rim, y * S, S);
        int[] blur = boxBlur(boxBlur(rim, S, S, S / 48), S, S, S / 48);

        int[] out = new int[S * S];
        int off = S / 48;
        for (int y = 0; y < S; y++)
            for (int x = 0; x < S; x++) {
                int i = y * S + x;
                int sy = y - off;
                int sa = sy >= 0 ? (int) (blur[sy * S + x] * 0.45f) : 0;
                int base = sa << 24;                                   // shadow
                if (withRim && rim[i] > 0) base = over(0xFF000000 | (INK & 0xFFFFFF), base, rim[i]);
                out[i] = over(px[i], base, Color.alpha(px[i]));
            }
        Bitmap o = Bitmap.createBitmap(S, S, Bitmap.Config.ARGB_8888);
        o.setPixels(out, 0, S, 0, 0, S, S);
        return o;
    }

    /** Source-over of colour src (alpha a) on dst. */
    private static int over(int src, int dst, int a) {
        if (a <= 0) return dst;
        if (a >= 255) return 0xFF000000 | (src & 0xFFFFFF);
        float fa = a / 255f, da = Color.alpha(dst) / 255f;
        float oa = fa + da * (1 - fa);
        if (oa <= 0) return 0;
        int r = (int) ((Color.red(src) * fa + Color.red(dst) * da * (1 - fa)) / oa);
        int g = (int) ((Color.green(src) * fa + Color.green(dst) * da * (1 - fa)) / oa);
        int b = (int) ((Color.blue(src) * fa + Color.blue(dst) * da * (1 - fa)) / oa);
        return Color.argb((int) (oa * 255), r, g, b);
    }
}
