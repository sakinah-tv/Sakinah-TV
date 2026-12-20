package tv.afnon.home;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.View;

/**
 * Home's window: a lobed Andalusian arch on the 852×408 prayer card, and through it the sky of the hour. By day the
 * sun crosses on its arc from sunrise to Maghrib; by night there is the moon of the Hijri date. The view is a picture
 * drawn again when the sun has moved, the hour turns or the occasion changes; the arch's outline, which follows the
 * button's focus, is drawn over it. The wall round the arch belongs to {@link Backdrop}.
 */
final class WindowView extends View implements Screen.Arch {
    static final float W = Tokens.LAYOUT_BENTO_HALF_WIDTH, H = 2 * Tokens.LAYOUT_BENTO_ROW_HEIGHT + Tokens.LAYOUT_BENTO_GAP;
    /** The sun's arc: centred on the window, its ends on the horizon. */
    private static final float ARC_X = W / 2, ARC_Y = 336, ARC_RX = 352, ARC_RY = 300;

    private final boolean rtl;
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG), picturePaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Path lobes = lobes(), shown = new Path();
    private int state = REST;
    private Bitmap picture;
    private String key;
    private Sky sky;

    WindowView(Context c, boolean rtl) {
        super(c);
        this.rtl = rtl;
        line.setStyle(Paint.Style.STROKE);
        android.graphics.Matrix m = new android.graphics.Matrix();
        m.setScale(Ui.scale, Ui.scale);   // the arch is symmetric: nothing to mirror
        lobes.transform(m, shown);
    }

    @Override
    public void setState(int s) {
        if (s == state) return;
        state = s;
        invalidate();
    }

    /** sun: how far from sunrise (0) to Maghrib (1), or -1 when it is down; hijriDay gives the moon its phase; view: {@link Views}. */
    void show(Sky sky, float sun, int hijriDay, String view) {
        String k = sky.key + "/" + Math.round(sun * 600) + "/" + hijriDay + "/" + view;
        if (k.equals(key)) return;
        key = k;
        this.sky = sky;
        if (picture == null) picture = Bitmap.createBitmap(Ui.ipx(W), Ui.ipx(H), Bitmap.Config.ARGB_8888);
        picture.eraseColor(0);
        Canvas c = new Canvas(picture);
        c.scale(Ui.scale, Ui.scale);
        if (rtl) c.scale(-1, 1, W / 2, 0);
        c.clipPath(lobes);
        paint(getContext(), c, sky, sun, hijriDay, view, rtl);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        if (picture == null) return;
        c.drawBitmap(picture, 0, 0, picturePaint);
        c.save();
        c.clipRect(0, 0, getWidth(), getHeight());
        line.setColor(0x7305060F);
        line.setStrokeWidth(Ui.px(7));
        c.translate(0, Ui.px(2));
        c.drawPath(shown, line);
        c.translate(0, -Ui.px(2));
        line.setColor(state == APPROACHING ? Tokens.GOLD_200 : state == FOCUSED ? Tokens.PLASTER_100
            : Sky.mix(sky.sun, Tokens.PLASTER_100, 0.2f));
        line.setStrokeWidth(Ui.px(state == APPROACHING ? 6 : state == FOCUSED ? 4 : 2.6f));
        c.drawPath(shown, line);
        c.restore();
    }

    /** Straight jambs, then 21 lobes over an elliptical arch. */
    private static Path lobes() {
        Path p = new Path();
        p.moveTo(28, H + 8);
        p.lineTo(28, 262);
        int n = 21;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * i / n, b = Math.PI * (i + 1) / n;
            lobe(p, W / 2 - 398 * Math.cos(a), 262 - 244 * Math.sin(a), W / 2 - 398 * Math.cos(b), 262 - 244 * Math.sin(b));
        }
        p.lineTo(W - 28, H + 8);
        p.close();
        return p;
    }

    /** One lobe, bulging to the left of its travel: an arc a little more than its chord wide. */
    static void lobe(Path p, double ax, double ay, double bx, double by) {
        double l = Math.hypot(bx - ax, by - ay), r = l * 0.56, up = Math.sqrt(r * r - l * l / 4);
        double cx = (ax + bx) / 2 - (by - ay) / l * up, cy = (ay + by) / 2 + (bx - ax) / l * up;
        float start = (float) Math.toDegrees(Math.atan2(ay - cy, ax - cx)), sweep = (float) Math.toDegrees(2 * Math.asin(l / 2 / r));
        p.arcTo(new RectF((float) (cx - r), (float) (cy - r), (float) (cx + r), (float) (cy + r)), start, sweep);
    }

    // ---------------------------------------------------------------- the view, in design px from the start edge

    static void paint(Context context, Canvas c, Sky sky, float sun, int hijriDay, String view, boolean rtl) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        p.setShader(new LinearGradient(0, 0, 0, H, sky.window, new float[] {0, 0.4f, 0.68f, 0.86f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, W, H, p);
        p.setShader(null);
        boolean night = sun < 0;
        if (night) stars(c, p, sky, W, 250, 70, true);
        arc(c, p, sky, sun);
        if (!night) {
            double a = Math.PI * sun;
            float x = ARC_X - ARC_RX * (float) Math.cos(a), y = ARC_Y - ARC_RY * (float) Math.sin(a);
            glow(c, p, x, y, 130, sky.sun, 0.7f);
            p.setColor(sky.sun);
            c.drawCircle(x, y, 15, p);
        } else if (sky.occasion == Occasion.LAST_TEN) {
            rays(c, p);
        } else if (hijriDay <= 26) {
            moon(c, p, sky, hijriDay, 690, 140, 25, rtl);
        }
        scene(context, c, p, sky, view, true, rtl);
        wordsGround(c, p, sky, W / 2, 222, 340, 190);
        scene(context, c, p, sky, view, false, rtl);
        // A second, lower one over the landmarks' inner edges, for the line under the countdown.
        wordsGround(c, p, sky, W / 2, 226, 330, 84);
        if (sky.occasion == Occasion.RAMADAN) {
            float[][] at = {{128, 186, 1}, {188, 124, 1.15f}, {246, 90, 0.8f}, {W - 128, 186, 1}, {W - 188, 124, 1.15f}, {W - 246, 90, 0.8f}};
            for (float[] l : at) lantern(c, p, sky, l[0], crown(l[0]), l[1], l[2]);
        } else if (sky.occasion == Occasion.EID_FITR || sky.occasion == Occasion.EID_ADHA) {
            float[][] at = {{106, 208, 12}, {146, 150, 0}, {186, 196, 14}, {226, 112, 10}};
            for (int side = 0; side < 2; side++) for (int i = 0; i < 4; i++) {
                float x = side == 0 ? at[i][0] : W - at[i][0];
                hung(c, p, sky, x, crown(x), at[i][1], at[i][2], sky.inlay[i]);
            }
        }
    }

    /** The arch's own height at x: where things hang from. */
    private static float crown(float x) {
        return 258 - 244 * (float) Math.sin(Math.acos((W / 2 - x) / 398));
    }

    /** The day's road: dotted, and solid where the sun has been. */
    private static void arc(Canvas c, Paint p, Sky sky, float sun) {
        RectF oval = new RectF(ARC_X - ARC_RX, ARC_Y - ARC_RY, ARC_X + ARC_RX, ARC_Y + ARC_RY);
        p.setColor(0x66FFFFFF);
        if (Tokens.night) p.setColor(Sky.alpha(sky.light, 0.4f));
        for (int i = 0; i <= 96; i++) {
            double a = Math.PI * i / 96;
            c.drawCircle(ARC_X - ARC_RX * (float) Math.cos(a), ARC_Y - ARC_RY * (float) Math.sin(a), 1, p);
        }
        if (sun <= 0) return;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2.5f);
        float x = ARC_X - ARC_RX * (float) Math.cos(Math.PI * sun);
        p.setShader(new LinearGradient(oval.left, 0, Math.max(oval.left + 1, x), 0, Sky.alpha(sky.sun, 0.15f), sky.sun, Shader.TileMode.CLAMP));
        // The ellipse's own angle for the sun's place on it: arcs are measured in the circle it was stretched from.
        c.drawArc(oval, 180, 180 * sun, false, p);
        p.setShader(null);
        p.setStyle(Paint.Style.FILL);
    }

    static void glow(Canvas c, Paint p, float x, float y, float r, int color, float a) {
        p.setShader(new RadialGradient(x, y, r, new int[] {Sky.alpha(color, a), Sky.alpha(color, a * 0.34f), Sky.alpha(color, 0)},
            new float[] {0, 0.3f, 1}, Shader.TileMode.CLAMP));
        c.drawCircle(x, y, r, p);
        p.setShader(null);
    }

    /** The top of the sky again behind the words, fading out, so they read over the sunset too. */
    static void wordsGround(Canvas c, Paint p, Sky sky, float x, float y, float rx, float ry) {
        c.save();
        c.translate(x, y);
        c.scale(rx, ry);
        p.setShader(new RadialGradient(0, 0, 1, new int[] {Sky.alpha(sky.window[0], 0.7f), Sky.alpha(sky.window[0], 0.52f),
            Sky.alpha(sky.window[0], 0)}, new float[] {0, 0.55f, 1}, Shader.TileMode.CLAMP));
        c.drawCircle(0, 0, 1, p);
        p.setShader(null);
        c.restore();
    }

    static void stars(Canvas c, Paint p, Sky sky, float w, float h, int n, boolean words) {
        for (int i = 0; i < n; i++) {
            float x = (i * 197 + 61) % w, y = (i * 83 + 23) % h;
            if (words && x > 250 && x < 600) continue;   // the words
            p.setColor(Sky.alpha(Tokens.night ? sky.light : -1, 0.35f + 0.2f * (i % 3)));
            c.drawCircle(x, y, 1 + i % 3 * 0.5f, p);
        }
    }

    /** Laylat al-Qadr's light from above; no moon is up in these evenings. */
    private static void rays(Canvas c, Paint p) {
        int top = Tokens.night ? Sky.dim(0xFFDFE9FF) : 0xFFDFE9FF;
        float[][] ray = {{-250, 0.5f}, {-120, 0.35f}, {0, 0.5f}, {120, 0.35f}, {250, 0.5f}};
        for (float[] r : ray) {
            p.setShader(new LinearGradient(0, 0, 0, 380, Sky.alpha(top, 0.42f * r[1]), Sky.alpha(top, 0), Shader.TileMode.CLAMP));
            Path s = new Path();
            s.moveTo(W / 2 + r[0] * 0.1f, -20);
            s.lineTo(W / 2 + r[0] - 34, 380);
            s.lineTo(W / 2 + r[0] + 34, 380);
            s.close();
            c.drawPath(s, p);
        }
        p.setShader(null);
    }

    /** The moon as it stands on this Hijri day: lit on the right while it grows, on the left while it wanes. */
    static void moon(Canvas c, Paint p, Sky sky, int day, float x, float y, float r, boolean rtl) {
        double age = Math.max(2.6, day) / 29.53;
        float w = r * (float) Math.cos(2 * Math.PI * age);
        glow(c, p, x, y, r * (2.4f + 1.6f * (float) Math.sin(Math.PI * age)), sky.sun, 0.5f);
        c.save();
        c.translate(x, y);
        if (rtl) c.scale(-1, 1);          // the card is mirrored, the sky is not
        if (age > 0.5) c.scale(-1, 1);
        c.rotate(28);
        p.setColor(Sky.alpha(sky.ground, 0.35f));
        c.drawCircle(0, 0, r, p);
        Path lit = new Path();
        lit.arcTo(new RectF(-r, -r, r, r), -90, 180);
        float k = Math.max(0.5f, Math.abs(w));
        lit.arcTo(new RectF(-k, -r, k, r), 90, w > 0 ? -180 : 180);
        lit.close();
        p.setColor(sky.sun);
        c.drawPath(lit, p);
        c.restore();
    }

    /** The day's country; on an occasion with a place of its own, that place. rtl: the canvas is mirrored, and a country never is. */
    static void scene(Context context, Canvas c, Paint p, Sky sky, String view, boolean far, boolean rtl) {
        if (!sky.placed()) {
            c.save();
            if (rtl) c.scale(-1, 1, W / 2, 0);
            Views.draw(context, c, p, sky, view, far);
            c.restore();
            return;
        }
        boolean road = sky.occasion == Occasion.NEW_YEAR;
        if (far) {
            fill(c, p, road ? Scenes.DUNES_FAR : Scenes.RIDGE, Sky.mix(sky.window[2], sky.ground, road ? 0.6f : 0.28f), road ? 1 : 0.7f);
            return;
        }
        place(c, p, sky);
    }

    /** What stands on an occasion's horizon, also in the {@link Greeting}. */
    static void place(Canvas c, Paint p, Sky sky) {
        Occasion o = sky.occasion;
        if (o == Occasion.EID_ADHA) {
            fill(c, p, Scenes.HARAM, sky.ground, 1);
            fill(c, p, Scenes.HARAM_ARCHES, sky.window[3], 0.5f);
            fill(c, p, Scenes.KAABA, Tokens.SCENE_KAABA, 1);
            fill(c, p, Scenes.KAABA_SIDE, Tokens.SCENE_KAABA_SIDE, 1);
            fill(c, p, Scenes.KAABA_BAND, own(Tokens.SCENE_KAABA_BAND), 1);
            fill(c, p, Scenes.HARAM_GROUND, Sky.mix(sky.ground, 0xFF000000, 0.2f), 1);
        } else if (o == Occasion.MAWLID) {
            fill(c, p, Scenes.MADINAH, sky.ground, 1);
            fill(c, p, Scenes.GREEN_DOME, own(Tokens.SCENE_GREEN_DOME), 1);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(1.5f);
            fill(c, p, Scenes.GREEN_DOME_RIBS, own(Tokens.SCENE_GREEN_DOME_RIB), 1);
            p.setStyle(Paint.Style.FILL);
            fill(c, p, Scenes.FINIAL, own(Tokens.SCENE_KAABA_BAND), 1);
        } else {
            fill(c, p, Scenes.DUNES, sky.ground, 1);
        }
    }

    private static int own(int color) { return Tokens.night ? Sky.dim(color) : color; }

    static void fill(Canvas c, Paint p, String path, int color, float a) {
        p.setColor(Sky.alpha(color, a));
        c.drawPath(Scenes.path(path), p);
    }

    static void lantern(Canvas c, Paint p, Sky sky, float x, float from, float y, float k) {
        cord(c, p, sky, x, from, y);
        int light = own(Tokens.SCENE_LANTERN_LIGHT), body = own(Tokens.SCENE_LANTERN);
        glow(c, p, x, y + 22 * k, 46 * k, light, 0.6f);
        c.save();
        c.translate(x, y);
        c.scale(k, k);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.6f);
        p.setColor(sky.sun);
        c.drawCircle(0, -3, 4, p);
        for (String part : new String[] {Scenes.LANTERN_CAP, Scenes.LANTERN_GLASS, Scenes.LANTERN_BARS, Scenes.LANTERN_FOOT}) {
            if (!part.equals(Scenes.LANTERN_BARS)) {
                p.setStyle(Paint.Style.FILL);
                fill(c, p, part, part.equals(Scenes.LANTERN_GLASS) ? light : body, 1);
            }
            p.setStyle(Paint.Style.STROKE);
            fill(c, p, part, part.equals(Scenes.LANTERN_BARS) ? body : sky.sun, 1);
        }
        p.setStyle(Paint.Style.FILL);
        c.restore();
    }

    /** A star of radius r on its cord, or a crescent for r 0: the Eids. */
    static void hung(Canvas c, Paint p, Sky sky, float x, float from, float y, float r, int color) {
        cord(c, p, sky, x, from, y);
        if (r == 0) {
            Path s = new Path();
            s.addCircle(x, y + 12, 12, Path.Direction.CW);
            Path cut = new Path();
            cut.addCircle(x + 6, y + 9, 10, Path.Direction.CW);
            s.op(cut, Path.Op.DIFFERENCE);
            p.setColor(sky.sun);
            c.drawPath(s, p);
            return;
        }
        Path s = eight(x, y + r, r, 0);
        p.setColor(color);
        c.drawPath(s, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.5f);
        p.setColor(sky.sun);
        c.drawPath(s, p);
        p.setStyle(Paint.Style.FILL);
        c.drawPath(eight(x, y + r, r * 0.42f, 22.5), p);
    }

    private static void cord(Canvas c, Paint p, Sky sky, float x, float from, float y) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.4f);
        p.setColor(Sky.alpha(sky.sun, 0.68f));
        c.drawLine(x, from, x, y, p);
        p.setStyle(Paint.Style.FILL);
    }

    private static Path eight(float x, float y, float r, double turn) {
        Path s = new Path();
        for (int m = 0; m < 16; m++) {
            double a = Math.toRadians(m * 22.5 + turn), k = m % 2 == 0 ? r : r * 0.7654;
            float px = x + (float) (k * Math.cos(a)), py = y + (float) (k * Math.sin(a));
            if (m == 0) s.moveTo(px, py);
            else s.lineTo(px, py);
        }
        s.close();
        return s;
    }
}
