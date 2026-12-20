package tv.afnon.installer;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;

/**
 * The window of the TV app's Home (its WindowView), at sunset: the lobed arch, and through it the country of the day.
 * The drawings are the TV app's own, assets/views.txt, copied into this app as it is built (views/pen.mjs has the
 * format), and the day is counted the same way, so the phone and the TV show the same place.
 */
final class Window {
    private Window() {}

    static final float W = 852, H = 408;
    /** The TV's Maghrib: the sky from the top down, the ground, the sun. */
    private static final int[] SKY = {0xff101638, 0xff3b3566, 0xff8c4f6c, 0xffe08a62};
    private static final int GROUND = 0xff14132e, SUN = 0xffffcf9a, PLASTER = 0xffefe7d6, LAMP = 0xffffc873;
    private static final float LEFT = 0.4f;
    static final int LINE = mix(SUN, PLASTER, 0.2f);

    /** Straight jambs, then 21 lobes over an elliptical arch. */
    static Path lobes() {
        Path p = new Path();
        p.moveTo(28, H);
        p.lineTo(28, 262);
        int n = 21;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * i / n, b = Math.PI * (i + 1) / n;
            double ax = W / 2 - 398 * Math.cos(a), ay = 262 - 244 * Math.sin(a), bx = W / 2 - 398 * Math.cos(b), by = 262 - 244 * Math.sin(b);
            double l = Math.hypot(bx - ax, by - ay), r = l * 0.56, up = Math.sqrt(r * r - l * l / 4);
            double cx = (ax + bx) / 2 - (by - ay) / l * up, cy = (ay + by) / 2 + (bx - ax) / l * up;
            p.arcTo(new RectF((float) (cx - r), (float) (cy - r), (float) (cx + r), (float) (cy + r)),
                    (float) Math.toDegrees(Math.atan2(ay - cy, ax - cx)), (float) Math.toDegrees(2 * Math.asin(l / 2 / r)));
        }
        p.lineTo(W - 28, H);
        return p;
    }

    /** The view through it, s screen px to a unit, with a quiet ground behind what Hero draws on it. */
    static Bitmap picture(Context context, float s) {
        Bitmap b = Bitmap.createBitmap(Math.max(1, Math.round(W * s)), Math.max(1, Math.round(H * s)), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        c.scale(s, s);
        Path arch = lobes();
        arch.close();
        c.clipPath(arch);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        p.setShader(new LinearGradient(0, 0, 0, H, SKY, new float[] {0, 0.4f, 0.68f, 0.86f}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, W, H, p);
        List<String> lines = read(context);
        draw(c, p, lines, " far");
        draw(c, p, lines, " near");
        p.setStyle(Paint.Style.FILL);
        p.setShader(new RadialGradient(W / 2, 190, 250, new int[] {0xd9101638, 0xb3101638, 0x00101638},
                new float[] {0, 0.5f, 1}, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, W, H, p);
        return b;
    }

    private static List<String> read(Context context) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(context.getAssets().open("views.txt"), StandardCharsets.UTF_8))) {
            for (String line; (line = in.readLine()) != null; ) lines.add(line);
        } catch (IOException ignored) {
            // The sky alone, then.
        }
        return lines;
    }

    private static void draw(Canvas c, Paint p, List<String> lines, String layer) {
        List<String> ids = new ArrayList<>();
        for (String line : lines) if (line.startsWith("# ")) ids.add(line.substring(2, line.indexOf('|')));
        if (ids.isEmpty()) return;
        long now = System.currentTimeMillis();
        long day = Math.floorDiv(now + TimeZone.getDefault().getOffset(now), 86400000L);
        String head = "@ " + ids.get((int) Math.floorMod(day, (long) ids.size())) + layer;
        p.setShader(null);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        for (int i = lines.indexOf(head) + 1; i > 0 && i < lines.size() && !lines.get(i).startsWith("@ "); i++) {
            String[] w = lines.get(i).split(" ");
            if (w[0].equals("c")) {
                p.setColor(colour(w));
                continue;
            }
            boolean fill = w[0].equals("f");
            p.setStyle(fill ? Paint.Style.FILL : Paint.Style.STROKE);
            p.setStrokeWidth(fill ? 0 : Float.parseFloat(w[1]));
            c.drawPath(path(w, fill ? 1 : 2), p);
        }
    }

    private static Path path(String[] w, int i) {
        Path p = new Path();
        float[] v = new float[6];
        while (i < w.length) {
            char op = w[i++].charAt(0);
            int n = op == 'M' || op == 'L' ? 2 : op == 'Q' ? 4 : op == 'Z' ? 0 : 6;
            for (int k = 0; k < n; k++) v[k] = Float.parseFloat(w[i++]);
            if (op == 'M') p.moveTo(v[0], v[1]);
            else if (op == 'L') p.lineTo(v[0], v[1]);
            else if (op == 'Q') p.quadTo(v[0], v[1], v[2], v[3]);
            else if (op == 'C') p.cubicTo(v[0], v[1], v[2], v[3], v[4], v[5]);
            else if (op == 'E') {
                RectF box = new RectF(v[0] - v[2], v[1] - v[3], v[0] + v[2], v[1] + v[3]);
                if (v[5] >= 360) p.addOval(box, Path.Direction.CW);
                else p.arcTo(box, v[4], v[5]);
            } else p.close();
        }
        return p;
    }

    /** As the TV's Views.colour, at its Maghrib. */
    private static int colour(String[] w) {
        float a = Float.parseFloat(w[w.length - 1]), t = w.length > 3 ? Float.parseFloat(w[w.length - 2]) : 0;
        switch (w[1]) {
            case "own": return alpha(mix(GROUND, 0xff000000 | Integer.parseInt(w[2], 16), Math.min(1, LEFT * t)), a);
            case "ground": return alpha(mix(GROUND, 0xff000000, t), a);
            case "sky": return alpha(mix(SKY[Integer.parseInt(w[2])], GROUND, t), a);
            case "snow": return alpha(mix(SKY[2], SUN, t), a);
            case "lamp": return alpha(LAMP, 0.85f * a);
            case "light": return alpha(SUN, a);
            default: return alpha(PLASTER, a);
        }
    }

    private static int mix(int a, int b, float t) {
        return Color.rgb(Math.round(Color.red(a) + (Color.red(b) - Color.red(a)) * t),
                Math.round(Color.green(a) + (Color.green(b) - Color.green(a)) * t),
                Math.round(Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t));
    }

    private static int alpha(int c, float a) {
        return (c & 0xffffff) | (Math.round(255 * Math.min(1, a)) << 24);
    }
}
