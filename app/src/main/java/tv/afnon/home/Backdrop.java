package tv.afnon.home;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.ComposeShader;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.TransitionDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * What lies behind a screen, as one picture: the page in the hour's colours, one great dome round Home's window, and
 * on Home the cards themselves with the dome carved into them. One bitmap is a single draw per frame, which this
 * TV's GPU needs; the dome takes the CPU a moment, so a screen opens on the plain colours and the dome fades in from
 * a worker thread. Drawn again only when the hour, the occasion, the palette or the cards change.
 */
final class Backdrop {
    /** The dome's centre on Home: the middle of the window's arch, in design px from the start edge. */
    private static final float CX = Tokens.SPACE_SAFE_INLINE + Tokens.LAYOUT_BENTO_HALF_WIDTH / 2, CY = Tokens.SPACE_SAFE_BLOCK + 262;
    /** And on the other screens: the middle of Prayer day's arch, with no window to leave room for. */
    private static final float PAGE_CX = Tokens.ARCH_X + Tokens.ARCH_W / 2, PAGE_CY = Tokens.ARCH_Y + 330;
    private static final float W = 1920, H = 1080;
    private static final int FADE_MS = 500;

    private static final ExecutorService worker = Executors.newSingleThreadExecutor(r -> new Thread(r, "backdrop"));
    private static final Handler main = new Handler(Looper.getMainLooper());
    /** The last picture of Home, and of a screen without cards. */
    private static final Map<Boolean, Backdrop> last = new HashMap<>();

    private final Sky sky;
    private final boolean rtl, home, weather;
    /** App tiles on Home, before All apps. */
    private final int apps;
    /** The layout, and everything: pictures of one layout fade into each other, whatever their colours. */
    private final String layout, key;
    private Bitmap picture;

    private Backdrop(Sky sky, boolean rtl, boolean home, boolean weather, int apps) {
        this.sky = sky;
        this.rtl = rtl;
        this.home = home;
        this.weather = weather;
        this.apps = apps;
        layout = Tokens.night + "/" + rtl + "/" + weather + "/" + apps + "/" + Ui.scale;
        key = layout + "/" + sky.key;
    }

    static void home(View root, Sky sky, boolean rtl, boolean weather, int apps) {
        new Backdrop(sky, rtl, true, weather, apps).show(root);
    }

    /** Without cards, at half the size: only the faint dome is on it. */
    static void page(View root, Sky sky, boolean rtl) {
        new Backdrop(sky, rtl, false, false, 0).show(root);
    }

    /** Densely tinted above other apps, with the same light, edge and fading lattice as Home's cards. */
    static void panel(View view, Sky sky, boolean rtl) {
        Glass base = new Glass(Glass.PANEL, Sky.alpha(sky.card(), 0.96f));
        view.setBackground(base);
        float scale = Ui.scale;
        worker.execute(() -> {
            String key = sky.key + "/" + scale;
            if (!key.equals(cornerKey)) {
                corner = corner(sky, scale);
                cornerKey = key;
            }
            Bitmap image = corner;
            main.post(() -> {
                if (view.getBackground() != base) return;
                BitmapDrawable pattern = new BitmapDrawable(view.getResources(), image);
                pattern.setGravity(Gravity.TOP | Gravity.RIGHT);
                pattern.setAutoMirrored(true);
                LayerDrawable panel = new LayerDrawable(new Drawable[] {base, pattern});
                panel.setLayerSize(1, image.getWidth(), image.getHeight());
                panel.setLayerGravity(1, Gravity.TOP | Gravity.END);
                view.setBackground(panel);
            });
        });
    }

    // Only the backdrop worker touches the cache. The ornament never extends behind the body text.
    private static Bitmap corner;
    private static String cornerKey;

