package tv.afnon.home;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/** Stroke icons on a 24px grid in the current colour, so they follow focus (README: Iconography). */
final class Icon extends View {
    static final int WIFI = 0, GEAR = 1, COMPASS = 2, BELL = 3, BACK = 4, STAR = 5, MIHRAB = 6, RADIO = 7, PLAY = 8, STOP = 9, MOON = 10,
        INPUT = 11, NIGHT = 12, SUN = 13,
        // The weather card; clear skies are SUN and MOON.
        CLOUD = 14, CLOUD_SUN = 15, CLOUD_MOON = 16, FOG = 17, RAIN = 18, SNOW = 19, STORM = 20,
        // Settings' sections, the cup beside it on Home, the Quran.
        COFFEE = 30, CLOCK = 31, GLOBE = 32, TV = 33, DOWN = 34, SLIDERS = 35, BOOK = 36, SHARE = 37, HEART = 38, CHECK = 39, GRID = 40;

    private int kind;
    private final float strokeOn24;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final android.graphics.Path path = new android.graphics.Path();

    Icon(Context c, int kind, float strokeOn24) {
        super(c);
        this.kind = kind;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        this.strokeOn24 = strokeOn24;
    }

    void setKind(int k) {
        if (kind == k) return;
        kind = k;
        invalidate();
    }

