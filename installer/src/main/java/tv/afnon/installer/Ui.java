package tv.afnon.installer;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The TV app's look (afnon-mihrab/tokens.json, whose names these are) for a phone: the night dome, turquoise, plaster text, Alexandria
 * for the interface and Amiri (Arabic) or Marcellus (English) for titles. Small factories, so the screens in
 * MainActivity read as layout.
 */
final class Ui {
    private Ui() {}

    static final int LAPIS_900 = 0xff12132b, LAPIS_800 = 0xff1b1c3d, LAPIS_700 = 0xff282a52,
            GOLD_400 = 0xff8fe3d6, GOLD_200 = 0xffc4f5ec, PLASTER = 0xffefe7d6, MIST = 0xffa9abc9,
            LINE_SOFT = 0x40efe7d6, GOLD_SOFT = 0x268fe3d6, CORAL = 0xffe39a86, CORAL_SOFT = 0x26e39a86;

    /** Cards: the TV's glass, without its reflection. */
    static final int GLASS = 0xb3171833;

    private static Typeface light, regular, medium, semibold, display;

    static void init(Context c) {
        if (light != null) return;
        light = c.getResources().getFont(R.font.alexandria_light);
        regular = c.getResources().getFont(R.font.alexandria_regular);
        medium = c.getResources().getFont(R.font.alexandria_medium);
        semibold = c.getResources().getFont(R.font.alexandria_semibold);
        display = c.getResources().getFont(arabic(c) ? R.font.amiri_bold : R.font.marcellus_regular);
    }

    /** Whether the Arabic strings are in use (values-ar), which is also what decides the title face. */
    static boolean arabic(Context c) {
        return "ar".equals(c.getString(R.string.lang));
    }

    static Typeface medium() { return medium; }
    static Typeface semibold() { return semibold; }

