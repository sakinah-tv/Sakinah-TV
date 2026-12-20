package tv.afnon.home;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;

import java.nio.charset.StandardCharsets;

/**
 * A link as a QR code, drawn on the TV itself, with nothing fetched: bytes, error correction M, versions 1 to 6 (up to
 * 106 characters, more than any link here).
 */
final class Qr {
    private Qr() {}

    /** Per version: data codewords in a block, its error-correction codewords, and how many blocks. */
    private static final int[][] SIZES = {{16, 10, 1}, {28, 16, 1}, {44, 26, 1}, {32, 18, 2}, {43, 24, 2}, {27, 16, 4}};

    /** The modules, true for dark. */
    static boolean[][] encode(String text) {
        byte[] in = text.getBytes(StandardCharsets.UTF_8);
        int v = 0;
        while (SIZES[v][0] * SIZES[v][2] < in.length + 2) v++;   // two bytes of mode, length and end
        int data = SIZES[v][0], ec = SIZES[v][1], blocks = SIZES[v][2], size = 21 + 4 * v;

        byte[] d = new byte[data * blocks];
        d[0] = (byte) (0x40 | in.length >> 4);
        d[1] = (byte) (in.length << 4);
        for (int i = 0; i < in.length; i++) {
            d[i + 1] |= (byte) ((in[i] & 255) >> 4);
            d[i + 2] = (byte) (in[i] << 4);
        }
        for (int i = in.length + 2, k = 0; i < d.length; i++, k++) d[i] = (byte) (k % 2 == 0 ? 0xEC : 0x11);

        byte[] all = new byte[(data + ec) * blocks];
        for (int b = 0; b < blocks; b++) {
            byte[] block = java.util.Arrays.copyOfRange(d, b * data, (b + 1) * data), check = remainder(block, ec);
            for (int i = 0; i < data; i++) all[i * blocks + b] = block[i];
            for (int i = 0; i < ec; i++) all[data * blocks + i * blocks + b] = check[i];
        }

        boolean[][] dark = new boolean[size][size], fixed = new boolean[size][size];
        for (int i = 0; i < size; i++) {
            set(dark, fixed, 6, i, i % 2 == 0);
            set(dark, fixed, i, 6, i % 2 == 0);
        }
        finder(dark, fixed, 3, 3);
        finder(dark, fixed, size - 4, 3);
        finder(dark, fixed, 3, size - 4);
        if (v > 0) {
            for (int y = -2; y <= 2; y++) for (int x = -2; x <= 2; x++) {
                set(dark, fixed, size - 7 + y, size - 7 + x, Math.max(Math.abs(x), Math.abs(y)) != 1);
            }
        }
        format(dark, fixed, 0);   // its place, before the data goes round it

        int bit = 0;
        for (int right = size - 1; right > 0; right -= 2) {
            if (right == 6) right = 5;
            boolean up = (right + 1 & 2) == 0;
            for (int i = 0; i < size; i++) for (int j = 0; j < 2; j++) {
                int x = right - j, y = up ? size - 1 - i : i;
                if (fixed[y][x]) continue;
                if (bit < all.length * 8) dark[y][x] = (all[bit >> 3] >> 7 - (bit & 7) & 1) != 0;
                bit++;
            }
        }

        boolean[][] best = null;
        int least = Integer.MAX_VALUE;
        for (int m = 0; m < 8; m++) {
            boolean[][] a = new boolean[size][];
            for (int y = 0; y < size; y++) {
                a[y] = dark[y].clone();
                for (int x = 0; x < size; x++) if (!fixed[y][x] && mask(m, x, y)) a[y][x] ^= true;
            }
            format(a, fixed, m);
            int p = penalty(a);
            if (p < least) {
                least = p;
                best = a;
            }
        }
        return best;
    }

    private static void set(boolean[][] dark, boolean[][] fixed, int y, int x, boolean on) {
        dark[y][x] = on;
        fixed[y][x] = true;
    }

    private static void finder(boolean[][] dark, boolean[][] fixed, int cx, int cy) {
        for (int y = -4; y <= 4; y++) for (int x = -4; x <= 4; x++) {
            if (cx + x < 0 || cy + y < 0 || cx + x >= dark.length || cy + y >= dark.length) continue;
            int r = Math.max(Math.abs(x), Math.abs(y));
            set(dark, fixed, cy + y, cx + x, r != 2 && r != 4);
        }
    }

