package tv.afnon.home;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.style.RelativeSizeSpan;
import android.text.style.TypefaceSpan;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;

/**
 * What every Afnon screen shares: language and digit settings, fonts, design-px placement, the clock format,
 * a once-a-second tick, and the mihrab arch with its crown, next prayer and countdown.
 */
abstract class Screen extends Activity {

    final Handler tick = new Handler(Looper.getMainLooper());

    Text t;
    boolean rtl;
    boolean h24;
    Typeface ui400, ui500, ui600, display, displayBold, sacred;
    /**
     * The display font for numbers (the clock, the countdown, times and degrees): Marcellus, as in English, and in
     * Arabic too with Western digits ({@link #marcellusDigits}); otherwise the display font.
     */
    Typeface numbers;
    /** Where numbers are in Marcellus but the words in Amiri: the font for a time's ص/م; else null. */
    Typeface marker;
    FrameLayout root;
    /** A window whose outline follows the next prayer: Home's {@link WindowView}, Prayer day's {@link TallWindow}. */
    interface Arch {
        int REST = 0, FOCUSED = 1, APPROACHING = 2;

        void setState(int state);
    }

    Arch arch;
    /** The hour's colours, on the screens that take them (Home, All apps, Prayer day); else null. */
    Sky sky;
    TextView archLabel, archName, archCount, archSub, archSub2;
    /** {@link Prefs#key} when the screen was last built. */
    private String builtSettings;

    private final Runnable everySecond = new Runnable() {
        @Override
        public void run() {
            onTick();
            long now = System.currentTimeMillis();
            tick.postDelayed(this, 1000 - (now % 1000) + 5);
        }
    };

    /** Builds the whole screen into a fresh {@link #root}; called again when the language changes. */
    abstract void build();

    /** Once a second while the screen is in front. */
    abstract void onTick();

    /** The window theme in night mode; 0 keeps the manifest's (the call screen is see-through). */
    int nightTheme() {
        return R.style.Theme_Afnon_Night;
    }

    @Override
    protected void onCreate(Bundle state) {
        // Night mode: the night ground under the window too, before the window is made.
        Tokens.use(Prefs.night(this));
        if (Tokens.night && nightTheme() != 0) setTheme(nightTheme());
        super.onCreate(state);
        Ui.init(this);
        loadSettings(getIntent());
        build();
    }

    /** The TV's language changed (the manifest keeps the activity alive for it); rebuild if Afnon follows it. */
    @Override
    public void onConfigurationChanged(Configuration c) {
        super.onConfigurationChanged(c);
        Apps.forget();   // apps name themselves in the TV's language
        boolean wasAr = t.ar;
        loadSettings(null);
        if (t.ar != wasAr) build();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Radio.screenResumed();
        // Back from Afnon Settings with something changed: rebuild in the new language, place or method.
        if (builtSettings != null && !builtSettings.equals(Prefs.key(this))) {
            loadSettings(null);
            build();
        }
        tick.removeCallbacks(everySecond);
        everySecond.run();
    }

    @Override
    protected void onPause() {
        tick.removeCallbacks(everySecond);
        forgetOk();
        Radio.screenPaused();
        super.onPause();
    }

    // ---------------------------------------------------------------- settings

    /**
     * Language and digits. "locale" is "system" (default: Arabic only when the TV's language is Arabic), "ar" or
     * "en"; "digits" is empty (Eastern in Arabic, Western in English), "eastern" or "western". Set in Afnon
     * Settings, or for testing: `adb shell am start -n tv.afnon.home/.MainActivity --es locale ar|en|system`.
     *
     * @return whether a setting changed since the screen was built: by the intent, or while it was away (Afnon
     *     Settings, or the phone installer through SetupProvider) and Home brought it back through onNewIntent
     */
    boolean loadSettings(Intent i) {
        SharedPreferences p = prefs();
        String built = builtSettings;
        boolean changed = false;
        if (i != null && i.hasExtra("locale")) {
            p.edit().putString("locale", i.getStringExtra("locale")).apply();
            changed = true;
        }
        if (i != null && i.hasExtra("digits")) {
            p.edit().putString("digits", i.getStringExtra("digits")).apply();
            changed = true;
        }
        t = loadText(this);
        rtl = t.ar;
        Tokens.use(Prefs.night(this));
        builtSettings = Prefs.key(this);
        return changed || (built != null && !built.equals(builtSettings));
    }

    /**
     * Arabic with Western digits: the big numbers take English's Marcellus instead of Amiri (the user's choice),
     * and the Arabic in them (ص/م) stays Amiri through a TypefaceSpan, which needs Android 9. Eastern digits keep
     * Amiri: Marcellus has none.
     */
    static boolean marcellusDigits(Text t) {
        return t.ar && !t.eastern && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P;
    }

    /** The saved language and digits, for screens and for the screensaver, which is not an Activity. */
    static Text loadText(Context c) {
        SharedPreferences p = c.getSharedPreferences("afnon", MODE_PRIVATE);
        String locale = p.getString("locale", "system");
        boolean ar = "system".equals(locale)
            ? "ar".equals(c.getResources().getConfiguration().getLocales().get(0).getLanguage())
            : "ar".equals(locale);
        String digits = p.getString("digits", "");
        boolean eastern = digits.isEmpty() ? ar : "eastern".equals(digits);
        Text t = new Text(ar, eastern);
        Prefs.City city = Prefs.city(c);
        t.cityName = ar ? city.ar : city.en;
        return t;
    }

    /**
     * The direction the viewer faces when watching, in degrees from true north (read once from a phone compass
     * while facing the TV); -1 until it is set.
     */
    int facing() {
        return prefs().getInt("facing", -1);
    }

    void setFacing(int degrees) {
        prefs().edit().putInt("facing", degrees).apply();
    }

    SharedPreferences prefs() {
        return getSharedPreferences("afnon", MODE_PRIVATE);
    }

    // ---------------------------------------------------------------- shared layout

