package tv.afnon.home;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

/**
 * The countries in the window: a different one each day, or the one chosen in Settings (pref view). They are drawn in
 * views/ and shipped as text, assets/views.txt, which the site and the phone app read too; views/pen.mjs has the format.
 * Every colour follows the hour, like the sky's. Safe on any thread.
 */
final class Views {
    private Views() {}

    /** How much of a real colour is left at each hour, Fajr to Isha; the rest is the skyline's. */
    private static final float[] LEFT = {0.34f, 0.8f, 0.5f, 0.4f, 0.26f};

    /** id, then landmark, city, country and fact in English, Arabic, Spanish and French; in the order they come round. */
    private static final Map<String, String[]> words = new LinkedHashMap<>();
    /** "id far" and "id near", as their lines. */
    private static final Map<String, List<String>> text = new HashMap<>();
    private static final Map<String, Layer> layers = new HashMap<>();

    /** One drawing, ready: colours stay as words until the hour is known. */
    private static final class Layer {
        final List<Path> paths = new ArrayList<>();
        final List<String[]> colours = new ArrayList<>();
        /** Stroke width, or 0 to fill. */
        final List<Float> widths = new ArrayList<>();
    }

    private static synchronized void load(Context c) {
        if (!words.isEmpty()) return;
        try (BufferedReader in = new BufferedReader(new InputStreamReader(c.getAssets().open("views.txt"), StandardCharsets.UTF_8))) {
            List<String> part = null;
            for (String line; (line = in.readLine()) != null; ) {
                if (line.startsWith("# ")) {
                    String[] w = line.substring(2).split("\\|");
                    words.put(w[0], w);
                } else if (line.startsWith("@ ")) text.put(line.substring(2), part = new ArrayList<>());
                else if (part != null) part.add(line);
            }
        } catch (IOException e) {
            throw new IllegalStateException("views.txt", e);   // it is inside the app
        }
    }

    static String[] all(Context c) {
        load(c);
        return words.keySet().toArray(new String[0]);
    }

    /** The view of a day: the chosen country, else the next one round. */
    static String of(Context c, Date now) {
        load(c);
        String choice = Prefs.view(c);
        if (words.containsKey(choice)) return choice;
        long day = Math.floorDiv(now.getTime() + TimeZone.getDefault().getOffset(now.getTime()), 86400000L);
        return all(c)[(int) Math.floorMod(day, (long) words.size())];
    }

    static String place(Context c, Text t, String id) { return word(c, t, id, 1); }
    static String city(Context c, Text t, String id) { return word(c, t, id, 2); }
    static String country(Context c, Text t, String id) { return word(c, t, id, 3); }
    static String fact(Context c, Text t, String id) { return t.d(word(c, t, id, 4)); }

    private static String word(Context c, Text t, String id, int i) {
        load(c);
        return words.get(id)[i + (t.ar ? 4 : t.es ? 8 : t.fr ? 12 : 0)];
    }

    // ---------------------------------------------------------------- drawing

    /** Draws a view's far or near layer on the 852×408 window of the canvas's current transform. */
    static void draw(Context context, Canvas c, Paint p, Sky sky, String id, boolean far) {
        Layer l = layer(context, id + (far ? " far" : " near"));
        p.setShader(null);
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
        String[] last = null;
        for (int i = 0; i < l.paths.size(); i++) {
            String[] w = l.colours.get(i);
            if (w != last) p.setColor(colour(sky, last = w));
            float width = l.widths.get(i);
            p.setStyle(width == 0 ? Paint.Style.FILL : Paint.Style.STROKE);
            p.setStrokeWidth(width);
            c.drawPath(l.paths.get(i), p);
        }
        p.setStyle(Paint.Style.FILL);
        p.setStrokeCap(Paint.Cap.BUTT);
        p.setStrokeJoin(Paint.Join.MITER);
    }

    private static synchronized Layer layer(Context c, String key) {
        load(c);
        Layer l = layers.get(key);
        if (l != null) return l;
        if (layers.size() >= 4) layers.clear();   // today's, and one being looked at in Settings
        l = new Layer();
        String[] colour = null;
        for (String line : text.get(key)) {
            String[] w = line.split(" ");
            if (w[0].equals("c")) {
                colour = w;
                continue;
            }
            boolean fill = w[0].equals("f");
            l.colours.add(colour);
            l.widths.add(fill ? 0f : Float.parseFloat(w[1]));
            l.paths.add(path(w, fill ? 1 : 2));
        }
        layers.put(key, l);
        return l;
    }

    private static Path path(String[] w, int i) {
        Path p = new Path();
        float[] v = new float[6];
        while (i < w.length) {
            char op = w[i++].charAt(0);
            int n = op == 'M' || op == 'L' ? 2 : op == 'Q' ? 4 : op == 'Z' ? 0 : 6;
            for (int k = 0; k < n; k++) v[k] = Float.parseFloat(w[i++]);
            switch (op) {
                case 'M': p.moveTo(v[0], v[1]); break;
                case 'L': p.lineTo(v[0], v[1]); break;
                case 'Q': p.quadTo(v[0], v[1], v[2], v[3]); break;
                case 'C': p.cubicTo(v[0], v[1], v[2], v[3], v[4], v[5]); break;
                case 'E': {
                    RectF box = new RectF(v[0] - v[2], v[1] - v[3], v[0] + v[2], v[1] + v[3]);
                    if (v[5] >= 360) p.addOval(box, Path.Direction.CW);
                    else p.arcTo(box, v[4], v[5]);
                    break;
                }
                default: p.close();
            }
        }
        return p;
    }

    private static int colour(Sky s, String[] w) {
        float a = Float.parseFloat(w[w.length - 1]), t = w.length > 3 ? Float.parseFloat(w[w.length - 2]) : 0;
        switch (w[1]) {
            case "own": return Sky.alpha(own(Sky.mix(s.ground, 0xFF000000 | Integer.parseInt(w[2], 16), Math.min(1, LEFT[s.hour] * t))), a);
            case "ground": return Sky.alpha(Sky.mix(s.ground, 0xFF000000, t), a);
            case "sky": return Sky.alpha(Sky.mix(s.window[Integer.parseInt(w[2])], s.ground, t), a);
            case "snow": return Sky.alpha(Sky.mix(s.window[2], s.light, t), a);
            case "lamp": return s.hour == Sky.DAY ? Sky.alpha(Sky.mix(s.ground, 0xFF000000, 0.35f), 0.5f * a)
                : Sky.alpha(own(0xFFFFC873), 0.85f * a);
            case "light": return Sky.alpha(s.light, a);
            default: return Sky.alpha(Tokens.PLASTER_100, a);
        }
    }

    private static int own(int color) { return Tokens.night ? Sky.dim(color) : color; }
}