    void setColor(int color) {
        p.setColor(color);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        float k = getWidth() / 24f;
        p.setStrokeWidth(strokeOn24 * k);
        p.setStyle(Paint.Style.STROKE);
        if (kind == WIFI) {
            // M2 8.5a15 15 0 0 1 20 0 · M5 12a10 10 0 0 1 14 0 · M8.5 15.5a5 5 0 0 1 7 0 · dot at 12,19
            arc(c, k, 12, 19.68f, 15f);
            arc(c, k, 12, 19.14f, 10f);
            arc(c, k, 12, 19.07f, 5f);
            p.setStyle(Paint.Style.FILL);
            c.drawCircle(12 * k, 19 * k, 1.2f * k, p);
        } else if (kind == GEAR) {
            c.drawCircle(12 * k, 12 * k, 3.2f * k, p);
            c.drawCircle(12 * k, 12 * k, 7.5f * k, p);
            float[][] spokes = {{12, 1.8f, 12, 4.5f}, {12, 19.5f, 12, 22.2f}, {1.8f, 12, 4.5f, 12}, {19.5f, 12, 22.2f, 12},
                    {4.8f, 4.8f, 6.7f, 6.7f}, {17.3f, 17.3f, 19.2f, 19.2f}, {4.8f, 19.2f, 6.7f, 17.3f}, {17.3f, 6.7f, 19.2f, 4.8f}};
            for (float[] s : spokes) c.drawLine(s[0] * k, s[1] * k, s[2] * k, s[3] * k, p);
        } else if (kind == BELL) {
            // M6 16V11a6 6 0 0 1 12 0v5l1.5 2h-15z · M10 21h4
            path.reset();
            path.moveTo(6 * k, 16 * k);
            path.lineTo(6 * k, 11 * k);
            r.set(6 * k, 5 * k, 18 * k, 17 * k);
            path.arcTo(r, 180, 180);
            path.lineTo(18 * k, 16 * k);
            path.lineTo(19.5f * k, 18 * k);
            path.lineTo(4.5f * k, 18 * k);
            path.close();
            c.drawPath(path, p);
            c.drawLine(10 * k, 21 * k, 14 * k, 21 * k, p);
        } else if (kind == STAR) {
            // M12 3l2.6 5.6 6 .7-4.5 4.1 1.2 6L12 16.4 6.7 19.4l1.2-6L3.4 9.3l6-.7z, filled.
            float[] pts = {12, 3, 14.6f, 8.6f, 20.6f, 9.3f, 16.1f, 13.4f, 17.3f, 19.4f, 12, 16.4f, 6.7f, 19.4f, 7.9f, 13.4f, 3.4f, 9.3f, 9.4f, 8.6f};
            path.reset();
            path.moveTo(pts[0] * k, pts[1] * k);
            for (int i = 2; i < pts.length; i += 2) path.lineTo(pts[i] * k, pts[i + 1] * k);
            path.close();
            p.setStyle(Paint.Style.FILL);
            c.drawPath(path, p);
        } else if (kind == MIHRAB) {
            // The window: five lobes on straight jambs.
            path.reset();
            path.moveTo(5 * k, 21.5f * k);
            path.lineTo(5 * k, 10.5f * k);
            for (int i = 0; i < 5; i++) {
                double a = Math.PI * i / 5, b = Math.PI * (i + 1) / 5;
                WindowView.lobe(path, (12 - 7 * Math.cos(a)) * k, (10.5 - 7.4 * Math.sin(a)) * k, (12 - 7 * Math.cos(b)) * k, (10.5 - 7.4 * Math.sin(b)) * k);
            }
            path.lineTo(19 * k, 21.5f * k);
            path.close();
            c.drawPath(path, p);
        } else if (kind == GRID) {
            for (int i = 0; i < 4; i++) {
                float x = 3 + (i % 2) * 10.5f, y = 3 + (i / 2) * 10.5f;
                r.set(x * k, y * k, (x + 7.5f) * k, (y + 7.5f) * k);
                c.drawRoundRect(r, 2.2f * k, 2.2f * k, p);
            }
        } else if (kind == RADIO) {
            // A broadcast: a dot with two waves on each side.
            p.setStyle(Paint.Style.FILL);
            c.drawCircle(12 * k, 12 * k, 1.8f * k, p);
            p.setStyle(Paint.Style.STROKE);
            for (float rad : new float[] {5f, 9f}) {
                r.set((12 - rad) * k, (12 - rad) * k, (12 + rad) * k, (12 + rad) * k);
                c.drawArc(r, -40, 80, false, p);
                c.drawArc(r, 140, 80, false, p);
            }
        } else if (kind == PLAY) {
            // A filled triangle pointing to the reading direction's end, as media players do in either language.
            path.reset();
            path.moveTo(8 * k, 5 * k);
            path.lineTo(19 * k, 12 * k);
            path.lineTo(8 * k, 19 * k);
            path.close();
            p.setStyle(Paint.Style.FILL);
            c.drawPath(path, p);
        } else if (kind == STOP) {
            p.setStyle(Paint.Style.FILL);
            r.set(6.5f * k, 6.5f * k, 17.5f * k, 17.5f * k);
            c.drawRoundRect(r, 2 * k, 2 * k, p);
        } else if (kind == MOON) {
            // A crescent: screen off, the night look.
            path.reset();
            r.set(4 * k, 4 * k, 20 * k, 20 * k);
            path.addCircle(12 * k, 12 * k, 8 * k, android.graphics.Path.Direction.CW);
            android.graphics.Path cut = new android.graphics.Path();
            cut.addCircle(16 * k, 9 * k, 7 * k, android.graphics.Path.Direction.CW);
            path.op(cut, android.graphics.Path.Op.DIFFERENCE);
            p.setStyle(Paint.Style.FILL);
            c.drawPath(path, p);
        } else if (kind == NIGHT) {
            // Night mode is off: a full moon with three craters and a small four-point star, unlike MOON's
            // filled crescent (screen off). Circle at 13.5,13.5 r7.2; star M4.8 2 L5.6 4.4 L8 5.2 … Z.
            c.drawCircle(13.5f * k, 13.5f * k, 7.2f * k, p);
            p.setStyle(Paint.Style.FILL);
            c.drawCircle(11.2f * k, 11.8f * k, 1.4f * k, p);
            c.drawCircle(15.6f * k, 16.2f * k, 1f * k, p);
            c.drawCircle(16.3f * k, 11f * k, 0.7f * k, p);
            float[] pts = {4.8f, 2, 5.6f, 4.4f, 8, 5.2f, 5.6f, 6, 4.8f, 8.4f, 4, 6, 1.6f, 5.2f, 4, 4.4f};
            path.reset();
            path.moveTo(pts[0] * k, pts[1] * k);
            for (int i = 2; i < pts.length; i += 2) path.lineTo(pts[i] * k, pts[i + 1] * k);
            path.close();
            c.drawPath(path, p);
        } else if (kind == SUN) {
            // Night mode is on: a sun (circle r4.2 and eight rays) turns it back to day.
            c.drawCircle(12 * k, 12 * k, 4.2f * k, p);
            float[][] rays = {{12, 2.5f, 12, 5}, {12, 19, 12, 21.5f}, {2.5f, 12, 5, 12}, {19, 12, 21.5f, 12},
                    {5.3f, 5.3f, 7, 7}, {17, 17, 18.7f, 18.7f}, {5.3f, 18.7f, 7, 17}, {17, 7, 18.7f, 5.3f}};
            for (float[] s : rays) c.drawLine(s[0] * k, s[1] * k, s[2] * k, s[3] * k, p);
        } else if (kind >= COFFEE) {
            more(c, k);
        } else if (kind >= CLOUD) {
            weather(c, k);
        } else if (kind == INPUT) {
            // A screen on its stand with an arrow coming down into it: a source to switch to.
            r.set(3 * k, 4 * k, 21 * k, 17 * k);
            c.drawRoundRect(r, 2 * k, 2 * k, p);
            c.drawLine(8 * k, 21 * k, 16 * k, 21 * k, p);
            c.drawLine(12 * k, 7 * k, 12 * k, 13.5f * k, p);
            c.drawLine(9 * k, 10.5f * k, 12 * k, 13.5f * k, p);
            c.drawLine(15 * k, 10.5f * k, 12 * k, 13.5f * k, p);
        } else if (kind == BACK) {
            // M15 5l-7 7 7 7: points to the start side, so it mirrors in Arabic.
            boolean flip = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
            float a = flip ? 24 - 15 : 15, b = flip ? 24 - 8 : 8;
            c.drawLine(a * k, 5 * k, b * k, 12 * k, p);
            c.drawLine(b * k, 12 * k, a * k, 19 * k, p);
        } else {
            c.drawCircle(12 * k, 12 * k, 9 * k, p);
            c.drawLine(12 * k, 12 * k, 15.5f * k, 5.5f * k, p);
            c.drawLine(12 * k, 12 * k, 8.5f * k, 18.5f * k, p);
        }
    }