    /** Fonts for the current language, and an empty root laid out in its direction on the lapis ground. */
    void newRoot() {
        ui400 = getResources().getFont(R.font.alexandria_regular);
        ui500 = getResources().getFont(R.font.alexandria_medium);
        ui600 = getResources().getFont(R.font.alexandria_semibold);
        display = getResources().getFont(t.ar ? R.font.amiri_regular : R.font.marcellus_regular);
        displayBold = t.ar ? getResources().getFont(R.font.amiri_bold) : display;
        sacred = getResources().getFont(R.font.amiri_regular);
        numbers = marcellusDigits(t) ? getResources().getFont(R.font.marcellus_regular) : display;
        marker = numbers != display ? display : null;

        // A chooser open over the old root goes with it; left set, it would swallow every key while nothing shows.
        chooser = null;
        chooserBack = null;
        root = new FrameLayout(this);
        root.setLayoutDirection(rtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        root.setBackgroundColor(Tokens.LAPIS_900);
        root.setClipChildren(false);
    }

    /**
     * The tall window on the start side: the sky and the day's view, with the verse at its crown (never focusable,
     * never covered), its reference, a rule, then the next prayer, its countdown and two small lines.
     */
    void buildArch() {
        TallWindow frame = new TallWindow(this, rtl);
        arch = frame;
        place(frame, Tokens.ARCH_X, TOP, TallWindow.W, TallWindow.H);

        TextView verse = text(sacred, 32, Tokens.GOLD_400);
        verse.setText("إِنَّ الصَّلَاةَ كَانَتْ\nعَلَى الْمُؤْمِنِينَ\nكِتَابًا مَّوْقُوتًا");
        verse.setGravity(Gravity.CENTER_HORIZONTAL);
        verse.setTextDirection(View.TEXT_DIRECTION_RTL);
        wrapHeight(verse, Ui.ipx(32 * 1.55f));
        place(verse, 156, TOP + 72, 480, ViewGroup.LayoutParams.WRAP_CONTENT);

        TextView ref = text(ui400, 20, Tokens.PLASTER_100);
        ref.setText(t.ref());
        ref.setGravity(Gravity.CENTER_HORIZONTAL);
        place(ref, 156, TOP + 248, 480, ViewGroup.LayoutParams.WRAP_CONTENT);

        View rule = new View(this);
        rule.setBackgroundColor(Tokens.GOLD_400);
        rule.setAlpha(0.6f);
        place(rule, 336, TOP + 292, 120, 2);

        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setGravity(Gravity.CENTER_HORIZONTAL);
        archLabel = caps(text(ui400, 22, Tokens.PLASTER_100));
        archName = text(displayBold, 80, Tokens.GOLD_400);
        archCount = countdown(ARCH_INFO_W, 116);
        archSub = text(ui400, 22, Tokens.PLASTER_100);
        archSub2 = text(ui400, 20, Sky.alpha(Tokens.PLASTER_100, 0.8f));
        for (TextView v : new TextView[] {archLabel, archName, archCount, archSub, archSub2}) {
            v.setGravity(Gravity.CENTER_HORIZONTAL);
            info.addView(v, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        archCount.getLayoutParams().width = ViewGroup.LayoutParams.MATCH_PARENT;
        archCount.setGravity(Gravity.LEFT);
        ((LinearLayout.LayoutParams) archSub.getLayoutParams()).topMargin = Ui.ipx(8);
        ((LinearLayout.LayoutParams) archSub2.getLayoutParams()).topMargin = Ui.ipx(2);
        lineHeight(archName, 1.15f);
        lineHeight(archCount, 1f);
        info.setClipChildren(false);
        place(info, 136, TOP + 310, ARCH_INFO_W, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    private static final float TOP = Tokens.SPACE_SAFE_BLOCK;
    /** The arch's info column, and the countdown's text before its last two digits when its start was set. */
    private static final float ARCH_INFO_W = 520;
    private float countW = ARCH_INFO_W, countMax;
    private String countHead;

    /**
     * The view for {@link #renderCountdown}, at most max in size, in a column w wide, which it must fill with left gravity: the countdown
     * runs from a start renderCountdown sets, so it never re-centres each second.
     */
    TextView countdown(float w, float max) {
        countW = w;
        countMax = max;
        countHead = null;
        TextView v = text(numbers, max, Tokens.PLASTER_100);
        v.setTextDirection(View.TEXT_DIRECTION_LTR);
        v.setFontFeatureSettings("tnum");
        v.setGravity(Gravity.LEFT);
        v.setSingleLine(true);
        return v;
    }

    /**
     * The arch countdown to day's next prayer: mm:ss under an hour at 150px, h:mm:ss above at 120px, and the
     * arch outline turns gold-200 inside the last {@link Tokens#APPROACH_MIN} minutes.
     *
     * @return seconds left
     */
    long renderCountdown(PrayerDay day, Date now, boolean archFocused) {
        long left = secondsUntil(day.nextTime, now);
        long h = left / 3600;
        String count = t.d(duration(left, true));
        archCount.setText(count);
        float countSize = Ui.px(Math.min(countMax, h > 0 ? Tokens.FONT_SIZE_DISPLAY_XL_HOURS : Tokens.FONT_SIZE_DISPLAY_XL));
        // Marcellus digits are proportional: wide counts (10:00:00) can overflow the column, so it shrinks until it
        // fits. It measures the count with every digit a 0, the widest, so the size changes only with the count's
        // shape (h:mm:ss to hh:mm:ss), never from one second to the next.
        String widest = count.replaceAll("[0-9]", "0").replaceAll("[٠-٩]", "٠");
        float maxW = Ui.px(countW);
        android.graphics.Paint measure = new android.graphics.Paint(archCount.getPaint());
        measure.setTextSize(countSize);
        float minSize = Ui.px(80);
        while (measure.measureText(widest) > maxW && countSize > minSize) {
            countSize -= Ui.px(5);
            measure.setTextSize(countSize);
        }
        if (archCount.getTextSize() != countSize) {
            archCount.setTextSize(TypedValue.COMPLEX_UNIT_PX, countSize);
            lineHeight(archCount, 1f);
            countHead = null;
        }
        // Marcellus has no tabular digits (its 0 is nearly three 1s wide), so a centred countdown would sway every
        // second. It starts where the text is centred with average-width seconds, set again only when something
        // before the seconds changes: a digit that isn't changing never moves. Amiri's equal digits centre exactly.
        String head = count.substring(0, count.length() - 2);
        if (!head.equals(countHead)) {
            countHead = head;
            android.graphics.Paint p = archCount.getPaint();
            float w = p.measureText(head) + p.measureText(t.d("0123456789")) / 5;
            archCount.setPadding(Math.max(0, Math.round((Ui.px(countW) - w) / 2)), 0, 0, 0);
        }
        boolean approaching = left <= Tokens.APPROACH_MIN * 60L;
        arch.setState(approaching ? Arch.APPROACHING : (archFocused ? Arch.FOCUSED : Arch.REST));
        return left;
    }

    /** Secondary words: mist-400, or its counterpart in the hour's colours. */
    int quiet() {
        return sky == null ? Tokens.MIST_400 : sky.quiet();
    }

    /** The colours for this moment, with the occasion's when there is one. */
    Sky skyAt(PrayerDay day, Date now) {
        return Sky.at(day, now, Occasion.of(day, Prefs.occasions(this)));
    }

    static long secondsUntil(Date when, Date now) {
        return Math.max(0, (when.getTime() - now.getTime() + 999) / 1000);
    }

    /** mm:ss under an hour; above it h:mm:ss, or h:mm without seconds. Western digits; pass through t.d(). */
    static String duration(long seconds, boolean withSeconds) {
        long h = seconds / 3600, m = (seconds % 3600) / 60, s = seconds % 60;
        if (h == 0) return String.format(Locale.US, "%02d:%02d", m, s);
        return withSeconds ? String.format(Locale.US, "%d:%02d:%02d", h, m, s) : String.format(Locale.US, "%d:%02d", h, m);
    }

    /** "21 October 2026" in the screen's language and digits; the weekday goes with the Hijri date. */
    String gregorian(Date now) {
        return t.d(new SimpleDateFormat("d MMMM yyyy", dateLocale(t)).format(now));
    }

    /** "Saturday 10 Jumada al-Ula 1448 AH": the weekday turns at Maghrib with the Hijri date. */
    String hijri(PrayerDay day) {
        // From Maghrib the date is the night's, which belongs to the day after.
        return t.d((day.evening ? t.nightOf() : "") + weekday(t, day) + " " + day.hijriDay + " " + t.hijriMonths()[day.hijriMonth] + " " + day.hijriYear
            + t.hijriSuffix());
    }

    /** The Hijri day's weekday name ("السبت" from Friday's Maghrib). */
    static String weekday(Text t, PrayerDay day) {
        return new java.text.DateFormatSymbols(dateLocale(t)).getWeekdays()[day.weekday];
    }

    private static Locale dateLocale(Text t) {
        return t.ar ? Locale.forLanguageTag("ar-EG-u-nu-latn") : Locale.UK;
    }

    /**
     * A clock time in the 12/24-hour format from Afnon Settings, by default the TV's own (Settings → Date & time);
     * call {@link #readClockFormat()} first. In 12-hour the marker (ص/م, AM/PM) is drawn at markerScale of the digits; 1 for running text.
     */
    CharSequence time(Date d, float markerScale) {
        return clock(t, d, h24, markerScale);
    }

    /** Without AM or PM, where the words already say which: Iftar and the end of Suhoor share one line of the window. */
    String hourMinute(Date d) {
        return t.d(new SimpleDateFormat(h24 ? "HH:mm" : "h:mm", Locale.US).format(d));
    }

    /** {@link #time} for a view in {@link #numbers}: its ص/م in the Arabic font. */
    CharSequence displayTime(Date d, float markerScale) {
        return clock(t, d, h24, markerScale, marker);
    }

    static CharSequence clock(Text t, Date d, boolean h24, float markerScale) {
        return clock(t, d, h24, markerScale, null);
    }

    /** marker, if given, is the typeface for the ص/م after digits drawn in Marcellus (Android 9+). */
    static CharSequence clock(Text t, Date d, boolean h24, float markerScale, Typeface marker) {
        if (h24) return t.d(new SimpleDateFormat("HH:mm", Locale.US).format(d));
        String hm = t.d(new SimpleDateFormat("h:mm", Locale.US).format(d));
        Calendar c = Calendar.getInstance();
        c.setTime(d);
        SpannableString s = new SpannableString(hm + " " + t.ampm(c.get(Calendar.AM_PM) == Calendar.AM));
        if (markerScale != 1f) s.setSpan(new RelativeSizeSpan(markerScale), hm.length(), s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        if (marker != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            s.setSpan(new TypefaceSpan(marker), hm.length() + 1, s.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return s;
    }

    void readClockFormat() {
        h24 = Prefs.clock24(this);
    }

    /** The key hints along the bottom, 40px apart. */
    void setHints(LinearLayout hints, List<String> h) {
        hints.removeAllViews();
        for (int i = 0; i < h.size(); i++) {
            TextView v = text(ui400, 24, sky == null ? Tokens.MIST_400 : sky.hint());
            v.setText(h.get(i));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            if (i > 0) lp.setMarginStart(Ui.ipx(40));
            hints.addView(v, lp);
        }
    }

    /** The connected Wi-Fi network's name, or null when there is none or it can't be read. */
    String ssid() {
        String ssid = null;
        try {
            WifiManager wm = (WifiManager) getApplicationContext().getSystemService(Context.WIFI_SERVICE);
            WifiInfo info = wm == null ? null : wm.getConnectionInfo();
            if (info != null) ssid = info.getSSID();
        } catch (SecurityException ignored) {
            // Location not granted: no name.
        }
        if (ssid == null || ssid.isEmpty() || "<unknown ssid>".equals(ssid)) return null;
        if (ssid.length() > 1 && ssid.startsWith("\"") && ssid.endsWith("\"")) ssid = ssid.substring(1, ssid.length() - 1);
        return ssid;
    }

    /**
     * Afnon's own screens open with no transition: the one in front stays until the new one has drawn. (Its
     * replacement, overrideActivityTransition, is Android 14+; these TVs run 11 and 12.)
     */
    @SuppressWarnings("deprecation")
    @Override
    public void startActivity(Intent i, Bundle options) {
        super.startActivity(i, options);
        if (i.getComponent() != null && getPackageName().equals(i.getComponent().getPackageName())) {
            overridePendingTransition(0, 0);
        }
    }

    /** …and close with none. */
    @SuppressWarnings("deprecation")
    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, 0);
    }

    /** Some TV builds omit individual settings screens. Try the more general action next. */
    boolean tryLaunch(Intent... intents) {
        for (Intent intent : intents) {
            try {
                startActivity(intent);
                return true;
            } catch (ActivityNotFoundException | SecurityException ignored) {
                // Keep the setup screen usable even on TVs with a restricted Settings app.
            }
        }
        return false;
    }

    void startSafely(Intent i) {
        tryLaunch(i);
    }

    // ---------------------------------------------------------------- helpers

    TextView text(Typeface tf, float sizeDesignPx, int color) {
        TextView v = new TextView(this);
        v.setTypeface(tf);
        v.setTextSize(TypedValue.COMPLEX_UNIT_PX, Ui.px(sizeDesignPx));
        v.setTextColor(color);
        return v;
    }

    /**
     * CSS line-height for a single line already in a LinearLayout: the glyph box is centred in a line box of
     * lh × size. Android keeps the font's full ascent and descent instead, which for Amiri is far taller than the
     * design, so negative margins take back the difference. Safe to call again after the text size changes.
     */
    static void lineHeight(TextView v, float lh) {
        v.setIncludeFontPadding(false);
        android.graphics.Paint.FontMetricsInt fm = v.getPaint().getFontMetricsInt();
        int half = Math.round((v.getTextSize() * lh - (fm.descent - fm.ascent)) / 2);
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
        Object base = v.getTag();
        int[] b = base instanceof int[] ? (int[]) base : new int[] {lp.topMargin, lp.bottomMargin};
        v.setTag(b);
        lp.topMargin = b[0] + half;
        lp.bottomMargin = b[1] + half;
        v.setLayoutParams(lp);
    }

    /** CSS line-height in px for text that wraps: TextView.setLineHeight, which Android 8 doesn't have. Set the size first. */
    static void wrapHeight(TextView v, int px) {
        v.setLineSpacing(px - v.getPaint().getFontMetricsInt(null), 1f);
    }

    /** English caps labels get 0.2em tracking; Arabic is never letter-spaced. */
    TextView caps(TextView v) {
        if (!t.ar) v.setLetterSpacing(0.2f);
        return v;
    }

    /** Places a view at a design rect, measured from the start edge, so Arabic mirrors it. */
    void place(View v, float x, float y, float w, float h) {
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(size(w), size(h), Gravity.TOP | Gravity.START);
        lp.setMarginStart(Ui.ipx(x));
        lp.topMargin = Ui.ipx(y);
        root.addView(v, lp);
    }

    /** Places a view measured from the end edge; a focus tile grows by the ring's reach. */
    void placeEnd(View v, float endInset, float y, float w, float h) {
        float r = v instanceof FocusTile ? FocusTile.REACH : 0;
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
            w < 0 ? (int) w : size(w + 2 * r), size(h + 2 * r), Gravity.TOP | Gravity.END);
        lp.setMarginEnd(Ui.ipx(endInset - r));
        lp.topMargin = Ui.ipx(y - r);
        root.addView(v, lp);
    }

    /** Places a focus tile by its design rect; the view grows by the ring's reach on each side. */
    void placeTile(FocusTile v, float x, float y, float w, float h) {
        float r = FocusTile.REACH;
        place(v, x - r, y - r, w + 2 * r, h + 2 * r);
    }

    static int size(float designPx) {
        return designPx < 0 ? (int) designPx : Ui.ipx(designPx);
    }

    // ---------------------------------------------------------------- holding OK

    static boolean isOk(int k) {
        return k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER;
    }

    private boolean okDown, okHeld;
    private Runnable okHold;

    /**
     * OK on something that also answers holding it: a short press runs click on release, and holding it past the
     * long-press time runs hold (null: holding does nothing more). It goes by the time held, not the key's repeats,
     * which never come where RemoteKeys filters keys.
     */
    boolean holdOk(KeyEvent e, Runnable click, Runnable hold) {
        if (e.getAction() == KeyEvent.ACTION_DOWN) {
            if (e.getRepeatCount() > 0) return true;
            forgetOk();
            okDown = true;
            if (hold != null) {
                okHold = () -> {
                    okHeld = true;
                    hold.run();
                };
                tick.postDelayed(okHold, android.view.ViewConfiguration.getLongPressTimeout());
            }
            return true;
        }
        boolean run = okDown && !okHeld && !e.isCanceled();
        forgetOk();
        if (run) click.run();
        return true;
    }

    /** Whether this key still belongs to an OK whose hold has already run: its repeats and its release do nothing. */
    boolean heldOk(KeyEvent e) {
        if (!okHeld || !isOk(e.getKeyCode())) return false;
        if (e.getAction() == KeyEvent.ACTION_DOWN && e.getRepeatCount() == 0) {
            forgetOk();   // a new press: the old one's release went elsewhere
            return false;
        }
        if (e.getAction() == KeyEvent.ACTION_UP) forgetOk();
        return true;
    }

    private void forgetOk() {
        if (okHold != null) tick.removeCallbacks(okHold);
        okHold = null;
        okDown = false;
        okHeld = false;
    }

    /** Shared app grid. The last Home tile uses a four-square glyph in place of a package icon. */
    FocusTile appButton(String name, Drawable image) {
        return appButton(name, image, "");
    }

    /** note: a second, smaller line that tells this app from another of the same name; empty for none. */
    FocusTile appButton(String name, Drawable image, String note) {
        FocusTile tile = new FocusTile(this, Glass.TILE);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER);
        col.setPadding(Ui.ipx(14), 0, Ui.ipx(14), 0);
        Icon grid = image == null ? new Icon(this, Icon.GRID, 1.45f) : null;
        if (grid != null) {
            col.addView(grid, new LinearLayout.LayoutParams(Ui.ipx(68), Ui.ipx(68)));
        } else {
            ImageView icon = new ImageView(this);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setOutlineProvider(new ViewOutlineProvider() {
                @Override public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), Ui.px(16));
                }
            });
            icon.setClipToOutline(true);
            Apps.showIcon(icon, image);
            col.addView(icon, new LinearLayout.LayoutParams(Ui.ipx(68), Ui.ipx(68)));
        }
        int size = Apps.isLatin(name) ? 24 : 26;
        TextView label = text(ui500, size, Tokens.PLASTER_100);
        label.setText(name);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(1);
        label.setEllipsize(TextUtils.TruncateAt.END);
        label.setAutoSizeTextTypeUniformWithConfiguration(Ui.ipx(20), Ui.ipx(size), 1, TypedValue.COMPLEX_UNIT_PX);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Ui.ipx(note.isEmpty() ? 44 : 34));
        lp.topMargin = Ui.ipx(note.isEmpty() ? 10 : 6);
        col.addView(label, lp);
        TextView small = note.isEmpty() ? null : text(ui400, 20, quiet());
        if (small != null) {
            small.setText(note);
            small.setGravity(Gravity.CENTER);
            small.setSingleLine(true);
            small.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            col.addView(small, new LinearLayout.LayoutParams(-1, -2));
        }
        tile.addView(col, new FrameLayout.LayoutParams(-1, -1));
        tile.setLook(f -> {
            label.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100);
            if (small != null) small.setTextColor(f ? Tokens.FOCUS_TEXT : quiet());
            if (grid != null) grid.setColor(f ? Tokens.FOCUS_TEXT : Tokens.GOLD_400);
        });
        return tile;
    }

    // ---------------------------------------------------------------- list chooser

    /** The list open over the screen (Settings' lists, the station from Home's radio card), or null. */
    FrameLayout chooser;
    /** What Back in the open chooser goes back to (the city list returns to the countries); null closes it. */
    Runnable chooserBack;

    /** The screen's key hints, which an open chooser takes over; null for none. */
    LinearLayout hintLine() {
        return null;
    }

    /** A chooser opened (the screen's own buttons step aside) or closed (they come back, and focus with them). */
    void onChooser(boolean open) {}

    /** A list over the screen (cities, methods, stations): OK picks, Back cancels. Up/Down are the system's own. */
    void openChooser(String title, String[] items, int selected, IntConsumer pick) {
        openChooser(title, null, items, selected, pick, null);
    }

    /** What Back does in the open chooser when nothing is under it: a question answered with "not now". */
    private Runnable chooserCancel;
    private TextView chooserBackHint;
    /** The list's own sound key (the adhan voices): hears the item, toward the end side; and the item that is playing. */
    private IntConsumer listen;
    private int listenAt, listening = -1;
    private final List<Runnable> listenLabels = new ArrayList<>();

    /** Each item can be heard before it is chosen: the key toward the end side plays it, or stops it. */
    void openChooser(String title, String[] items, int selected, IntConsumer pick, IntConsumer hear) {
        openChooser(title, null, items, selected, pick, hear);
    }

    /** The item now playing in the open list, or -1. */
    void setListening(int item) {
        listening = item;
        for (Runnable r : listenLabels) r.run();
    }

    int listening() {
        return listening;
    }

    /** Back in the open chooser goes to the list before it. */
    void chooserBack(Runnable back) {
        chooserBack = back;
        if (chooserBackHint != null) chooserBackHint.setText(t.hintBackStep());
    }

    void promptAlerts(Runnable leaving) {
        promptAlerts(leaving, null);
    }

    /** What the alerts service does, then the steps with its exact name; skipped runs on Not now or Back. */
    void promptAlerts(Runnable leaving, Runnable skipped) {
        String service = getString(R.string.remote_keys);
        boolean reconnect = !RemoteKeys.connected() && RemoteKeys.listed(this);
        prompt(reconnect ? t.alertsStopped() : t.setupAlerts(), reconnect ? t.reconnect(service) : t.alertConsent(service), t.openAccess(), () -> {
            if (openAccessibility()) {
                if (leaving != null) leaving.run();
            } else {
                openChooser(t.settingMissing(), new String[] {t.dismiss()}, -1, i -> {});
            }
        });
        chooserCancel = skipped;
    }

    boolean openAccessibility() {
        return tryLaunch(new Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS), new Intent(android.provider.Settings.ACTION_SETTINGS));
    }

    /** Explain special access before leaving the launcher. Back and Not now cancel. */
    void prompt(String title, String why, String action, Runnable proceed) {
        openChooser(title, why, new String[] {action, t.notNow()}, -1, i -> {
            if (i == 0) root.post(proceed);
            else if (chooserCancel != null) chooserCancel.run();
        }, null);
    }

    /** A question with its answers; why explains it. An item's second line, after a line break, is smaller. */
    void openChooser(String title, String why, String[] items, int selected, IntConsumer pick, IntConsumer hear) {
        chooser = new FrameLayout(this);
        chooser.setBackgroundColor(Tokens.SCRIM_MENU);
        chooser.setClickable(true);
        chooserCancel = null;
        listen = hear;
        listening = -1;
        listenLabels.clear();

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(Ui.ipx(48), Ui.ipx(40), Ui.ipx(48), Ui.ipx(32));
        Backdrop.panel(card, sky, rtl);
        card.setClipChildren(true);

        TextView head = text(displayBold, Tokens.FONT_SIZE_DISPLAY_S, Tokens.GOLD_400);
        head.setText(title);
        card.addView(head);
        lineHeight(head, 1.2f);

        if (why != null) {
            TextView detail = text(ui400, 26, Tokens.PLASTER_100);
            detail.setText(why);
            wrapHeight(detail, Ui.ipx(40));
            detail.setPadding(0, Ui.ipx(18), 0, Ui.ipx(14));
            card.addView(detail, new LinearLayout.LayoutParams(-1, -2));
        }
        boolean tall = false;
        for (String item : items) tall |= item.indexOf('\n') >= 0;
        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        // No fading edges: focus then scrolls by whole items, so none is ever cut at the top or bottom.
        scroll.setVerticalFadingEdgeEnabled(false);
        int reach = Ui.ipx(FocusTile.REACH);
        // Padding at the sides only: ScrollView's focus scrolling ignores its own padding, so a focused tile could
        // stop under a bottom padding and be clipped. Each tile already holds its focus ring (its reach) inside.
        scroll.setPadding(reach, 0, reach, 0);
        scroll.setClipToPadding(true);
        scroll.setClipChildren(true);
        int itemH = Ui.ipx((tall ? 98 : 68) + 2 * FocusTile.REACH), gap = Ui.ipx(6 - 2 * FocusTile.REACH);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setClipChildren(false);
        int shown = Math.max(1, Math.min(items.length, tall ? 6 : 8));
        TextView position = text(ui400, 24, quiet());
        FocusTile first = null;
        for (int i = 0; i < items.length; i++) {
            final int index = i;
            boolean chosen = i == selected;
            String[] lines = items[i].split("\n", 2);
            FocusTile item = new FocusTile(this, 14);
            item.setFocusScale(1f);   // the list scrolls, so a grown tile would be clipped at its edges
            item.setRest(!chosen ? 0 : sky == null ? Tokens.LAPIS_700 : sky.raised(), 0, 0);
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(Ui.ipx(24), 0, Ui.ipx(24), 0);
            LinearLayout words = new LinearLayout(this);
            words.setOrientation(LinearLayout.VERTICAL);
            TextView v = text(chosen ? ui500 : ui400, 26, Tokens.PLASTER_100);
            v.setText(lines[0]);
            v.setSingleLine(true);
            v.setEllipsize(TextUtils.TruncateAt.END);
            words.addView(v, new LinearLayout.LayoutParams(-1, -2));
            TextView sub = lines.length < 2 ? null : text(ui400, 22, quiet());
            if (sub != null) {
                sub.setText(lines[1]);
                sub.setSingleLine(true);
                sub.setEllipsize(TextUtils.TruncateAt.END);
                words.addView(sub, new LinearLayout.LayoutParams(-1, -2));
            }
            row.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
            // At the end of its line: the sound key on the focused voice, and the tick on the saved one.
            TextView sound = hear == null ? null : text(ui400, 22, Tokens.FOCUS_TEXT);
            if (sound != null) row.addView(sound, new LinearLayout.LayoutParams(-2, -2));
            TextView tick = chosen ? text(ui600, 28, Tokens.GOLD_400) : null;
            if (tick != null) {
                tick.setText("✓");
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
                lp.setMarginStart(Ui.ipx(24));
                row.addView(tick, lp);
                item.setSelected(true);
            }
            item.setContentDescription(items[i].replace('\n', ' ') + (chosen ? t.sep() + t.chosen() : ""));
            item.addView(row, new FrameLayout.LayoutParams(-1, -1));
            Runnable style = () -> {
                boolean f = item.isFocused();
                v.setTextColor(f ? Tokens.FOCUS_TEXT : (chosen ? Tokens.GOLD_400 : Tokens.PLASTER_100));
                if (sub != null) sub.setTextColor(f ? Tokens.FOCUS_TEXT : quiet());
                if (tick != null) tick.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.GOLD_400);
                if (sound != null) {
                    boolean on = listening == index;
                    sound.setText(on ? t.listenStop() : t.listenPlay());
                    sound.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.GOLD_400);
                    sound.setVisibility(f || on ? View.VISIBLE : View.INVISIBLE);
                }
            };
            if (sound != null) listenLabels.add(style);
            item.setLook(f -> {
                if (f) {
                    listenAt = index;
                    position.setText(t.position(index + 1, items.length));
                }
                style.run();
            });
            item.setOnClickListener(x -> {
                pick.accept(index);
                closeChooser();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, itemH);
            if (i > 0) lp.topMargin = gap;
            list.addView(item, lp);
            if (chosen || first == null) first = item;
        }
        scroll.addView(list);
        // Whole tiles, rings included, in the same screen px as the tiles (no rounding gap).
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, shown * itemH + (shown - 1) * gap);
        slp.topMargin = Ui.ipx(20);
        slp.setMarginStart(-reach);
        slp.setMarginEnd(-reach);
        card.addView(scroll, slp);

        // The keys and, in a list longer than the card, how far down it this is.
        LinearLayout foot = new LinearLayout(this);
        foot.setGravity(Gravity.CENTER_VERTICAL);
        List<String> keys = new ArrayList<>();
        if (hear != null) keys.add(t.hintListen());
        keys.add(hear != null ? t.hintSave() : t.hintChoose());
        keys.add(t.hintBackCancel());
        setHints(foot, keys);
        chooserBackHint = (TextView) foot.getChildAt(foot.getChildCount() - 1);
        foot.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1));
        if (items.length > shown) foot.addView(position);
        LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(-1, -2);
        flp.topMargin = Ui.ipx(20);
        card.addView(foot, flp);

        chooser.addView(card, new FrameLayout.LayoutParams(Ui.ipx(tall ? 1160 : why == null ? 900 : 1060), -2, Gravity.CENTER));
        onChooser(true);
        if (hintLine() != null) hintLine().removeAllViews();   // the card has its own
        root.addView(chooser, new FrameLayout.LayoutParams(-1, -1));
        FocusTile start = first;
        if (start != null) root.post(start::requestFocus);
    }

    /**
     * A page over the screen with a link as a QR code to scan, and the words beside it. Only Back or OK, which close it:
     * the TV itself opens nothing.
     */
    void openQr(int icon, String title, String body, String url) {
        chooser = new FrameLayout(this);
        chooser.setBackgroundColor(Tokens.SCRIM_MENU);
        chooser.setClickable(true);
        chooser.setFocusable(true);
        chooser.setDefaultFocusHighlightEnabled(false);
        chooser.setOnClickListener(v -> closeChooser());

        LinearLayout card = new LinearLayout(this);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(Ui.ipx(64), Ui.ipx(56), Ui.ipx(56), Ui.ipx(56));
        Backdrop.panel(card, sky, rtl);

        LinearLayout words = new LinearLayout(this);
        words.setOrientation(LinearLayout.VERTICAL);
        Icon sign = new Icon(this, icon, 1.6f);
        sign.setColor(Tokens.GOLD_400);
        words.addView(sign, new LinearLayout.LayoutParams(Ui.ipx(64), Ui.ipx(64)));
        TextView head = text(displayBold, 52, Tokens.PLASTER_100);
        head.setText(title);
        TextView says = text(ui400, 26, quiet());
        says.setText(body);
        TextView scan = text(ui500, 26, Tokens.GOLD_400);
        scan.setText(t.scanPhone());
        TextView link = text(ui400, 22, quiet());
        link.setText(url.replaceFirst("^https://", "").replaceFirst("/$", ""));
        link.setTextDirection(View.TEXT_DIRECTION_LTR);
        link.setGravity(rtl ? Gravity.RIGHT : Gravity.LEFT);
        float[] above = {24, 14, 34, 6, 34};
        TextView close = text(ui400, 24, quiet());
        close.setText(t.hintClosePage());
        TextView[] lines = {head, says, scan, link, close};
        for (int i = 0; i < lines.length; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
            lp.topMargin = Ui.ipx(above[i]);
            words.addView(lines[i], lp);
        }
        lineHeight(head, 1.2f);
        wrapHeight(says, Ui.ipx(40));
        card.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(Ui.ipx(400), Ui.ipx(400));
        qlp.setMarginStart(Ui.ipx(56));
        card.addView(Qr.view(this, url), qlp);

        chooser.addView(card, new FrameLayout.LayoutParams(Ui.ipx(1180), -2, Gravity.CENTER));
        onChooser(true);
        root.addView(chooser, new FrameLayout.LayoutParams(-1, -1));
        FrameLayout page = chooser;
        root.post(page::requestFocus);
        if (hintLine() != null) hintLine().removeAllViews();
    }

    void closeChooser() {
        root.removeView(chooser);
        chooser = null;
        chooserBack = null;
        chooserBackHint = null;
        listen = null;
        listening = -1;
        listenLabels.clear();
        onChooser(false);
    }

    /** Keys while a chooser is open: Back goes back a step (or closes it), Up/Down are the system's. */
    boolean chooserKey(KeyEvent e) {
        if (chooser instanceof ViewPicker) return ((ViewPicker) chooser).key(e);
        int k = e.getKeyCode();
        if (k == KeyEvent.KEYCODE_BACK) {
            if (e.getAction() != KeyEvent.ACTION_DOWN) {
                Runnable back = chooserBack != null ? chooserBack : chooserCancel;
                closeChooser();
                if (back != null) back.run();
            }
            return true;
        }
        if (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT) {
            boolean toEnd = (k == KeyEvent.KEYCODE_DPAD_RIGHT) != rtl;
            if (listen != null && toEnd && e.getAction() == KeyEvent.ACTION_DOWN && e.getRepeatCount() == 0) listen.accept(listenAt);
            return true;
        }
        return super.dispatchKeyEvent(e);
    }

    void chooseCity(Runnable picked) {
        openChooser(t.region(), t.regions(), Prefs.region(Prefs.city(this)),
            i -> root.post(() -> openCountries(i, () -> chooseCity(picked), picked)));
    }

    /** Location's second step: one region's countries, A to Z in the app's language ("ال" not counted). Back runs back. */
    private void openCountries(int region, Runnable back, Runnable picked) {
        List<String> countries = new ArrayList<>();
        for (String en : Prefs.REGIONS[region]) {
            for (Prefs.City city : Prefs.CITIES) {
                if (city.countryEn.equals(en)) { countries.add(t.ar ? city.countryAr : city.countryEn); break; }
            }
        }
        java.text.Collator order = java.text.Collator.getInstance(t.ar ? new Locale("ar") : Locale.ENGLISH);
        Collections.sort(countries, (a, b) -> order.compare(a.replaceFirst("^ال", ""), b.replaceFirst("^ال", "")));
        Prefs.City now = Prefs.city(this);
        int sel = Prefs.cityConfirmed(this) ? countries.indexOf(t.ar ? now.countryAr : now.countryEn) : -1;
        Runnable self = () -> openCountries(region, back, picked);
        openChooser(t.regions()[region], countries.toArray(new String[0]), sel,
            i -> root.post(() -> openCities(countries.get(i), self, picked)));
        chooserBack(back);
    }

    /** Location's third step: one country's cities; a country with a single city goes on to it at once. Back runs back. */
    private void openCities(String country, Runnable back, Runnable picked) {
        List<Integer> found = new ArrayList<>();
        for (int i = 0; i < Prefs.CITIES.length; i++) {
            Prefs.City city = Prefs.CITIES[i];
            if ((t.ar ? city.countryAr : city.countryEn).equals(country)) found.add(i);
        }
        if (found.size() == 1) {
            confirmCity(found.get(0), back, picked);
            return;
        }
        String[] names = new String[found.size()];
        int current = Prefs.cityConfirmed(this) ? Prefs.cityIndex(this) : -1;
        // -1 when the saved city is in another country: nothing is marked, focus starts on the first city.
        int sel = -1;
        for (int k = 0; k < names.length; k++) {
            Prefs.City city = Prefs.CITIES[found.get(k)];
            names[k] = t.ar ? city.ar : city.en;
            if (found.get(k) == current) sel = k;
        }
        Runnable self = () -> openCities(country, back, picked);
        openChooser(country, names, sel, k -> root.post(() -> confirmCity(found.get(k), self, picked)));
        chooserBack(back);
    }

    /**
     * Location's last step, always: what today's times would be, before anything is saved. The city already chosen
     * changes nothing. A new one offers its usual method and Asr school first, and beside it the ones in use now.
     */
    void confirmCity(int index, Runnable back, Runnable picked) {
        Prefs.City city = Prefs.CITIES[index];
        String name = t.ar ? city.ar : city.en;
        Method mine = Prefs.method(this);
        com.batoulapps.adhan.Madhab school = Prefs.madhab(this);
        boolean same = Prefs.cityConfirmed(this) && Prefs.cityIndex(this) == index;
        boolean usual = mine == city.method && school == city.madhab;
        // On a TV where nothing was chosen yet, Cairo's method is nobody's choice: only the city's own is offered.
        boolean offerMine = !same && !usual && Prefs.cityConfirmed(this);
        List<String> items = new ArrayList<>();
        items.add((same ? t.cityKeep(name) : t.cityUse(name)) + "\n" + cityLine(city, same ? mine : city.method, same ? school : city.madhab));
        if (offerMine) items.add(t.cityUseMine(name) + "\n" + cityLine(city, mine, school));
        items.add(t.cityOther());
        boolean shifted = false;
        for (int n : Prefs.adjustments(this)) shifted |= n != 0;
        openChooser(t.place(name, t.ar ? city.countryAr : city.countryEn), shifted ? t.cityCheckShifted() : t.cityCheck(),
            items.toArray(new String[0]), same ? 0 : -1, i -> {
                if (i == items.size() - 1) {
                    root.post(back);
                    return;
                }
                if (i == 1) Prefs.keepCity(this, index);
                else Prefs.setCity(this, index);
                picked.run();
            }, null);
        chooserBack(back);
    }

    /** "Muslim World League · Fajr 6:58 · Asr 3:47 · Isha 7:17": a city's day with a method and an Asr school. */
    private String cityLine(Prefs.City city, Method method, com.batoulapps.adhan.Madhab school) {
        readClockFormat();
        Date now = new Date();
        PrayerDay day = new PrayerDay(now, new com.batoulapps.adhan.Coordinates(city.lat, city.lng), method, school,
            Prefs.adjustments(this), Prefs.hijriOffset(this), Habous.horizon(city.id));
        String[] names = t.prayerNames();
        StringBuilder line = new StringBuilder(t.methodShort(method));
        for (int i : new int[] {PrayerDay.FAJR, PrayerDay.ASR, PrayerDay.ISHA}) {
            line.append(t.sep()).append(names[i]);
            if (i == PrayerDay.ASR && school == com.batoulapps.adhan.Madhab.HANAFI) line.append(" ").append(t.hanafi());
            line.append(" ").append(time(day.times[i], 1f));
        }
        return line.toString();
    }

    /**
     * Station (Settings → Radio, and Home's radio card): the broadcast stations or the reciters, then one of them.
     * Playing radio moves to the pick at once (Radio.switchTo); picked runs after it.
     */
    void chooseStation(Runnable picked) {
        int sel = Radio.station(this).reciter ? 1 : 0;
        openChooser(t.stationRow(), t.stationGroups(), sel, i -> root.post(() -> {
            openStations(i == 1, station -> {
                Radio.switchTo(this, station);
                picked.run();
            });
            chooserBack(() -> chooseStation(picked));
        }));
    }

    /** The 114 surahs, then who recites the one picked; Back goes back to the surahs. */
    void openSurahs(java.util.function.Consumer<Radio.Station> pick) {
        String[] names = new String[Surahs.COUNT];
        for (int i = 0; i < names.length; i++) names[i] = t.surahItem(i + 1);
        boolean chosen = Radio.choice(this, true).surah > 0;
        openChooser(t.surahPick(), names, chosen ? Surahs.chosen(this).surah - 1 : -1, i -> root.post(() -> {
            String[] reciters = new String[Surahs.RECITERS.length];
            for (int k = 0; k < reciters.length; k++) reciters[k] = t.surahReciter(k);
            openChooser(t.surahBy(i + 1), reciters, Surahs.reciter(this), k -> pick.accept(Surahs.station(i + 1, k)));
            chooserBack(() -> openSurahs(pick));
        }));
    }

    /** The adhkar of this hour at once; between their times, which of the two. */
    void openAdhkar(PrayerDay day, Date now) {
        int which = Adhkar.time(day, now);
        if (which != Adhkar.NONE) AdhkarActivity.open(this, which);
        else openChooser(t.adhkarAny(), new String[] {t.adhkar(Adhkar.MORNING), t.adhkar(Adhkar.EVENING)}, -1, i -> AdhkarActivity.open(this, i));
    }

    /** What the play button says: a surah left halfway goes on from there. */
    String playWords(Radio.Station s) {
        int at = s.surah > 0 ? Surahs.place(this) : 0;
        return at == 0 ? t.radioPlay() : t.radioContinue(duration(at / 1000, true));
    }

    /** Home opens one group directly. Settings adds a group picker above it. */
    void openStations(boolean reciters, java.util.function.Consumer<Radio.Station> pick) {
        List<Radio.Station> found = new java.util.ArrayList<>();
        for (Radio.Station s : Radio.STATIONS) if (s.reciter == reciters) found.add(s);
        String[] names = new String[found.size()];
        for (int k = 0; k < names.length; k++) names[k] = t.stationChoice(found.get(k));
        openChooser(t.stationGroups()[reciters ? 1 : 0], names, found.indexOf(Radio.choice(this, reciters)),
            k -> pick.accept(found.get(k)));
    }
}
