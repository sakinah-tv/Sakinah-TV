package tv.afnon.home;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.widget.FrameLayout;

/**
 * A focusable surface: app tiles, pill buttons and the arch's foot button.
 *
 * <p>The view is larger than the design rect by the focus ring's reach on every side, so the
 * ring is drawn inside its own bounds. Place it with {@link #REACH} subtracted from x and y and added twice to w
 * and h. Focus raises a tinted pane and moves a reflection in from the direction of travel.
 */
class FocusTile extends FrameLayout {
    static final float REACH = Tokens.FOCUS_RING_OFFSET + Tokens.FOCUS_RING_WIDTH;

    interface Look {
        /** Recolour the tile's content for the focused or resting state. */
        void apply(boolean focused);
    }

    private final Paint reflection = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix slide = new Matrix();
    private Glass rest, selected;
    private final Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private final float radius, designRadius;
    private int restFill;
    private int restBorder;
    private float restBorderWidth;
    private Look look;
    private float focusScale = Tokens.FOCUS_SCALE;

    FocusTile(Context c, float radiusDesignPx) {
        super(c);
        designRadius = radiusDesignPx;
        radius = Ui.px(radiusDesignPx);
        int reach = Ui.ipx(REACH);
        setPadding(reach, reach, reach, reach);
        setWillNotDraw(false);
        setFocusable(true);
        setClickable(true);
        setClipChildren(false);
        border.setStyle(Paint.Style.STROKE);
    }

    /** Resting fill (0 for none) and border (width 0 for none). */
    FocusTile setRest(int fillColor, int borderColor, float borderWidthDesignPx) {
        if (restFill != fillColor) {
            restFill = fillColor;
            rest = fillColor == 0 ? null : new Glass(designRadius, fillColor);
        }
        restBorder = borderColor;
        restBorderWidth = Ui.px(borderWidthDesignPx);
        invalidate();
        return this;
    }

    /** Rows scale less than tiles (tokens.json focus.scale-row, 1.04). */
    FocusTile setFocusScale(float s) {
        focusScale = s;
        return this;
    }

    FocusTile setLook(Look l) {
        look = l;
        l.apply(isFocused());
        return this;
    }

    @Override
    protected void onFocusChanged(boolean gained, int direction, android.graphics.Rect previous) {
        super.onFocusChanged(gained, direction, previous);
        float s = gained ? focusScale : 1f;
        float fromX = direction == FOCUS_LEFT ? 1 : direction == FOCUS_RIGHT ? -1 : 0;
        float fromY = direction == FOCUS_UP ? 1 : direction == FOCUS_DOWN ? -1 : 0;
        animate().scaleX(s).scaleY(s).setDuration(gained ? 210 : Tokens.DUR_FOCUS_MS)
            .setInterpolator(Ui.EASE).setUpdateListener(a -> {
                if (gained && !Tokens.night) {
                    float t = a.getAnimatedFraction();
                    reflection.setAlpha(Math.round(52 * (1f - t)));
                    slide.setTranslate(fromX * getWidth() * (0.5f - t), fromY * getHeight() * (0.5f - t));
                    if (reflection.getShader() != null) reflection.getShader().setLocalMatrix(slide);
                    invalidate();
                }
            }).start();
        if (look != null) look.apply(gained);
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        reflection.setAlpha(0);
        if (w > 0 && h > 0) reflection.setShader(new LinearGradient(0, 0, w, h,
            new int[] {0x00ffffff, 0xffffffff, 0x00ffffff}, null, Shader.TileMode.CLAMP));
    }

    @Override
    protected void onDraw(Canvas c) {
        float reach = Ui.px(REACH);
        box.set(reach, reach, getWidth() - reach, getHeight() - reach);
        boolean focused = isFocused();
        if (focused) {
            // Draw the reflective rim as part of the glass, right up to the view bounds.
            box.set(0, 0, getWidth(), getHeight());
            if (selected == null) selected = Glass.selection(designRadius + REACH);
        }
        Glass pane = focused ? selected : rest;
        if (pane != null) {
            pane.setBounds(Math.round(box.left), Math.round(box.top), Math.round(box.right), Math.round(box.bottom));
            pane.draw(c);
        }
        if (focused && !Tokens.night && reflection.getAlpha() > 0)
            c.drawRoundRect(box, radius + reach, radius + reach, reflection);
        if (!focused && restBorderWidth > 0) {
            border.setColor(restBorder);
            border.setStrokeWidth(restBorderWidth);
            float h = restBorderWidth / 2;
            box.inset(h, h);
            c.drawRoundRect(box, radius - h, radius - h, border);
            box.inset(-h, -h);
        }
    }
}