    private static Bitmap corner(Sky sky, float scale) {
        int w = 248, h = 156;
        Bitmap image = Bitmap.createBitmap(Math.round(w * scale), Math.round(h * scale), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(image);
        c.scale(scale, scale);
        android.graphics.Path clip = new android.graphics.Path();
        clip.addRoundRect(new RectF(-40, 2, w - 2, h + 40), Glass.PANEL, Glass.PANEL,
            android.graphics.Path.Direction.CW);
        c.clipPath(clip);
        Dome.Zone inner = new Dome.Zone(32, 12, 2);
        Dome.draw(c, w, 0, new Dome.Zone[] {inner, inner.next(12, 24, 4)}, sky, new RectF(0, 0, w, h));
        Paint mask = new Paint();
        mask.setShader(fade(w, 0, h, 0.6f, 0.32f, 0.55f, 0f));
        mask.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        c.drawRect(0, 0, w, h, mask);
        return image;
    }

    private void show(View root) {
        Backdrop have = last.get(home);
        root.setTag(this);
        if (have != null && have.key.equals(key)) {
            root.setBackground(drawable(root, have.picture));
            return;
        }
        Drawable plain = drawable(root, have != null && have.layout.equals(layout) ? have.picture : draw(false));
        root.setBackground(plain);
        worker.execute(() -> {
            if (root.getTag() != this) return;   // already replaced
            Bitmap b;
            try {
                b = draw(true);
            } catch (OutOfMemoryError e) {
                return;   // the plain colours stay
            }
            main.post(() -> {
                if (root.getTag() != this) return;
                picture = b;
                last.put(home, this);
                Drawable full = drawable(root, b);
                TransitionDrawable fade = new TransitionDrawable(new Drawable[] {plain, full});
                root.setBackground(fade);
                fade.startTransition(FADE_MS);
                // One picture again once it is in, not two.
                root.postDelayed(() -> { if (root.getBackground() == fade) root.setBackground(full); }, FADE_MS + 100);
            });
        });
    }

    private static Drawable drawable(View root, Bitmap b) {
        return new BitmapDrawable(root.getResources(), b);
    }

    // ---------------------------------------------------------------- drawing, in design px from the start edge

    private static Bitmap bitmap(float scale) {
        return Bitmap.createBitmap(Math.round(W * scale), Math.round(H * scale), Bitmap.Config.ARGB_8888);
    }

    /** Without the dome, for the moment before it is ready, on the UI thread: at half the size, so a quarter of the work. */
    Bitmap draw(boolean dome) {
        float scale = home && dome ? Ui.scale : Ui.scale / 2;
        Bitmap b = bitmap(scale);
        Canvas c = new Canvas(b);
        c.scale(scale, scale);
        if (rtl) c.scale(-1, 1, W / 2, 0);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        paint(p, new LinearGradient(0, 0, 0, H, sky.page, new float[] {0, 0.45f, 1}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, W, H, p);

        // Broad pools of light come from the hour's horizon and the cool accent of the controls.
        if (!Tokens.night) {
            glow(c, p, 1650, 60, 890, sky.window[1], 0.62f);
            glow(c, p, 80, 890, 920, sky.window[2], 0.44f);
            glow(c, p, 1220, 1060, 830, sky.window[3], 0.24f);
            glow(c, p, 1910, 650, 740, Tokens.HORIZON_GLOW, 0.24f);
        }

        Shader lattice = null;
        Bitmap stars = null;
        if (dome) {
            stars = bitmap(scale);
            Canvas d = new Canvas(stars);
            d.scale(scale, scale);
            float cx = home ? CX : PAGE_CX, cy = home ? CY : PAGE_CY;
            Dome.Zone z1 = new Dome.Zone(232, 40, 4), z2 = z1.next(16, 64, 6), z3 = z2.next(18, 96, 7), z4 = z3.next(18, 128, 5);
            Dome.Zone[] zones = home ? new Dome.Zone[] {z1, z2, z3, z4}
                : new Dome.Zone[] {new Dome.Zone(23, 12, 2), new Dome.Zone(76, 24, 4), z1, z2, z3, z4};
            Dome.draw(d, cx, cy, zones, sky, new RectF(0, 0, W, H));
            lattice = new BitmapShader(stars, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
            Matrix m = new Matrix();
            m.setScale(1 / scale, 1 / scale);
            lattice.setLocalMatrix(m);
            paint(p, new ComposeShader(lattice, fade(cx, cy, 1500, 0.34f, 0.2f, 0.5f, 0.07f), PorterDuff.Mode.DST_IN));
            c.drawRect(0, 0, W, H, p);
        }
        if (home) {
            // A small, filtered snapshot diffuses the underlying pattern. Only the cached picture
            // needs it, so neither the clock nor moving focus triggers a blur or a screen capture.
            Bitmap frost = null;
            if (dome) {
                Bitmap half = Bitmap.createScaledBitmap(b, b.getWidth() / 2, b.getHeight() / 2, true);
                frost = Bitmap.createScaledBitmap(half, 240, 135, true);
                half.recycle();
            }
            cards(c, p, lattice, frost);
            if (frost != null) frost.recycle();
        }
        if (stars != null) stars.recycle();
        return b;
    }

    private static void glow(Canvas c, Paint p, float x, float y, float radius, int light, float alpha) {
        paint(p, new RadialGradient(x, y, radius, Sky.alpha(light, alpha), Sky.alpha(light, 0), Shader.TileMode.CLAMP));
        c.drawCircle(x, y, radius, p);
    }

    private void cards(Canvas c, Paint p, Shader lattice, Bitmap frost) {
        float x = Tokens.SPACE_SAFE_INLINE, y = Tokens.SPACE_SAFE_BLOCK, gap = Tokens.LAYOUT_BENTO_GAP, half = Tokens.LAYOUT_BENTO_HALF_WIDTH,
            quarter = Tokens.LAYOUT_BENTO_QUARTER_WIDTH, row = Tokens.LAYOUT_BENTO_ROW_HEIGHT, end = Tokens.LAYOUT_BENTO_END_HALF;
        // The wall round the window: the skyline's colour, caught by the light at its corners, the dome at full strength.
        RectF wall = new RectF(x, y, x + half, y + 2 * row + gap);
        float r = Tokens.RADIUS_PANEL;
        int lit = sky.window[2];
        paint(p, new LinearGradient(wall.left, wall.top, wall.right, wall.bottom,
            new int[] {Sky.mix(sky.ground, lit, 0.3f), sky.ground, Sky.mix(sky.ground, lit, 0.2f)}, null, Shader.TileMode.CLAMP));
        c.drawRoundRect(wall, r, r, p);
        if (lattice != null) {
            paint(p, lattice);
            c.drawRoundRect(wall, r, r, p);
        }
        hairline(c, p, wall, r);

        BitmapShader blur = frost == null ? null : new BitmapShader(frost, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        card(c, p, lattice, blur, end, y, half, row, Glass.PANEL, half, row, 0.52f * half, 0.72f);
        float y2 = y + row + gap;
        float width = weather ? Tokens.LAYOUT_BENTO_APP_WIDTH : quarter;
        if (weather) card(c, p, lattice, blur, end, y2, width, row, Glass.PANEL, 0.66f * width, 0, 0.66f * width, 0.45f);
        for (int i = 0; i < 2; i++) {
            card(c, p, lattice, blur, end + half - width - i * (width + gap), y2, width, row, Glass.PANEL,
                width, row, 0.68f * width, 0.72f);
        }
        float w = Tokens.LAYOUT_BENTO_APP_WIDTH, h = Tokens.LAYOUT_BENTO_APP_HEIGHT;
        for (int i = 0; i <= apps; i++) {
            float ax = x + i % 6 * (w + gap), ay = Tokens.LAYOUT_BENTO_APPS_TOP + i / 6 * (h + gap);
            card(c, p, lattice, blur, ax, ay, w, h, Glass.TILE, w, 0, 0.95f * w, 0.72f);
        }
    }

    private void card(Canvas c, Paint p, Shader lattice, BitmapShader blur, float x, float y, float w, float h,
                      float r, float ox, float oy, float reach, float most) {
        RectF box = new RectF(x, y, x + w, y + h);
        if (blur != null) {
            // Lift the pane and magnify a little of the scene underneath it, around its own centre.
            p.setShader(null);
            p.setColor(Sky.alpha(sky.shade, 0.30f));
            p.setShadowLayer(10, 0, 6, 0x66030919);
            c.drawRoundRect(box, r, r, p);
            p.clearShadowLayer();
            Matrix lens = new Matrix();
            lens.setScale(rtl ? -8f : 8f, 8f);
            if (rtl) lens.postTranslate(W, 0);
            lens.postScale(1.07f, 1.07f, box.centerX(), box.centerY());
            blur.setLocalMatrix(lens);
            paint(p, blur);
            p.setFilterBitmap(true);
            c.drawRoundRect(box, r, r, p);
            p.setFilterBitmap(false);
        }
        Glass pane = Glass.card(r, sky);
        pane.setBounds(Math.round(x), Math.round(y), Math.round(x + w), Math.round(y + h));
        pane.draw(c);
        if (lattice != null) {
            paint(p, new ComposeShader(lattice, fade(x + ox, y + oy, reach, most, most * 0.72f, 0.4f, 0.06f), PorterDuff.Mode.DST_IN));
            // Soften the pattern behind labels and icons. The prayer window draws its own full-strength lattice.
            p.setAlpha(Math.round(255 * 0.64f));
            c.drawRoundRect(box, r, r, p);
            // Give the app name a quiet strip of shade where the horizon is brightest.
            if (y >= Tokens.LAYOUT_BENTO_APPS_TOP) {
                paint(p, new LinearGradient(x, y + h * 0.47f, x, y + h,
                    Sky.alpha(sky.shade, 0), Sky.alpha(sky.shade, 0.38f), Shader.TileMode.CLAMP));
                c.drawRoundRect(box, r, r, p);
            }
        }
    }

    private void hairline(Canvas c, Paint p, RectF box, float r) {
        p.setShader(null);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.5f);
        p.setColor(sky.line());
        c.drawRoundRect(new RectF(box.left + 0.75f, box.top + 0.75f, box.right - 0.75f, box.bottom - 0.75f), r - 0.75f, r - 0.75f, p);
        p.setStyle(Paint.Style.FILL);
    }

    /** A shader at full strength: a paint's own alpha, left from a line drawn before, would thin it. */
    private static void paint(Paint p, Shader s) {
        p.setColor(-1);
        p.setShader(s);
    }

    private static Shader fade(float x, float y, float r, float centre, float mid, float midAt, float edge) {
        return new RadialGradient(x, y, r, new int[] {Sky.alpha(-1, centre), Sky.alpha(-1, mid), Sky.alpha(-1, edge)},
            new float[] {0, midAt, 1}, Shader.TileMode.CLAMP);
    }
}
