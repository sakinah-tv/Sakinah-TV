package tv.afnon.home;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

/**
 * The cupola: the Andalusian star-and-cross lattice wrapped round a centre, seen from below. Stars grow outwards in
 * rings; at each beaded band their number grows instead, so no star gets too large for a card. Every ring is one
 * star turned round the centre. Drawn into bitmaps off the main thread ({@link Backdrop}), never per frame.
 */
final class Dome {
    private Dome() {}

    /** A zone between two bands: its inner radius, how many stars go round, and how many rings it has. */
    static final class Zone {
        final float radius;
        final int stars, rings;

        Zone(float radius, int stars, int rings) {
            this.radius = radius;
            this.stars = stars;
            this.rings = rings;
        }

        float outer() { return (float) (radius * Math.exp(rings * 2 * Math.PI / stars)); }

        /** The next zone, past a band {@code gap} wide. */
        Zone next(float gap, int stars, int rings) { return new Zone(outer() + gap, stars, rings); }
    }

    /** Draws the dome in design px, in the sky's light, its stars filled on an occasion. */
    static void draw(Canvas c, float cx, float cy, Zone[] zones, Sky sky, RectF view) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStrokeJoin(Paint.Join.ROUND);
        p.setStrokeCap(Paint.Cap.ROUND);
        for (Zone z : zones) for (int i = 0; i < z.rings; i++) ring(c, p, cx, cy, z, i, sky, view);
        for (int i = 0; i + 1 < zones.length; i++) band(c, p, cx, cy, zones[i].outer(), zones[i + 1].radius, sky);
    }

    private static void ring(Canvas c, Paint p, float cx, float cy, Zone z, int i, Sky sky, RectF view) {
        double q = 2 * Math.PI / z.stars;
        float mid = (float) (z.radius * Math.exp((i + 0.5) * q)), size = (float) (mid * q);
        Path star = star(z, i + 0.5, 0.5, 0), heart = star(z, i + 0.5, 0.235, 22.5), rays = rays(z, i + 0.5);
        Path bead = i < z.rings - 1 ? bead(z, i + 1) : null;
        for (int j = 0; j < z.stars; j++) {
            double a = (j + 0.5) * q;
            float x = cx + mid * (float) Math.cos(a), y = cy + mid * (float) Math.sin(a);
            if (x < view.left - size || x > view.right + size || y < view.top - size || y > view.bottom + size) continue;
            float turn = (float) Math.toDegrees(a);
            p.setStyle(Paint.Style.FILL);
            at(c, cx, cy, turn, 0, 0);
            fill(c, p, star, sky.inlay != null ? sky.inlay[(j + i * 2) % 4] : sky.light, sky.inlay != null ? 0.62f : 0.055f);
            fill(c, p, heart, sky.light, sky.inlay != null ? 0.62f : 0.2f);
            if (bead != null) fill(c, p, bead, sky.inlay != null ? sky.inlay[0] : sky.light, sky.inlay != null ? 0.6f : 0.12f);
            c.restore();
            // Carved, not printed: a dark edge below each line, the light above it.
            p.setStyle(Paint.Style.STROKE);
            at(c, cx, cy, turn, 1.1f, 1.5f);
            stroke(c, p, star, 0xFF04050E, 0.6f, 2f);
            stroke(c, p, rays, 0xFF04050E, 0.6f, 2f);
            stroke(c, p, heart, 0xFF04050E, 0.6f, 2f);
            c.restore();
            at(c, cx, cy, turn, 0, 0);
            stroke(c, p, star, sky.light, 0.78f, 1.7f);
            stroke(c, p, rays, sky.light, 0.5f, 1.1f);
            stroke(c, p, heart, sky.light, 0.5f, 1.1f);
            if (bead != null) stroke(c, p, bead, sky.light, 0.5f, 1.1f);
            c.restore();
        }
    }

    private static void at(Canvas c, float cx, float cy, float turn, float dx, float dy) {
        c.save();
        c.translate(cx + dx, cy + dy);
        c.rotate(turn);
    }

    private static void fill(Canvas c, Paint p, Path s, int color, float a) {
        p.setColor(Sky.alpha(color, a));
        c.drawPath(s, p);
    }

    private static void stroke(Canvas c, Paint p, Path s, int color, float a, float w) {
        p.setColor(Sky.alpha(color, a));
        p.setStrokeWidth(w);
        c.drawPath(s, p);
    }

    /** The lattice's point (u rings out, v stars round) on the dome, before the ring's own turn. */
    private static void point(Path s, Zone z, double u, double v, boolean first) {
        double q = 2 * Math.PI / z.stars, r = z.radius * Math.exp(u * q);
        float x = (float) (r * Math.cos(v * q)), y = (float) (r * Math.sin(v * q));
        if (first) s.moveTo(x, y);
        else s.lineTo(x, y);
    }

    /** An eight-pointed star of radius r in lattice units, centred on u. */
    private static Path star(Zone z, double u, double r, double turn) {
        Path s = new Path();
        double pu = 0, pv = 0;
        for (int m = 0; m <= 16; m++) {
            double a = Math.toRadians(m * 22.5 + turn), k = m % 2 == 0 ? r : r * 0.7654;
            double nu = u + k * Math.cos(a), nv = k * Math.sin(a);
            if (m > 0) point(s, z, (pu + nu) / 2, (pv + nv) / 2, false);   // straight in the lattice, bent on the dome
            if (m < 16) point(s, z, nu, nv, m == 0);
            pu = nu;
            pv = nv;
        }
        s.close();
        return s;
    }

    /** The eight lines from the star's heart to its inner corners. */
    private static Path rays(Zone z, double u) {
        Path s = new Path();
        for (int m = 0; m < 8; m++) {
            double a = Math.toRadians(m * 45 + 22.5);
            point(s, z, u + 0.235 * Math.cos(a), 0.235 * Math.sin(a), true);
            point(s, z, u + 0.3827 * Math.cos(a), 0.3827 * Math.sin(a), false);
        }
        return s;
    }

    /** The small square in the middle of each cross, between four stars. */
    private static Path bead(Zone z, double u) {
        Path s = new Path();
        for (int m = 0; m < 4; m++) {
            double a = Math.PI / 2 * m;
            point(s, z, u + 0.13 * Math.cos(a), 0.5 + 0.13 * Math.sin(a), m == 0);
        }
        s.close();
        return s;
    }

    /** The beaded band between two zones. */
    private static void band(Canvas c, Paint p, float cx, float cy, float inner, float outer, Sky sky) {
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(1.6f);
        p.setColor(Sky.alpha(sky.light, 0.7f));
        c.drawCircle(cx, cy, inner + 2, p);
        c.drawCircle(cx, cy, outer - 2, p);
        p.setStyle(Paint.Style.FILL);
        p.setColor(Sky.alpha(sky.light, 0.8f));
        float m = (inner + outer) / 2;
        int n = Math.round((float) (2 * Math.PI * m / 26));
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n;
            c.drawCircle(cx + m * (float) Math.cos(a), cy + m * (float) Math.sin(a), 2.4f, p);
        }
    }
}