    private void more(Canvas c, float k) {
        path.reset();
        if (kind == COFFEE) {
            // The cup, its handle and two threads of steam.
            path.moveTo(4 * k, 10 * k);
            path.lineTo(17 * k, 10 * k);
            path.lineTo(17 * k, 15 * k);
            path.arcTo(new RectF(7 * k, 10 * k, 17 * k, 20 * k), 0, 90);
            path.lineTo(9 * k, 20 * k);
            path.arcTo(new RectF(4 * k, 10 * k, 14 * k, 20 * k), 90, 90);
            path.close();
            path.moveTo(17 * k, 11.5f * k);
            path.lineTo(18.2f * k, 11.5f * k);
            path.arcTo(new RectF(15.6f * k, 11.5f * k, 20.8f * k, 16.7f * k), -90, 180);
            path.lineTo(16.6f * k, 16.7f * k);
            for (float x : new float[] {8.5f, 12.5f}) {
                path.moveTo(x * k, 7.2f * k);
                path.cubicTo((x - 1.6f) * k, 5.6f * k, (x + 1.6f) * k, 4.8f * k, x * k, 3 * k);
            }
            c.drawPath(path, p);
        } else if (kind == CLOCK) {
            c.drawCircle(12 * k, 12 * k, 9 * k, p);
            path.moveTo(12 * k, 6.5f * k);
            path.lineTo(12 * k, 12 * k);
            path.lineTo(15.8f * k, 14.2f * k);
            c.drawPath(path, p);
        } else if (kind == GLOBE) {
            c.drawCircle(12 * k, 12 * k, 9 * k, p);
            r.set(8 * k, 3 * k, 16 * k, 21 * k);
            c.drawOval(r, p);
            c.drawLine(3 * k, 12 * k, 21 * k, 12 * k, p);
        } else if (kind == TV) {
            r.set(3 * k, 5 * k, 21 * k, 17.5f * k);
            c.drawRoundRect(r, 2 * k, 2 * k, p);
            c.drawLine(8.5f * k, 21 * k, 15.5f * k, 21 * k, p);
        } else if (kind == DOWN) {
            c.drawLine(12 * k, 4 * k, 12 * k, 14.5f * k, p);
            c.drawLine(7.5f * k, 10.2f * k, 12 * k, 14.5f * k, p);
            c.drawLine(16.5f * k, 10.2f * k, 12 * k, 14.5f * k, p);
            c.drawLine(5 * k, 19.5f * k, 19 * k, 19.5f * k, p);
        } else if (kind == SLIDERS) {
            float[][] s = {{7, 15.5f}, {12, 8.5f}, {17, 13.5f}};
            for (float[] q : s) {
                c.drawLine(4 * k, q[0] * k, (q[1] - 2) * k, q[0] * k, p);
                c.drawCircle(q[1] * k, q[0] * k, 2 * k, p);
                c.drawLine((q[1] + 2) * k, q[0] * k, 20 * k, q[0] * k, p);
            }
        } else if (kind == BOOK) {
            for (int side = -1; side <= 1; side += 2) {
                path.moveTo(12 * k, 6.5f * k);
                path.quadTo((12 + side * 4) * k, 3.8f * k, (12 + side * 9) * k, 5 * k);
                path.lineTo((12 + side * 9) * k, 18 * k);
                path.quadTo((12 + side * 4) * k, 16.8f * k, 12 * k, 19.5f * k);
            }
            path.moveTo(12 * k, 6.5f * k);
            path.lineTo(12 * k, 19.5f * k);
            c.drawPath(path, p);
        } else if (kind == SHARE) {
            c.drawLine(8 * k, 11 * k, 16 * k, 6.5f * k, p);
            c.drawLine(8 * k, 13 * k, 16 * k, 17.5f * k, p);
            c.drawCircle(6 * k, 12 * k, 2.4f * k, p);
            c.drawCircle(18 * k, 5.5f * k, 2.4f * k, p);
            c.drawCircle(18 * k, 18.5f * k, 2.4f * k, p);
        } else if (kind == HEART) {
            path.moveTo(12 * k, 20 * k);
            path.cubicTo(2 * k, 13 * k, 3.5f * k, 4.5f * k, 8 * k, 4.5f * k);
            path.cubicTo(10 * k, 4.5f * k, 11.4f * k, 6 * k, 12 * k, 7.4f * k);
            path.cubicTo(12.6f * k, 6 * k, 14 * k, 4.5f * k, 16 * k, 4.5f * k);
            path.cubicTo(20.5f * k, 4.5f * k, 22 * k, 13 * k, 12 * k, 20 * k);
            path.close();
            c.drawPath(path, p);
        } else {
            path.moveTo(5.5f * k, 12.5f * k);
            path.lineTo(10 * k, 17 * k);
            path.lineTo(18.5f * k, 7.5f * k);
            c.drawPath(path, p);
        }
    }

