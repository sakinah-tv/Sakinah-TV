package tv.afnon.home;

import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.service.dreams.DreamService;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Date;
import java.util.Random;

/**
 * The screensaver, as the TV's system screensaver so it starts from any app after the idle timeout: a Muslim country's
 * landmark across the whole screen at the hour's light, with the clock, the next prayer and a line about the place. It
 * starts with the window's country and goes on to the next every ten minutes; the words move a little each minute, so
 * nothing stays on the same pixels. Not interactive: any key wakes the TV back to whatever was on.
 */
public class AfnonDream extends DreamService {

    private static final long DRIFT_MS = 60_000, VIEW_MS = 10 * 60_000, FADE_MS = 1600;

    /** True while the screensaver is showing; the reminders wait for it, and it steps aside for the call. */
    static boolean running;

    /** Whether this is the screensaver chosen on the TV: 1 yes, 0 another one, -1 where the TV won't say. */
    static int chosen(android.content.Context c) {
        try {
            String s = android.provider.Settings.Secure.getString(c.getContentResolver(), "screensaver_components");
            return s == null ? -1 : s.startsWith(c.getPackageName() + "/") ? 1 : 0;
        } catch (SecurityException e) {
            return -1;
        }
    }

    private final Handler tick = new Handler(Looper.getMainLooper());
    private final Random random = new Random();
    private Text t;
    private FrameLayout root, group;
    /** The place on show, and the next one fading in over it. */
    private ImageView front, back;
    private TextView clock, date, next, place, fact;
    private Typeface label;
    private int viewStep;
    private long lastView;
    private boolean drawing;
    /** The clock's ص/م font where its digits are Marcellus; else null. */
    private Typeface marker;
    private PrayerDay day;
    private long lastDrift, lastMinute = -1;
    /** The radio line under the countdown, and the screen-off step while it plays (Settings → Radio). */
    private LinearLayout radioRow;
    private RadioBars radioBars;
    private TextView radioText;
    private long dreamStart;
    private boolean dark;

    private final Runnable everySecond = new Runnable() {
        @Override
        public void run() {
            render();
            long now = System.currentTimeMillis();
            if (now - lastDrift >= DRIFT_MS) drift();
            if (now - lastView >= VIEW_MS && !dark) showView(false);
            tick.postDelayed(this, 1000 - (now % 1000) + 5);
        }
    };