    static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    static TextView text(Context c, CharSequence s, int color, float sp, Typeface face) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextColor(color);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
        t.setTypeface(face);
        t.setLineSpacing(0, 1.3f);
        t.setIncludeFontPadding(false);
        // Without the font's own padding the dots under a last ي are cut off.
        if (arabic(c)) t.setPadding(0, 0, 0, dp(c, 4));
        return t;
    }

    static TextView title(Context c, CharSequence s) {
        TextView t = text(c, s, PLASTER, arabic(c) ? 30 : 28, display);
        t.setGravity(Gravity.CENTER);
        t.setLineSpacing(0, 1.1f);
        return t;
    }

    static TextView lead(Context c, CharSequence s) {
        TextView t = text(c, s, MIST, 15, light);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    static TextView label(Context c, CharSequence s) { return text(c, s, PLASTER, 16, medium); }

    static TextView small(Context c, CharSequence s) { return text(c, s, MIST, 13, light); }

    /** Numbers (ports, codes, addresses) stay in Latin digits and left-to-right, as the TV shows them. */
    static TextView latin(TextView t) {
        t.setTextDirection(View.TEXT_DIRECTION_LTR);
        t.setTextLocale(java.util.Locale.US);
        return t;
    }

    static GradientDrawable round(int fill, float radiusDp, Context c) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    /** The page: the dome's night, lighter and greener towards the foot. */
    static GradientDrawable page() {
        return new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[] {0xff0e0e24, 0xff1a1c44, 0xff1c3a56});
    }

    /** A pane of dark glass with a light edge, radius 22. */
    static LinearLayout card(Context c) {
        LinearLayout l = column(c);
        GradientDrawable bg = round(GLASS, 22, c);
        bg.setStroke(dp(c, 1), LINE_SOFT);
        l.setBackground(bg);
        int p = dp(c, 16);
        l.setPadding(p, p, p, p);
        return l;
    }

    static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    /** Pressable: a ripple over the given background. */
    static void pressable(View v, GradientDrawable bg, int ripple) {
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(ripple), bg, bg));
        v.setClickable(true);
        v.setFocusable(true);
    }

    static TextView primary(Context c, CharSequence s, View.OnClickListener click) {
        TextView b = text(c, s, LAPIS_900, 16, semibold);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(c, 54));
        b.setPadding(dp(c, 20), dp(c, 14), dp(c, 20), dp(c, 14));
        pressable(b, round(GOLD_400, 27, c), 0x4012132b);
        b.setOnClickListener(click);
        return b;
    }

    static TextView secondary(Context c, CharSequence s, View.OnClickListener click) {
        TextView b = text(c, s, PLASTER, 15, medium);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(dp(c, 50));
        b.setPadding(dp(c, 20), dp(c, 12), dp(c, 20), dp(c, 12));
        GradientDrawable bg = round(0x00000000, 25, c);
        bg.setStroke(dp(c, 1), LINE_SOFT);
        pressable(b, bg, 0x33efe7d6);
        b.setOnClickListener(click);
        return b;
    }

    static void enabled(TextView primary, boolean on) {
        primary.setEnabled(on);
        primary.setAlpha(on ? 1f : 0.4f);
    }

    /** A pill: gold on a gold tint (accent), or mist on lapis-700 (neutral). */
    static TextView chip(Context c, CharSequence s, boolean accent) {
        TextView t = text(c, s, accent ? GOLD_400 : PLASTER, 12, medium);
        t.setBackground(round(accent ? GOLD_SOFT : LAPIS_700, 99, c));
        t.setPadding(dp(c, 10), dp(c, 5), dp(c, 10), dp(c, 5));
        t.setSingleLine();
        t.setEllipsize(TextUtils.TruncateAt.END);
        return t;
    }

    /** A TV menu path, as a chip the user can match against the screen. */
    static TextView path(Context c, CharSequence s) {
        TextView t = text(c, s, GOLD_200, 13, regular);
        t.setBackground(round(LAPIS_700, 8, c));
        t.setPadding(dp(c, 10), dp(c, 6), dp(c, 10), dp(c, 6));
        return t;
    }

    /** Show the phone language first. English phones also show Arabic, others also show English. */
    static LinearLayout tvText(Context c, int label) {
        boolean secondArabic = "en".equals(c.getString(R.string.lang));
        android.content.res.Configuration config = new android.content.res.Configuration(c.getResources().getConfiguration());
        config.setLocale(java.util.Locale.forLanguageTag(secondArabic ? "ar" : "en"));
        Context second = c.createConfigurationContext(config);
        LinearLayout box = column(c);
        box.setBackground(round(LAPIS_700, 10, c));
        box.setPadding(dp(c, 12), dp(c, 8), dp(c, 12), dp(c, 8));
        for (int i = 0; i < 2; i++) {
            boolean lineAr = i == 0 ? arabic(c) : secondArabic;
            TextView t = text(c, (i == 0 ? c : second).getString(label), i == 0 ? GOLD_200 : MIST, i == 0 ? 14 : 12.5f,
                    i == 0 ? medium : regular);
            t.setTextDirection(lineAr ? View.TEXT_DIRECTION_RTL : View.TEXT_DIRECTION_LTR);
            t.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            box.addView(t, wide(c, i == 0 ? 0 : 4));
        }
        return box;
    }

    /** A gold disc with a number, for numbered steps. */
    static TextView badge(Context c, String number) {
        TextView t = text(c, number, LAPIS_900, 14, semibold);
        t.setPadding(0, 0, 0, 0);
        t.setGravity(Gravity.CENTER);
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(GOLD_400);
        t.setBackground(g);
        int s = dp(c, 28);
        t.setLayoutParams(new LinearLayout.LayoutParams(s, s));
        return t;
    }

    static LinearLayout.LayoutParams wide(Context c, float topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(c, topDp);
        return lp;
    }

    static LinearLayout.LayoutParams fill(Context c) {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
    }
}