    /** A cloud, with the sun or moon behind it or what falls from it below. */
    private void weather(Canvas c, float k) {
        boolean behind = kind == CLOUD_SUN || kind == CLOUD_MOON;
        // Lower when something shows above it, higher when something falls from it.
        float y = behind ? 2.5f : kind == CLOUD ? 0.5f : -3f;
        // M7 18 a4 4 0 0 1 0-8 (left) · a5.5 crown · a3.5 (right) · base
        path.reset();
        path.moveTo(7 * k, (18 + y) * k);
        r.set(3 * k, (10 + y) * k, 11 * k, (18 + y) * k);
        path.arcTo(r, 90, 165);
        r.set(6 * k, (5.5f + y) * k, 16.6f * k, (16.1f + y) * k);
        path.arcTo(r, 200, 135);
        r.set(13.4f * k, (10.6f + y) * k, 20.8f * k, (18 + y) * k);
        path.arcTo(r, 285, 165);
        path.close();
        c.drawPath(path, p);
        if (kind == CLOUD_SUN) {
            r.set(13.2f * k, 3.2f * k, 20.2f * k, 10.2f * k);
            c.drawArc(r, 190, 215, false, p);
            float[][] rays = {{16.7f, 0.6f, 16.7f, 1.2f}, {22.2f, 6.7f, 22.8f, 6.7f}, {20.8f, 2.6f, 21.2f, 2.2f}, {12.6f, 2.6f, 12.2f, 2.2f}};
            for (float[] s : rays) c.drawLine(s[0] * k, s[1] * k, s[2] * k, s[3] * k, p);
        } else if (kind == CLOUD_MOON) {
            path.reset();
            path.moveTo(15.2f * k, 5.2f * k);
            path.quadTo(15.4f * k, 3 * k, 17.2f * k, 1.8f * k);
            path.quadTo(16.8f * k, 6.4f * k, 22 * k, 7.4f * k);
            path.quadTo(21.4f * k, 9.4f * k, 19.8f * k, 10.4f * k);
            c.drawPath(path, p);
        } else if (kind == FOG) {
            c.drawLine(4 * k, 18.6f * k, 20 * k, 18.6f * k, p);
            c.drawLine(7 * k, 22 * k, 17 * k, 22 * k, p);
        } else if (kind == RAIN) {
            for (float x : new float[] {8, 12.5f, 17}) c.drawLine(x * k, 18.4f * k, (x - 1.4f) * k, 22 * k, p);
        } else if (kind == SNOW) {
            p.setStyle(Paint.Style.FILL);
            for (float x : new float[] {7.5f, 12, 16.5f}) c.drawCircle(x * k, (x == 12 ? 21.6f : 19) * k, 1.2f * k, p);
        } else if (kind == STORM) {
            path.reset();
            path.moveTo(13 * k, 16.6f * k);
            path.lineTo(10.4f * k, 19.8f * k);
            path.lineTo(13.6f * k, 19.8f * k);
            path.lineTo(11.2f * k, 23 * k);
            c.drawPath(path, p);
        }
    }

    /** A Wi-Fi wave: the upper part of a circle centred below the dot. */
    private void arc(Canvas c, float k, float cx, float cy, float radius) {
        r.set((cx - radius) * k, (cy - radius) * k, (cx + radius) * k, (cy + radius) * k);
        c.drawArc(r, 225, 90, false, p);
    }
}
