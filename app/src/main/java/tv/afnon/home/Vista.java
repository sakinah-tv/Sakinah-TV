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

/**
 * The large pictures of the day's view, in design px: the call's round opening in the dome and the screensaver's whole
 * screen, and what they share with the windows. Drawn off the UI thread by whoever shows them.
 */
final class Vista {
    private Vista() {}

    /** The call's opening. */
    static final float EYE_X = 960, EYE_Y = 468, EYE_R = 396;

    /** A lobed arch on straight jambs down to foot, or a whole ring for foot 0. */
    static void lobes(Path p, float cx, float cy, float rx, float ry, int n, float foot) {
        boolean ring = foot == 0;
        if (!ring) {
            p.moveTo(cx - rx, foot);
            p.lineTo(cx - rx, cy);
        }
        double turn = ring ? 2 * Math.PI : Math.PI;
        for (int i = 0; i < n; i++) {
            double a = turn * i / n, b = turn * (i + 1) / n;
            WindowView.lobe(p, cx - rx * Math.cos(a), cy - ry * Math.sin(a), cx - rx * Math.cos(b), cy - ry * Math.sin(b));
        }
        if (!ring) p.lineTo(cx + rx, foot);
        p.close();
    }

    static void outline(Canvas c, Paint line, Path arch, Sky sky, int state, float k) {
        line.setStyle(Paint.Style.STROKE);
        line.setShader(null);
        line.setColor(0x7305060F);
        line.setStrokeWidth(7 * k);
        c.translate(0, 2 * k);
        c.drawPath(arch, line);
        c.translate(0, -2 * k);
        line.setColor(state == Screen.Arch.APPROACHING ? Tokens.GOLD_200 : state == Screen.Arch.FOCUSED ? Tokens.PLASTER_100
            : Sky.mix(sky.sun, Tokens.PLASTER_100, 0.2f));
        line.setStrokeWidth((state == Screen.Arch.APPROACHING ? 6 : state == Screen.Arch.FOCUSED ? 4 : 2.6f) * k);
        c.drawPath(arch, line);
    }

    static void sky(Canvas c, Paint p, Sky sky, float w, float h) {
        p.setShader(new LinearGradient(0, 0, 0, h, sky.window, new float[] {0, 0.45f, 0.72f, 0.9f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, h, p);
        p.setShader(null);
    }

    /** The whole 852×408 view with its corner at (x, y), and its ground to the foot of the picture. */
    static void view(Context context, Canvas c, Paint p, Sky sky, String view, float x, float y, float k, boolean rtl) {
        c.save();
        c.translate(x, y);
        c.scale(k, k);
        WindowView.scene(context, c, p, sky, view, true, rtl);
        WindowView.scene(context, c, p, sky, view, false, rtl);
        p.setColor(Sky.mix(sky.ground, 0xFF000000, 0.25f));
        c.drawRect(-400, WindowView.H - 1, WindowView.W + 400, WindowView.H + 400, p);
        c.restore();
    }

    /** One country as a small picture w by h px, its sky and the whole view. */
    static void card(Context context, Canvas c, int w, int h, Sky sky, String view) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        Path round = new Path();
        round.addRoundRect(0, 0, w, h, Ui.px(14), Ui.px(14), Path.Direction.CW);
        c.clipPath(round);
        sky(c, p, sky, w, h);
        float k = w / WindowView.W;
        view(context, c, p, sky, view, 0, h - WindowView.H * k, k, false);
    }

    /** The call: the dome round an opening, with the day's view in it. */
    static Bitmap eye(Context context, Sky sky, String view, int hijriDay, boolean up) {
        Bitmap b = Bitmap.createBitmap(Ui.ipx(1920), Ui.ipx(1080), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.scale(Ui.scale, Ui.scale);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        p.setShader(new LinearGradient(0, 0, 0, 1080, sky.page, new float[] {0, 0.45f, 1}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 1920, 1080, p);
        Dome.Zone z1 = new Dome.Zone(EYE_R + 42, 72, 4), z2 = z1.next(18, 88, 5), z3 = z2.next(18, 104, 7);
        Dome.draw(c, EYE_X, EYE_Y, new Dome.Zone[] {z1, z2, z3}, sky, new RectF(0, 0, 1920, 1080));
        p.setColor(-1);
        p.setShader(new RadialGradient(EYE_X, EYE_Y, 1150, new int[] {Sky.alpha(sky.shade, 0.1f), Sky.alpha(sky.shade, 0.25f),
            Sky.alpha(sky.shade, 0.92f)}, new float[] {0, 0.35f, 1}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 1920, 1080, p);

        Path eye = new Path();
        lobes(eye, EYE_X, EYE_Y, EYE_R, EYE_R, 32, 0);
        c.save();
        c.clipPath(eye);
        c.translate(EYE_X - 430, EYE_Y - 430);
        p.setColor(-1);
        sky(c, p, sky, 860, 860);
        if (!up) {
            WindowView.stars(c, p, sky, 860, 520, 120, false);
            if (hijriDay <= 26 && sky.occasion != Occasion.LAST_TEN) WindowView.moon(c, p, sky, hijriDay, 676, 470, 26, false);
        }
        view(context, c, p, sky, view, 4, 398, 1, false);
        WindowView.wordsGround(c, p, sky, 430, 330, 400, 290);
        c.restore();
        outline(c, p, eye, sky, Screen.Arch.APPROACHING, 1);
        return b;
    }

    /** The screensaver: the view across the whole screen, dimmed, the words' places dark. */
    static Bitmap wide(Context context, Sky sky, String view, int hijriDay, boolean up) {
        Bitmap b = Bitmap.createBitmap(Ui.ipx(1920), Ui.ipx(1080), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.scale(Ui.scale, Ui.scale);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        sky(c, p, sky, 1920, 1080);
        if (!up) {
            WindowView.stars(c, p, sky, 1920, 640, 120, false);
            if (hijriDay <= 26 && sky.occasion != Occasion.LAST_TEN) WindowView.moon(c, p, sky, hijriDay, 1480, 230, 50, false);
        }
        view(context, c, p, sky, view, -12, 1080 - WindowView.H * 2.28f + 40, 2.28f, false);
        p.setColor(0x6B02030A);
        c.drawRect(0, 0, 1920, 1080, p);
        p.setColor(-1);
        p.setShader(new LinearGradient(0, 780, 0, 1000, 0x0003040E, 0xE603040E, Shader.TileMode.CLAMP));
        c.drawRect(0, 780, 1920, 1080, p);
        p.setShader(null);
        return b;
    }
}
