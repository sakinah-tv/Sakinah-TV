package tv.afnon.home;

import android.content.Context;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;

/** Scaling from design px (1920×1080) to screen px, plus the shared motion curve. */
final class Ui {
    private Ui() {}

    static float scale = 1f;

    static void init(Context c) {
        scale = c.getResources().getDisplayMetrics().widthPixels / 1920f;
    }

    static float px(float designPx) { return designPx * scale; }

    static int ipx(float designPx) { return Math.round(designPx * scale); }

    /** motion.easing-standard: cubic-bezier(0.2, 0.8, 0.2, 1). */
    static final Interpolator EASE = new PathInterpolator(0.2f, 0.8f, 0.2f, 1f);
}
