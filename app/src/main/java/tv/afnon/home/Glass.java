package tv.afnon.home;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;

/** A tinted pane with a wide, dim inner reflection and a thin highlight along the curved edge. */
final class Glass extends GradientDrawable {
    static final float TILE = 30, PANEL = 34, CELL = 22;
    private final Paint rim = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final RectF edge = new RectF();
    private final float radius, unit;
    private final boolean night = Tokens.night;
    private final boolean bright;
    private Shader glint, shoulder;

    /** View backgrounds and buttons use screen pixels. The cached backdrop draws in design pixels. */
    Glass(float radius, int tint) {
        this(radius, tint, Ui.scale, false);
    }

    static Glass selection(float radius) {
        return new Glass(radius, Tokens.FOCUS_FILL, Ui.scale, true);
    }

    static Glass card(float radius, Sky sky) {
        return new Glass(radius, Sky.alpha(sky.shade, Tokens.night ? 0.72f : 0.38f), 1f, false);
    }

    private Glass(float radius, int tint, float scale, boolean bright) {
        this.radius = radius * scale;
        unit = scale;
        this.bright = bright;
        setCornerRadius(this.radius);
        setOrientation(Orientation.TL_BR);
        int white = night ? Tokens.PLASTER_100 : Color.WHITE;
        if (bright) {
            // Let the surface below colour the centre. Keep enough tint behind small labels.
            int sheen = Sky.mix(tint, Tokens.FOCUS_RING_COLOR, night ? 0.10f : 0.75f);
            setColors(new int[] {Sky.alpha(sheen, 0.92f), Sky.alpha(tint, 0.73f),
                Sky.alpha(tint, night ? 0.86f : 0.64f), Sky.alpha(sheen, 0.84f)});
        } else {
            float light = night ? 0.05f : 0.14f;
            int top = Sky.mix(tint, white, light);
            int bottom = Sky.mix(tint, white, light * 0.42f);
            int mid = Sky.mix(tint, white, light * 0.12f);
            setColors(new int[] {withAlpha(top, tint), withAlpha(mid, tint), withAlpha(bottom, tint)});
        }
        rim.setStyle(Paint.Style.STROKE);
    }

    private static int withAlpha(int color, int tint) {
        return (color & 0x00ffffff) | (tint & 0xff000000);
    }

    @Override
    protected void onBoundsChange(Rect b) {
        super.onBoundsChange(b);
        if (b.isEmpty()) return;
        // Two opposing light sources. Limit the angle on wide controls so the long edges still catch light.
        float lean = Math.min(b.width() * 0.5f, b.height());
        float x = b.exactCenterX();
        float k = night ? 0.30f : 1f;
        int white = bright ? Tokens.FOCUS_RING_COLOR : 0xfff4fbff;
        int[] stops = bright
            ? new int[] {white, Sky.alpha(white, 0.84f), Sky.alpha(white, 0.46f), Sky.alpha(white, 0.72f), white}
            : new int[] {Sky.alpha(white, k * 0.68f), Sky.alpha(white, k * 0.24f),
                Sky.alpha(white, k * 0.075f), Sky.alpha(white, k * 0.18f), Sky.alpha(white, k * 0.49f)};
        glint = new LinearGradient(x - lean, b.top, x + lean, b.bottom, stops,
            new float[] {0, 0.22f, 0.52f, 0.76f, 1}, Shader.TileMode.CLAMP);
        if (bright) k *= 3f;
        shoulder = new LinearGradient(b.left, b.top, b.left, b.bottom,
            new int[] {Sky.alpha(white, k * 0.10f), 0x00ffffff, 0x00ffffff, Sky.alpha(white, k * 0.065f)},
            new float[] {0, 0.23f, 0.7f, 1}, Shader.TileMode.CLAMP);
    }

    @Override
    public void draw(Canvas canvas) {
        super.draw(canvas);
        if (glint == null) return;
        stroke(canvas, shoulder, bright ? 9f : 5f);
        stroke(canvas, glint, bright ? Tokens.FOCUS_RING_WIDTH : 1.65f);
    }

    private void stroke(Canvas canvas, Shader shader, float width) {
        float inset = width * unit / 2;
        edge.set(getBounds());
        edge.inset(inset, inset);
        rim.setShader(shader);
        rim.setStrokeWidth(2 * inset);
        canvas.drawRoundRect(edge, radius - inset, radius - inset, rim);
    }
}
