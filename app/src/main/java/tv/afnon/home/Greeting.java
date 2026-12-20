package tv.afnon.home;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The full-screen greeting that opens Ramadan and the two Eids: the whole dome in the occasion's colours, with the
 * wish in the opening at its crown. Over Home, once per occasion; any button closes it. Its picture is drawn on a
 * worker thread and goes with it.
 */
@SuppressLint("ViewConstructor")
final class Greeting extends FrameLayout {
    private static final float CX = 960, CY = 540, R = 352;

    Greeting(Screen s, Sky sky, PrayerDay day, Occasion o) {
        super(s);
        Text t = s.t;
        setAlpha(0);
        LinearLayout words = new LinearLayout(s);
        words.setOrientation(LinearLayout.VERTICAL);
        words.setGravity(Gravity.CENTER);
        words.setClipChildren(false);
        boolean ramadan = o == Occasion.RAMADAN;
        TextView wish = s.text(s.displayBold, t.ar ? (ramadan ? 118 : 142) : (ramadan ? 78 : 102), Tokens.PLASTER_100);
        wish.setText(t.greeting(o));
        TextView prayer = s.text(s.ui500, 31, Tokens.PLASTER_100);
        prayer.setText(t.greetingPrayer(o));
        TextView date = s.text(s.ui400, 25, Tokens.GOLD_200);
        date.setText(t.d(day.hijriDay + " " + t.hijriMonths()[day.hijriMonth] + " " + day.hijriYear + t.hijriSuffix()));
        for (TextView v : new TextView[] {wish, prayer, date}) {
            v.setGravity(Gravity.CENTER_HORIZONTAL);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.topMargin = Ui.ipx(v == wish ? 0 : v == prayer ? (t.ar ? 4 : 14) : 14);
            words.addView(v, lp);
        }
        Screen.lineHeight(wish, 1.15f);
        addView(words, new LayoutParams(-1, -1));

        TextView hint = s.text(s.ui400, 23, Tokens.PLASTER_100);
        hint.setText(t.greetingHint());
        hint.setPadding(Ui.ipx(30), Ui.ipx(12), Ui.ipx(30), Ui.ipx(12));
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(Sky.alpha(sky.shade, 0.82f));
        pill.setCornerRadius(Ui.px(30));
        hint.setBackground(pill);
        LayoutParams hlp = new LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        hlp.bottomMargin = Ui.ipx(44);
        addView(hint, hlp);

        new Thread(() -> {
            Bitmap b;
            try {
                b = picture(s, sky, Views.of(s, new java.util.Date()));
            } catch (OutOfMemoryError e) {
                b = null;
            }
            Bitmap done = b;
            post(() -> {
                if (done != null) setBackground(new BitmapDrawable(getResources(), done));
                else setBackgroundColor(sky.page[1]);
                animate().alpha(1).setDuration(Tokens.MOTION_OVERLAY_FADE_MS * 2).start();
            });
        }, "greeting").start();
    }

    static Bitmap picture(android.content.Context context, Sky sky, String view) {
        Bitmap b = Bitmap.createBitmap(Ui.ipx(1920), Ui.ipx(1080), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.scale(Ui.scale, Ui.scale);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        p.setShader(new LinearGradient(0, 0, 0, 1080, sky.page, new float[] {0, 0.45f, 1}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 1920, 1080, p);
        Dome.Zone z1 = new Dome.Zone(392, 64, 4), z2 = z1.next(18, 80, 5), z3 = z2.next(18, 96, 7);
        Dome.draw(c, CX, CY, new Dome.Zone[] {z1, z2, z3}, sky, new RectF(0, 0, 1920, 1080));
        p.setShader(new RadialGradient(CX, CY, 1100, new int[] {Sky.alpha(sky.shade, 0), Sky.alpha(sky.shade, 0), Sky.alpha(sky.shade, 0.88f)},
            new float[] {0, 0.3f, 1}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, 1920, 1080, p);

        // The opening at the crown, and the sky through it.
        Path eye = new Path();
        int n = 32;
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n, e = 2 * Math.PI * (i + 1) / n;
            WindowView.lobe(eye, CX + R * Math.cos(a), CY + R * Math.sin(a), CX + R * Math.cos(e), CY + R * Math.sin(e));
        }
        eye.close();
        c.save();
        c.clipPath(eye);
        p.setShader(new LinearGradient(0, CY - R, 0, CY + R, sky.window, new float[] {0, 0.45f, 0.74f, 0.92f}, Shader.TileMode.CLAMP));
        c.drawRect(CX - 400, CY - 400, CX + 400, CY + 400, p);
        p.setShader(null);
        if (sky.occasion == Occasion.EID_ADHA) {
            // Eid al-Adha is the Haram's, wherever the window is that day.
            c.save();
            c.translate(534, 480);
            WindowView.fill(c, p, Scenes.RIDGE, Sky.mix(sky.window[2], sky.ground, 0.28f), 0.7f);
            c.restore();
            p.setColor(sky.ground);
            c.drawRect(560, 794, 1360, 940, p);
            p.setColor(Sky.mix(sky.ground, 0xFF000000, 0.2f));
            c.drawRect(560, 829, 1360, 940, p);
            c.save();
            c.translate(189, 407);
            c.scale(1.1f, 1.1f);
            WindowView.place(c, p, sky);
            c.restore();
        } else {
            Vista.view(context, c, p, sky, view, CX - 341, 545, 0.8f, false);
        }
        c.save();
        c.translate(CX, CY);
        c.scale(330, 180);
        p.setShader(new RadialGradient(0, 0, 1, new int[] {Sky.alpha(sky.window[0], 0.7f), Sky.alpha(sky.window[0], 0.45f),
            Sky.alpha(sky.window[0], 0)}, new float[] {0, 0.6f, 1}, Shader.TileMode.CLAMP));
        c.drawCircle(0, 0, 1, p);
        p.setShader(null);
        c.restore();
        if (sky.occasion == Occasion.RAMADAN) {
            float[][] at = {{706, 352, 1.15f}, {778, 300, 1.4f}, {850, 256, 1}};
            for (float[] l : at) for (int side = 0; side < 2; side++) {
                float x = side == 0 ? l[0] : 1920 - l[0];
                WindowView.lantern(c, p, sky, x, crown(x), l[1], l[2]);
            }
        } else {
            float[][] at = {{690, 392, 16}, {745, 330, 0}, {802, 336, 19}, {860, 276, 14}};
            for (int i = 0; i < 4; i++) for (int side = 0; side < 2; side++) {
                float x = side == 0 ? at[i][0] : 1920 - at[i][0];
                WindowView.hung(c, p, sky, x, crown(x), at[i][1], at[i][2], sky.inlay[i]);
            }
        }
        c.restore();
        p.setStyle(Paint.Style.STROKE);
        c.save();
        c.translate(0, 2);
        p.setColor(0x8005060F);
        p.setStrokeWidth(9);
        c.drawPath(eye, p);
        c.restore();
        p.setColor(Sky.mix(sky.sun, Tokens.PLASTER_100, 0.2f));
        p.setStrokeWidth(3.5f);
        c.drawPath(eye, p);
        return b;
    }

    private static float crown(float x) {
        return CY - (float) Math.sqrt(Math.max(0, R * R - (x - CX) * (x - CX))) - 4;
    }

    @Override
    public boolean hasOverlappingRendering() {
        return false;   // the words fade with the picture; no extra layer for it
    }
}