    /** The fifteen bits naming the error correction (M) and the mask, twice, and the one module always dark. */
    private static void format(boolean[][] dark, boolean[][] fixed, int mask) {
        int n = dark.length, rem = mask;   // M is 00
        for (int i = 0; i < 10; i++) rem = rem << 1 ^ (rem >> 9) * 0x537;
        int bits = (mask << 10 | rem) ^ 0x5412;
        for (int i = 0; i < 15; i++) {
            boolean on = (bits >> i & 1) != 0;
            if (i < 6) set(dark, fixed, i, 8, on);
            else if (i < 8) set(dark, fixed, i + 1, 8, on);
            else if (i == 8) set(dark, fixed, 8, 7, on);
            else set(dark, fixed, 8, 14 - i, on);
            if (i < 8) set(dark, fixed, 8, n - 1 - i, on);
            else set(dark, fixed, n - 15 + i, 8, on);
        }
        set(dark, fixed, n - 8, 8, true);
    }

    private static boolean mask(int m, int x, int y) {
        switch (m) {
            case 0: return (x + y) % 2 == 0;
            case 1: return y % 2 == 0;
            case 2: return x % 3 == 0;
            case 3: return (x + y) % 3 == 0;
            case 4: return (x / 3 + y / 2) % 2 == 0;
            case 5: return x * y % 2 + x * y % 3 == 0;
            case 6: return (x * y % 2 + x * y % 3) % 2 == 0;
            default: return ((x + y) % 2 + x * y % 3) % 2 == 0;
        }
    }

    /** The standard's scoring, without its finder look-alikes: long runs, solid squares and uneven darkness. */
    private static int penalty(boolean[][] a) {
        int n = a.length, p = 0, dark = 0;
        for (int y = 0; y < n; y++) {
            int row = 0, col = 0;
            for (int x = 0; x < n; x++) {
                if (a[y][x]) dark++;
                row = x > 0 && a[y][x] == a[y][x - 1] ? row + 1 : 1;
                col = x > 0 && a[x][y] == a[x - 1][y] ? col + 1 : 1;
                if (row == 5) p += 3; else if (row > 5) p++;
                if (col == 5) p += 3; else if (col > 5) p++;
                if (x > 0 && y > 0 && a[y][x] == a[y][x - 1] && a[y][x] == a[y - 1][x] && a[y][x] == a[y - 1][x - 1]) p += 3;
            }
        }
        return p + Math.abs(dark * 20 - n * n * 10) / (n * n) * 10;
    }

    /** Reed-Solomon: the remainder of the block over the generator of this degree. */
    private static byte[] remainder(byte[] block, int degree) {
        int[] gen = new int[degree];
        gen[degree - 1] = 1;
        for (int i = 0, root = 1; i < degree; i++, root = times(root, 2)) {
            for (int j = 0; j < degree; j++) gen[j] = times(gen[j], root) ^ (j + 1 < degree ? gen[j + 1] : 0);
        }
        int[] r = new int[degree];
        for (byte b : block) {
            int f = b & 255 ^ r[0];
            for (int j = 0; j < degree; j++) r[j] = (j + 1 < degree ? r[j + 1] : 0) ^ times(gen[j], f);
        }
        byte[] out = new byte[degree];
        for (int j = 0; j < degree; j++) out[j] = (byte) r[j];
        return out;
    }

    private static int times(int x, int y) {
        int z = 0;
        for (int i = 7; i >= 0; i--) z = z << 1 ^ (z >> 7) * 0x11D ^ (y >> i & 1) * x;
        return z;
    }

    /** The code on its own light ground, quiet margin included, so a phone reads it by day and night. */
    static View view(Context c, String text) {
        boolean[][] a = encode(text);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        return new View(c) {
            @Override
            protected void onDraw(Canvas g) {
                int n = a.length + 8, cell = Math.max(1, getWidth() / n);
                p.setColor(0xFFF6F1E4);
                g.drawRoundRect(0, 0, getWidth(), getHeight(), Ui.px(20), Ui.px(20), p);
                p.setColor(0xFF12132B);
                int from = (getWidth() - cell * a.length) / 2;
                for (int y = 0; y < a.length; y++) for (int x = 0; x < a.length; x++) {
                    if (a[y][x]) g.drawRect(from + x * cell, from + y * cell, from + (x + 1) * cell, from + (y + 1) * cell, p);
                }
            }
        };
    }
}