    @Override
    public void onAttachedToWindow() {
        super.onAttachedToWindow();
        setInteractive(false);
        setFullscreen(true);
        setScreenBright(false);
        Ui.init(this);
        t = Screen.loadText(this);
        // Night mode dims the screensaver's text and arch too (tokens.night.json, screensaver.*).
        Tokens.use(Prefs.night(this));
        int ink = Tokens.SCREENSAVER_TEXT, dim = Tokens.SCREENSAVER_TEXT_DIM, gold = Tokens.SCREENSAVER_NEXT;

        Typeface ui = getResources().getFont(R.font.alexandria_regular);
        Typeface display = getResources().getFont(t.ar ? R.font.amiri_regular : R.font.marcellus_regular);
        label = t.ar ? getResources().getFont(R.font.amiri_bold) : display;
        // The clock in Marcellus also in Arabic with Western digits, its ص/م in Amiri (Screen.marcellusDigits).
        Typeface numbers = Screen.marcellusDigits(t) ? getResources().getFont(R.font.marcellus_regular) : display;
        marker = numbers != display ? display : null;

        root = new FrameLayout(this);
        root.setBackgroundColor(Tokens.SCREENSAVER_GROUND);
        root.setLayoutDirection(t.ar ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        front = new ImageView(this);
        back = new ImageView(this);
        for (ImageView v : new ImageView[] {front, back}) {
            v.setAlpha(0f);
            v.setScaleType(ImageView.ScaleType.FIT_XY);
            root.addView(v, new FrameLayout.LayoutParams(-1, -1));
        }

        group = new FrameLayout(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setClipChildren(false);
        clock = text(numbers, 210, ink);
        clock.setTextDirection(t.ar ? View.TEXT_DIRECTION_RTL : View.TEXT_DIRECTION_LTR);
        date = text(ui, 28, dim);
        next = text(ui, 34, gold);
        col.addView(clock, wrap(0));
        col.addView(date, wrap(12));
        col.addView(next, wrap(18));
        radioRow = new LinearLayout(this);
        radioRow.setGravity(Gravity.CENTER_VERTICAL);
        radioBars = new RadioBars(this, 3);
        radioBars.setColor(gold);
        radioRow.addView(radioBars, new LinearLayout.LayoutParams(Ui.ipx(22), Ui.ipx(20)));
        radioText = text(ui, 24, dim);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-2, -2);
        tlp.setMarginStart(Ui.ipx(12));
        radioRow.addView(radioText, tlp);
        col.addView(radioRow, wrap(26));
        Screen.lineHeight(clock, 1f);
        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP);
        clp.topMargin = Ui.ipx(170);
        group.addView(col, clp);

        LinearLayout foot = new LinearLayout(this);
        foot.setOrientation(LinearLayout.VERTICAL);
        foot.setClipChildren(false);
        place = text(label, 44, ink);
        fact = text(ui, 25, dim);
        for (TextView v : new TextView[] {place, fact}) {
            v.setGravity(Gravity.START);
            v.setTextDirection(t.ar ? View.TEXT_DIRECTION_RTL : View.TEXT_DIRECTION_LTR);
            foot.addView(v, new LinearLayout.LayoutParams(-2, -2));
        }
        Screen.lineHeight(place, 1.2f);
        ((LinearLayout.LayoutParams) fact.getLayoutParams()).topMargin = Ui.ipx(8);
        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        flp.setMarginStart(Ui.ipx(96));
        flp.setMarginEnd(Ui.ipx(96));
        flp.bottomMargin = Ui.ipx(72);
        group.addView(foot, flp);
        group.setClipChildren(false);
        root.setClipChildren(false);
        root.addView(group, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
        lastDrift = System.currentTimeMillis();
    }

    @Override
    public void onDreamingStarted() {
        super.onDreamingStarted();
        running = true;
        day = null;
        dreamStart = System.currentTimeMillis();
        tick.removeCallbacks(everySecond);
        viewStep = 0;
        showView(true);
        everySecond.run();
    }

    @Override
    public void onDreamingStopped() {
        running = false;
        setDark(false);
        tick.removeCallbacks(everySecond);
        super.onDreamingStopped();
    }

    @Override
    public void onDetachedFromWindow() {
        running = false;
        setDark(false);
        tick.removeCallbacks(everySecond);
        super.onDetachedFromWindow();
    }

    private void render() {
        Date now = new Date();
        // The call to prayer: wake the TV out of the screensaver so the call screen can open over what was on.
        if (day != null && Reminders.dueCall(this, day, now) >= 0) {
            running = false;
            wakeUp();
            return;
        }
        long minute = now.getTime() / 60000;
        if (day == null || Screen.secondsUntil(day.nextTime, now) == 0 || minute != lastMinute) {
            lastMinute = minute;
            boolean arrived = day != null && Screen.secondsUntil(day.nextTime, now) == 0;
            day = new PrayerDay(this, arrived ? new Date(now.getTime() + 1000) : now);
            boolean h24 = Prefs.clock24(this);
            clock.setText(Screen.clock(t, now, h24, 0.35f, marker));
            date.setText(t.d(Screen.weekday(t, day) + t.sep() + day.hijriDay + " " + t.hijriMonths()[day.hijriMonth]));
        }
        long secs = Screen.secondsUntil(day.nextTime, now);
        String[] names = t.prayerNames();
        if (day.friday) names[PrayerDay.DHUHR] = t.jumuah();
        next.setText(names[day.nextIndex] + " " + t.inMinutes((secs + 59) / 60, Screen.duration(secs, false)));
        renderRadio(now.getTime());
    }

    /** On air: a quiet line with the bars; after the chosen minutes the screen goes dark and the radio plays on. */
    private void renderRadio(long now) {
        boolean on = Radio.on();
        radioRow.setVisibility(on ? View.VISIBLE : View.GONE);
        if (on) {
            radioText.setText(t.stationChoice(Radio.station(this)) + t.sep() + t.radioStatus(Radio.station(this), Radio.state()));
            radioBars.setLive(Radio.state() == Radio.PLAYING);
        }
        int minutes = Prefs.radioScreenOff(this);
        boolean due = on && minutes >= 0 && now - dreamStart >= minutes * 60_000L;
        if (due != dark) setDark(due);
    }

    /**
     * Dark: TCL's Audio Only (its countdown, then the panel off and the TV asleep with the radio playing). Where
     * there is none, the screensaver blanks itself at its lowest brightness instead.
     */
    private void setDark(boolean on) {
        if (dark == on) return;
        dark = on;
        if (on && ScreenOffActivity.audioOnly(this)) return;
        if (group != null) for (View v : new View[] {group, front, back}) v.setVisibility(on ? View.INVISIBLE : View.VISIBLE);
        if (getWindow() != null) {
            android.view.WindowManager.LayoutParams lp = getWindow().getAttributes();
            lp.screenBrightness = on ? android.view.WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_OFF
                                     : android.view.WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
            getWindow().setAttributes(lp);
        }
    }

    /** The words step a little within the margins, each minute somewhere else. */
    private void drift() {
        lastDrift = System.currentTimeMillis();
        group.animate().translationX(Ui.px((random.nextFloat() - 0.5f) * 72)).translationY(Ui.px((random.nextFloat() - 0.5f) * 48))
            .setDuration(FADE_MS).start();
    }

    /** The window's country first, or the one chosen; then each in turn, drawn on a worker and faded in. */
    private void showView(boolean first) {
        if (drawing) return;
        long at = System.currentTimeMillis();
        lastView = at;
        Date now = new Date(at);
        PrayerDay d = new PrayerDay(this, now);
        Sky sky = Sky.at(d, now, Occasion.of(d, Prefs.occasions(this)));
        String[] all = Views.all(this);
        int from = java.util.Arrays.asList(all).indexOf(Views.of(this, now));
        if (!first && Prefs.view(this).isEmpty()) viewStep++;
        String view = all[(from + viewStep) % all.length];
        boolean up = !now.before(d.times[PrayerDay.SUNRISE]) && now.before(d.times[PrayerDay.MAGHRIB]);
        drawing = true;
        new Thread(() -> {
            Bitmap b;
            try {
                b = Vista.wide(this, sky, view, d.hijriDay, up);
            } catch (OutOfMemoryError e) {
                b = null;   // black, with the same words
            }
            Bitmap done = b;
            tick.post(() -> {
                drawing = false;
                if (!running) return;
                place.setText(t.place(Views.place(this, t, view), Views.city(this, t, view)));
                fact.setText(Views.country(this, t, view) + t.sep() + Views.fact(this, t, view));
                ImageView old = front;
                front = back;
                back = old;
                front.setImageBitmap(done);
                front.bringToFront();
                group.bringToFront();
                front.setAlpha(0f);
                front.animate().alpha(Tokens.night ? 0.6f : 1).setDuration(FADE_MS).withEndAction(() -> {
                    old.setAlpha(0f);
                    old.setImageBitmap(null);
                }).start();
            });
        }, "screensaver").start();
    }

    private TextView text(Typeface tf, float size, int color) {
        TextView v = new TextView(this);
        v.setTypeface(tf);
        v.setTextSize(TypedValue.COMPLEX_UNIT_PX, Ui.px(size));
        v.setTextColor(color);
        v.setGravity(Gravity.CENTER_HORIZONTAL);
        v.setSingleLine(true);
        return v;
    }

    private LinearLayout.LayoutParams wrap(float top) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.topMargin = Ui.ipx(top);
        return lp;
    }
}
