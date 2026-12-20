package tv.afnon.home;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

/**
 * Prayer day's window: the same lobed arch as Home's ({@link WindowView}), tall, with the sky of the hour and the day's
 * view at its foot. Drawn again when the sun has moved enough to see, the hour turns or the view changes.
 */
final class TallWindow extends View implements Screen.Arch {
    static final float W = Tokens.ARCH_W, H = 968;
    private static final float RX = 280, RY = 290, CY = 312, SCALE = 0.735f;

    private final boolean rtl;
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG), picturePaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Path arch = new Path(), shown = new Path();
    private int state = REST;
    private Bitmap picture;
    private String key;
    private Sky sky;

    TallWindow(Context c, boolean rtl) {
        super(c);
        this.rtl = rtl;
        line.setStyle(Paint.Style.STROKE);
        Vista.lobes(arch, W / 2, CY, RX, RY, 21, H + 8);
        Matrix m = new Matrix();
        m.setScale(Ui.scale, Ui.scale);
        arch.transform(m, shown);
    }

    @Override
    public void setState(int s) {
        if (s == state) return;
        state = s;
        invalidate();
    }

    /** As {@link WindowView#show}. */
    void show(Sky sky, float sun, int hijriDay, String view) {
        String k = sky.key + "/" + Math.round(sun * 60) + "/" + hijriDay + "/" + view;
        if (k.equals(key)) return;
        key = k;
        this.sky = sky;
        if (picture == null) picture = Bitmap.createBitmap(Ui.ipx(W), Ui.ipx(H), Bitmap.Config.ARGB_8888);
        picture.eraseColor(0);
        Canvas c = new Canvas(picture);
        c.scale(Ui.scale, Ui.scale);
        if (rtl) c.scale(-1, 1, W / 2, 0);
        c.clipPath(arch);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
        Vista.sky(c, p, sky, W, H);
        if (sun < 0) {
            WindowView.stars(c, p, sky, W, 640, 90, false);
            if (hijriDay <= 26 && sky.occasion != Occasion.LAST_TEN) WindowView.moon(c, p, sky, hijriDay, 470, 700, 26, rtl);
        } else {
            double a = Math.PI * sun;
            float x = W / 2 - 236 * (float) Math.cos(a), y = 800 - 260 * (float) Math.sin(a);
            WindowView.glow(c, p, x, y, 130, sky.sun, 0.6f);
            p.setColor(sky.sun);
            c.drawCircle(x, y, 17, p);
        }
        Vista.view(getContext(), c, p, sky, view, W / 2 - WindowView.W / 2 * SCALE, H - 300, SCALE, rtl);
        WindowView.wordsGround(c, p, sky, W / 2, 330, 330, 330);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas c) {
        if (picture == null) return;
        c.drawBitmap(picture, 0, 0, picturePaint);
        c.save();
        c.clipRect(0, 0, getWidth(), getHeight());
        Vista.outline(c, line, shown, sky, state, Ui.scale);
        c.restore();
    }
}
