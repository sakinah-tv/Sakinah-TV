package tv.afnon.home;

import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.icu.util.IslamicCalendar;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Afnon Home: a bento grid of cards under one dome. The next prayer in a window on the sky on the start side; the clock,
 * weather, Radio and Quran on the end side; the day's six times; and the most used apps, with All apps last. The page and the
 * cards' grounds are one picture, {@link Backdrop}. (afnon-mihrab/HANDOFF.md, "Home: the bento grid".)
 */
public class MainActivity extends Screen {

    /** The grid, in design px (tokens.json layout.bento). */
    private static final float START = Tokens.SPACE_SAFE_INLINE, TOP = Tokens.SPACE_SAFE_BLOCK, GAP = Tokens.LAYOUT_BENTO_GAP,
        HALF = Tokens.LAYOUT_BENTO_HALF_WIDTH, QUARTER = Tokens.LAYOUT_BENTO_QUARTER_WIDTH, ROW = Tokens.LAYOUT_BENTO_ROW_HEIGHT,
        END_HALF = Tokens.LAYOUT_BENTO_END_HALF, APP_W = Tokens.LAYOUT_BENTO_APP_WIDTH, APP_H = Tokens.LAYOUT_BENTO_APP_HEIGHT;
    /** Wide cards grow less when focused, so their ring stays inside the gap. */
    private static final float CARD_SCALE = 1.02f;

    /** Focus nodes. The apps' tiles run from APP0, the most used first, with All apps after the last one. */
    private static final int PRAYER = 0, WIFI = 1, INPUTS = 2, NIGHT = 3, COFFEE = 4, SETTINGS = 5, RADIO = 6, QURAN = 7, NOTE = 8, APP0 = 9;
    private static final int COLS = 6, APPS = 2 * COLS - 1, NODES = APP0 + APPS + 1;

    private final View[] nodes = new View[NODES];
    private final TextView[] cellTag = new TextView[6], cellName = new TextView[6], cellTime = new TextView[6];
    private final View[] cell = new View[6];
    private final String[] nodeLabel = new String[NODES];

    private TextView clock, gdate, hdate, quickLabel;
    /** The weather card; null while it is off. */
    private Icon skyIcon;
    private TextView skyTemp, skyWords, skyHigh, skyLow;
    private LinearLayout hints;
    /** At the end of the hints: the window's view, or {@link Updates}' note. */
    private TextView viewName;
    private PrayerDay day;
    private WindowView window;
    /** The greeting over Home while it shows ({@link #greet}). */
    private Greeting greeting;
    private long lastMinute = -1;
    private boolean archFocused;
    /** The apps on Home, most used first, and every app installed when they were placed. */
    private List<String> apps = new ArrayList<>(), installed = new ArrayList<>();
    /** Holds the apps' tiles, under any card that opens over them, so they can change without a rebuild. */
    private FrameLayout appTiles;
    /**
     * The apps' icons: a rebuild (night mode) or a new order takes them from here instead of asking the package
     * manager again, which is slow on this TV.
     */
    private final java.util.Map<String, Drawable> icons = new java.util.HashMap<>();
    private boolean sameApps;
    /** What tells an app from another of the same name ({@link Apps#twins}). */
    private final java.util.Map<String, String> twins = new java.util.HashMap<>();
    /** The reminder card (design/Home.dc.html, mode "approach") and the prayer it is for. */
    private LinearLayout card;
    private FocusTile cardOk, cardDay;
    private Date cardFor;
    private PrayerNotice reminder;
    /** Both audio cards share a single player and a long-press panel. */
    private AudioTile broadcast, quran;
    private boolean panelReciter;
    private Icon playIcon;
    private RadioBars cardBars;
    private TextView cardTitle, cardStatus, playLabel, darkLabel;
    private LinearLayout radioCard;
    /** The panel's buttons from the start side: Play/Stop, Station, Screen off. */
    /** cardSurah is on the Quran's panel only. */
    private FocusTile cardPlay, cardSurah, cardStation, cardDark;
    /** The panel's button whose list is open; focus returns to it. */
    private FocusTile asked;
    /** The Inputs side panel (design/Inputs.dc.html) while open, and its rows top to bottom. */
    private FrameLayout inputsPanel;
    private final List<FocusTile> inputRows = new ArrayList<>();
    private final Radio.Listener onRadio = state -> styleRadio();
    /** Test only (shiftTo): how far Home's clock is moved. */
    private long shift;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (state == null) offerSetup(getIntent());
        runTest(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        boolean changed = loadSettings(intent);
        if (changed) build();
        // Home key from anywhere: back to Home, whatever was open over it closed, with focus on the next prayer
        // (FocusMap: Home key). Posted, because the window puts back its previously focused view when it regains
        // focus after onNewIntent.
        closeGreeting(true);
        if (chooser != null) closeChooser();
        closeRadioCard(false);
        closeInputsPanel(false);
        root.post(() -> nodes[PRAYER].requestFocus());
        // singleTask delivers a fresh launch from All apps here, even when Home is still in memory.
        if (intent.hasCategory(Intent.CATEGORY_LEANBACK_LAUNCHER) || intent.hasCategory(Intent.CATEGORY_LAUNCHER)) {
            offerSetup(intent);
        }
        runTest(intent);
    }

    private void offerSetup(Intent launch) {
        if (launch.hasExtra(Inputs.EXTRA_PANEL) || launch.hasExtra("test") || launch.hasExtra("station")) return;
        if (!prefs().getBoolean(SetupActivity.SEEN, false)) {
            if (SetupActivity.isHome(this) && RemoteKeys.listed(this) && prefs().contains("city")) {
                prefs().edit().putBoolean(SetupActivity.SEEN, true).apply();
            } else {
                startActivity(new Intent(this, SetupActivity.class));
            }
        }
    }

    /**
     * Checking reminders on the TV without waiting for a prayer: `--es test reminder` shows Home's card now, with
     * the spoken reminder if it is on; `banner`, `call` and `announce` come from the remote buttons service 8 s
     * later, time enough to open another app. `inputs` presses the Inputs button; `inputs-panel` opens Afnon's
     * panel even where the TV has its own inputs screen.
     * `friday`, the occasions in {@link #hijriTest} and `now` move Home's clock; `greeting` opens the greeting.
     * `--es station <id>` (ids in Radio.STATIONS) picks a radio station as Settings does, before any test runs.
     */
    private void runTest(Intent i) {
        // Source on a TV without its own inputs screen (RemoteKeys): Afnon's panel. After onNewIntent's focus post.
        if (i != null && i.getBooleanExtra(Inputs.EXTRA_PANEL, false)) {
            i.removeExtra(Inputs.EXTRA_PANEL);
            root.post(() -> showInputsPanel(Inputs.list(this)));
        }
        String station = i == null ? null : i.getStringExtra("station");
        if (station != null) {
            i.removeExtra("station");
            for (int k = 0; k < Radio.STATIONS.length; k++) if (Radio.STATIONS[k].id.equals(station)) Radio.switchTo(this, Radio.STATIONS[k]);
        }
        String kind = i == null ? null : i.getStringExtra("test");
        if (kind == null) return;
        i.removeExtra("test");
        if ("reminder".equals(kind)) root.post(() -> {
            showReminder();
            if (Reminders.speaks(this)) Announce.before(this, day.nextIndex, day.friday);
        });
        else if ("friday".equals(kind) || "now".equals(kind) || hijriTest(kind) != null) shiftTo(kind);
        else if ("greeting".equals(kind)) root.post(() -> {
            Occasion o = sky.occasion != null && sky.occasion.greets() ? sky.occasion : Occasion.RAMADAN;
            showGreeting(o);
        });
        else if ("radio".equals(kind)) Radio.toggle(this);
        else if ("inputs".equals(kind)) root.post(() -> { if (nodes[INPUTS] != null) nodes[INPUTS].performClick(); });
        else if ("inputs-panel".equals(kind)) root.post(() -> {
            showInputsPanel(Inputs.list(this));
        });
        else if (RemoteKeys.watch != null) RemoteKeys.watch.test(kind, 8000);
    }

    /**
     * Test only: Home's clock jumps to the coming Friday at 10:30 (Jumu'ah next) or to one of {@link #hijriTest}'s days
     * and keeps ticking from there; "now" puts it back. Nothing else in Afnon is shifted.
     */
    private void shiftTo(String kind) {
        Calendar c = Calendar.getInstance();
        int[] at = hijriTest(kind);
        if ("friday".equals(kind)) {
            while (c.get(Calendar.DAY_OF_WEEK) != Calendar.FRIDAY) c.add(Calendar.DAY_OF_MONTH, 1);
            c.set(Calendar.HOUR_OF_DAY, 10);
            c.set(Calendar.MINUTE, 30);
        } else if (at != null) {
            IslamicCalendar h = new IslamicCalendar();
            h.setCalculationType(IslamicCalendar.CalculationType.ISLAMIC_UMALQURA);
            h.setTime(c.getTime());
            if (h.get(IslamicCalendar.MONTH) > at[0]) h.add(IslamicCalendar.YEAR, 1);
            h.set(IslamicCalendar.DAY_OF_MONTH, 1);
            h.set(IslamicCalendar.MONTH, at[0]);
            h.set(IslamicCalendar.DAY_OF_MONTH, at[1]);
            c.setTime(h.getTime());
            // An evening belongs to the next Hijri day; the adjustment in Settings moves the date shown.
            c.add(Calendar.DAY_OF_MONTH, -Prefs.hijriOffset(this) - (at[2] >= 18 ? 1 : 0));
            c.set(Calendar.HOUR_OF_DAY, at[2]);
            c.set(Calendar.MINUTE, 30);
        }
        shift = "now".equals(kind) ? 0 : c.getTimeInMillis() - System.currentTimeMillis();
        lastMinute = -1;
        day = null;
    }

    /** Test only: an occasion's Hijri month and day, and the hour to see it at (evenings come before their day); or null. */
    private static int[] hijriTest(String kind) {
        switch (kind) {
            case "ramadan": return new int[] {IslamicCalendar.RAMADAN, 15, 16};
            case "lastten": return new int[] {IslamicCalendar.RAMADAN, 27, 21};
            case "fitr": return new int[] {IslamicCalendar.SHAWWAL, 1, 10};
            case "adha": return new int[] {IslamicCalendar.DHU_AL_HIJJAH, 10, 9};
            case "newyear": return new int[] {IslamicCalendar.MUHARRAM, 1, 20};
            case "mawlid": return new int[] {IslamicCalendar.RABI_1, 12, 20};
            case "arafah": return new int[] {IslamicCalendar.DHU_AL_HIJJAH, 9, 20};
            case "ashura": return new int[] {IslamicCalendar.MUHARRAM, 10, 10};
            default: return null;
        }
    }

    private Date now() {
        return new Date(System.currentTimeMillis() + shift);
    }

    @Override
    protected void onResume() {
        RemoteKeys.ensureOn(this);
        lastMinute = -1;
        super.onResume();
        updateApps();
        Reminders.home = this::showReminder;
        Radio.listen(onRadio);
        styleRadio();
        if (!RemoteKeys.connected() && RemoteKeys.listed(this)) tick.postDelayed(checkReminders, 5000);
    }

    // Give Android time to bind after an update. Never ask again for a service the user switched off.
    private final Runnable checkReminders = () -> {
        if (!hasWindowFocus() || chooser != null || covered() || greeting != null || RemoteKeys.connected()
                || !RemoteKeys.listed(this) || prefs().getBoolean("reconnect_offered", false)) return;
        prefs().edit().putBoolean("reconnect_offered", true).apply();
        promptAlerts(null);
    };

    @Override
    protected void onPause() {
        tick.removeCallbacks(checkReminders);
        Reminders.home = null;
        Radio.unlisten(onRadio);
        super.onPause();
    }

    @Override
    void onTick() {
        render(false);
        if (skyTemp != null) Weather.refresh(this, this::styleWeather);
        Updates.weekly(this, this::refreshNote);
        greet();
        // The prayer the card was about has arrived (the call takes over) or the card outlived its prayer.
        if (card != null) {
            if (!day.nextTime.equals(cardFor)) dismissReminder();
            else reminder.update(now());
        }
    }

    // ---------------------------------------------------------------- layout

    @Override
    void build() {
        newRoot();
        card = null;   // a reminder card went with the old root
        reminder = null;
        greeting = null;
        radioCard = null;
        inputsPanel = null;
        // The package manager is slow on this TV; a palette switch keeps the apps (and icons) it already has.
        if (!sameApps) loadApps();
        sameApps = false;
        Date now = now();
        day = new PrayerDay(this, now);
        sky = skyAt(day, now);
        Backdrop.home(root, sky, rtl, Prefs.weatherOn(this), apps.size());

        prayerCard();
        clockCard();
        if (Prefs.weatherOn(this)) weatherCard();
        else skyTemp = null;
        nodes[RADIO] = broadcast = new AudioTile(false);
        nodes[QURAN] = quran = new AudioTile(true);
        prayerTimes();

        appTiles = new FrameLayout(this);
        appTiles.setClipChildren(false);
        root.addView(appTiles, new FrameLayout.LayoutParams(-1, -1));
        placeApps();

        hints = new LinearLayout(this);
        hints.setOrientation(LinearLayout.HORIZONTAL);
        place(hints, START, Tokens.LAYOUT_BENTO_HINTS_TOP, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        viewName = text(ui400, 24, sky.hint());
        placeEnd(viewName, START, Tokens.LAYOUT_BENTO_HINTS_TOP, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nodes[NOTE] = notePill();
        refreshNote();

        for (int i = 0; i < APP0; i++) hearFocus(i);

        setContentView(root);
        lastMinute = -1;
        render(true);
        nodes[PRAYER].requestFocus();
    }

    private void hearFocus(int n) {
        if (nodes[n] == null) return;
        nodes[n].setOnFocusChangeListener((v, has) -> { if (has) onNodeFocused(n); else if (n == PRAYER) setArchFocused(false); });
    }

    /** The next prayer in its window: its name, the countdown, the adhan's time and the day's button. */
    private void prayerCard() {
        window = new WindowView(this, rtl);
        arch = window;
        place(window, START, TOP, WindowView.W, WindowView.H);

        boolean festive = sky.occasion != null;
        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setGravity(Gravity.CENTER_HORIZONTAL);
        info.setClipChildren(false);
        // An occasion's greeting takes the place of "Next prayer": a little larger, in gold, never spaced out.
        archLabel = festive ? text(ui500, 24, Tokens.GOLD_200) : caps(text(ui400, 20, Tokens.PLASTER_100));
        archName = text(displayBold, t.ar ? 50 : 54, festive ? Tokens.PLASTER_100 : Tokens.GOLD_200);
        archName.setSingleLine(true);
        archCount = countdown(COUNT_W, 104);
        info.addView(archLabel, new LinearLayout.LayoutParams(-2, -2));
        info.addView(archName, new LinearLayout.LayoutParams(-2, -2));
        info.addView(archCount, new LinearLayout.LayoutParams(Ui.ipx(COUNT_W), -2));
        lineHeight(archLabel, 1.25f);
        lineHeight(archName, t.ar ? 1.25f : 1.12f);
        lineHeight(archCount, 1f);

        LinearLayout subs = new LinearLayout(this);
        archSub = text(ui400, 24, Tokens.PLASTER_100);
        archSub2 = text(ui400, 24, Tokens.GOLD_200);
        subs.addView(archSub);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(-2, -2);
        lp2.setMarginStart(Ui.ipx(24));
        subs.addView(archSub2, lp2);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-2, -2);
        slp.topMargin = Ui.ipx(4);
        info.addView(subs, slp);

        nodes[PRAYER] = dayButton();
        float r = FocusTile.REACH;
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(Ui.ipx(380 + 2 * r), Ui.ipx(68 + 2 * r));
        blp.topMargin = Ui.ipx(16 - r);
        info.addView(nodes[PRAYER], blp);
        place(info, START, TOP + (festive ? 56 : 62), HALF, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    /** The countdown's column in the window. */
    private static final float COUNT_W = 560;

    private View dayButton() {
        FocusTile b = new FocusTile(this, 36);
        b.setRest(Sky.alpha(sky.shade, 0.6f), Tokens.GOLD_400_60, 2);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        Icon compass = new Icon(this, Icon.COMPASS, 1.8f);
        TextView label = text(ui400, 26, Tokens.PLASTER_100);
        label.setText(t.today());
        row.addView(compass, new LinearLayout.LayoutParams(Ui.ipx(30), Ui.ipx(30)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.setMarginStart(Ui.ipx(14));
        row.addView(label, lp);
        b.addView(row, new FrameLayout.LayoutParams(-1, -1));
        b.setLook(f -> {
            int c = f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100;
            label.setTextColor(c);
            compass.setColor(c);
        });
        b.setOnClickListener(v -> startActivity(new Intent(this, PrayerDayActivity.class)));
        nodeLabel[PRAYER] = t.today();
        return b;
    }

    /** The clock over the day's dates, and the round buttons: Wi-Fi, Inputs, night mode, Settings. */
    private void clockCard() {
        clock = text(numbers, Tokens.FONT_SIZE_DISPLAY_L, Tokens.PLASTER_100);
        clock.setTextDirection(rtl ? View.TEXT_DIRECTION_RTL : View.TEXT_DIRECTION_LTR);
        clock.setFontFeatureSettings("tnum");
        LinearLayout when = new LinearLayout(this);
        when.setOrientation(LinearLayout.VERTICAL);
        when.setGravity(Gravity.CENTER_VERTICAL);
        when.setClipChildren(false);
        when.addView(clock);
        lineHeight(clock, 1f);
        // The Hijri date first, then the Gregorian in mist.
        LinearLayout dates = new LinearLayout(this);
        hdate = text(ui400, 22, sky.occasion != null ? Tokens.GOLD_200 : Tokens.PLASTER_100);
        gdate = text(ui400, 22, sky.quiet());
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(-2, -2);
        glp.setMarginStart(Ui.ipx(24));
        dates.addView(hdate);
        dates.addView(gdate, glp);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-2, -2);
        dlp.topMargin = Ui.ipx(10);
        when.addView(dates, dlp);
        place(when, END_HALF + 32, TOP, HALF - 64, ROW);

        // From the end side: Settings, the cup (once there is a page to open), night mode, Inputs (on a TV that has any)
        // and Wi-Fi, 16px apart.
        // One floating control strip. Focus moves a single illuminated button along it.
        View controls = new View(this);
        controls.setBackground(new Glass(44, Sky.alpha(sky.shade, 0.62f)));
        placeEnd(controls, START + 18, TOP + 18, 0, 88);
        places = 0;
        nodes[SETTINGS] = settingsButton();
        nodes[COFFEE] = Brand.COFFEE.isEmpty() ? null : roundButton(new Icon(this, Icon.COFFEE, 1.8f), t.coffeeRow(), COFFEE,
            v -> openQr(Icon.COFFEE, t.coffeeRow(), t.coffeeBody(), Brand.COFFEE));
        nodes[NIGHT] = nightButton();
        nodes[INPUTS] = inputsButton();
        nodes[WIFI] = roundButton(new Icon(this, Icon.WIFI, 2f), t.network(), WIFI,
            v -> startSafely(new Intent(Settings.ACTION_WIFI_SETTINGS)));
        controls.getLayoutParams().width = Ui.ipx(places * 84 + 4);
        // The focused button's name, right under the strip.
        quickLabel = text(ui500, 22, Tokens.GOLD_400);
        quickLabel.setSingleLine(true);
        quickLabel.setEllipsize(TextUtils.TruncateAt.END);
        quickLabel.setMaxWidth(Ui.ipx(330));
        placeEnd(quickLabel, START + 34, TOP + 126, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    /** How many round buttons the clock card has so far. */
    private int places;

    /** A round button on the clock card, beside the last one from its end. */
    private FocusTile roundButton(Icon icon, String label, int node, View.OnClickListener click) {
        FocusTile b = new FocusTile(this, 34);
        b.setRest(0, 0, 0);
        b.addView(icon, new FrameLayout.LayoutParams(Ui.ipx(34), Ui.ipx(34), Gravity.CENTER));
        b.setContentDescription(label);
        b.setLook(f -> icon.setColor(f ? Tokens.FOCUS_TEXT : node == COFFEE ? Tokens.GOLD_400 : Tokens.PLASTER_100));
        b.setOnClickListener(click);
        nodeLabel[node] = label;
        placeEnd(b, START + 28 + places++ * (68 + 16), TOP + 28, 68, 68);
        return b;
    }

    /** The chosen city's weather ({@link Weather}): information only, never focused. */
    private void weatherCard() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_VERTICAL);
        col.setClipChildren(false);
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setClipChildren(false);
        skyIcon = new Icon(this, Icon.SUN, 1.6f);
        skyIcon.setColor(Tokens.GOLD_400);
        skyTemp = text(numbers, 40, Tokens.PLASTER_100);
        top.addView(skyIcon, new LinearLayout.LayoutParams(Ui.ipx(44), Ui.ipx(44)));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-2, -2);
        tlp.setMarginStart(Ui.ipx(14));
        top.addView(skyTemp, tlp);
        lineHeight(skyTemp, 1.1f);
        col.addView(top, new LinearLayout.LayoutParams(-1, Ui.ipx(52)));

        TextView city = text(ui500, 22, Tokens.PLASTER_100);
        city.setText(t.city());
        skyWords = text(ui400, 20, sky.quiet());
        for (TextView v : new TextView[] {city, skyWords}) {
            v.setSingleLine(true);
            v.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(v, new LinearLayout.LayoutParams(-1, Ui.ipx(34)));
        }
        LinearLayout line = new LinearLayout(this);
        skyHigh = text(ui400, 20, sky.quiet());
        skyLow = text(ui400, 20, sky.quiet());
        line.addView(skyHigh);
        LinearLayout.LayoutParams low = new LinearLayout.LayoutParams(-2, -2);
        low.setMarginStart(Ui.ipx(18));
        line.addView(skyLow, low);
        col.addView(line);
        place(col, END_HALF + 24, TOP + ROW + GAP, APP_W - 48, ROW);
        styleWeather();
    }

    private void styleWeather() {
        if (skyTemp == null) return;
        Weather.Now w = Weather.current(this);
        boolean f = "f".equals(Prefs.weather(this));
        skyIcon.setVisibility(w == null ? View.GONE : View.VISIBLE);
        if (w != null) skyIcon.setKind(Weather.icon(w));
        skyTemp.setText(w == null ? "—" : t.degrees(w.temp, f));
        skyWords.setText(w == null ? t.weatherNone() : t.sky(w.code));
        skyHigh.setText(w == null ? "" : "↑ " + t.degrees(w.high, f));
        skyLow.setText(w == null ? "" : "↓ " + t.degrees(w.low, f));
    }

    /** The day's six times: information only, never focusable. */
    private void prayerTimes() {
        float w = (2 * HALF + GAP - 5 * Tokens.LAYOUT_GAP_PRAYER_CELLS) / 6f;
        View rail = new View(this);
        rail.setBackground(new Glass(Glass.TILE, Sky.alpha(sky.shade, 0.69f)));
        place(rail, START, Tokens.LAYOUT_BENTO_TIMES_TOP, 2 * HALF + GAP, Tokens.LAYOUT_BENTO_TIMES_HEIGHT);
        for (int i = 0; i < 6; i++) {
            LinearLayout v = new LinearLayout(this);
            v.setOrientation(LinearLayout.VERTICAL);
            v.setGravity(Gravity.CENTER_VERTICAL);
            v.setPadding(Ui.ipx(18), 0, Ui.ipx(18), 0);
            v.setClipChildren(false);
            cellTag[i] = text(ui400, 20, Tokens.PLASTER_100);
            cellName[i] = text(ui400, 26, Tokens.PLASTER_100);
            cellTime[i] = text(ui400, 38, Tokens.PLASTER_100);
            cellTime[i].setTextDirection(rtl ? View.TEXT_DIRECTION_RTL : View.TEXT_DIRECTION_LTR);
            cellTime[i].setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            cellTime[i].setFontFeatureSettings("tnum");
            cellTime[i].setSingleLine(true);
            LinearLayout head = new LinearLayout(this);
            head.setGravity(Gravity.CENTER_VERTICAL);
            head.setClipChildren(false);
            head.addView(cellName[i], new LinearLayout.LayoutParams(0, -2, 1));
            head.addView(cellTag[i], new LinearLayout.LayoutParams(-2, -2));
            v.addView(head, new LinearLayout.LayoutParams(-1, -2));
            v.addView(cellTime[i], new LinearLayout.LayoutParams(-1, -2));
            lineHeight(cellName[i], 1.2f);
            lineHeight(cellTime[i], 1.2f);
            cell[i] = v;
            float left = START + i * (w + Tokens.LAYOUT_GAP_PRAYER_CELLS);
            if (i > 0) {
                View divider = new View(this);
                divider.setBackgroundColor(sky.line());
                place(divider, left - Tokens.LAYOUT_GAP_PRAYER_CELLS / 2, Tokens.LAYOUT_BENTO_TIMES_TOP + 26,
                    1.5f, Tokens.LAYOUT_BENTO_TIMES_HEIGHT - 52);
            }
            place(v, left + 6, Tokens.LAYOUT_BENTO_TIMES_TOP + 7, w - 12, Tokens.LAYOUT_BENTO_TIMES_HEIGHT - 14);
        }
    }

    private View settingsButton() {
        return roundButton(new Icon(this, Icon.GEAR, 1.8f), t.settings(), SETTINGS,
            v -> startSafely(new Intent(this, SettingsActivity.class)));
    }

    /**
     * Night mode, beside Settings: a full moon with a star while it is off, a sun while it is on. OK switches at
     * once: every colour comes from {@link Tokens}, so Home is built again in the new palette (with the apps it
     * already has) and focus stays here.
     */
    private View nightButton() {
        return roundButton(new Icon(this, Tokens.night ? Icon.SUN : Icon.NIGHT, 1.8f),
            Tokens.night ? t.nightOff() : t.nightOn(), NIGHT, v -> {
                Prefs.setNight(this, !Tokens.night);
                loadSettings(null);
                // Back to day: the icons kept for the rebuild drop night mode's filter (each was mutated for it).
                if (!Tokens.night) for (Drawable d : icons.values()) if (d != null) d.setColorFilter(null);
                sameApps = true;
                build();
                nodes[NIGHT].requestFocus();
            });
    }

    /**
     * The round Inputs button, for remotes without a Source button. Opens what the Source button opens, the TV's own
     * inputs screen; where the firmware has none (the stock launcher gone, say), Afnon's panel of the TV's sources.
     * Null (no button) where it has neither.
     */
    private View inputsButton() {
        if (Inputs.list(this).isEmpty() && Inputs.screen(this) == null) return null;
        return roundButton(new Icon(this, Icon.INPUT, 1.8f), t.inputs(), INPUTS, v -> {
            Intent screen = Inputs.screen(this);
            if (screen != null) startSafely(screen.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            else showInputsPanel(Inputs.list(this));
        });
    }

    /** What the note at the end of the hint line is about; the first that applies. */
    private static final int NONE = 0, FINISH_SETUP = 1, NEW_VERSION = 2, KAHF = 3, ADHKAR = 4;
    private int note;
    private Icon noteIcon;
    private TextView noteLabel;

    /** A pill at the end of the hint line, under the apps, for the one thing Home has to say ({@link #refreshNote}). */
    private View notePill() {
        FocusTile b = new FocusTile(this, 24);
        b.setRest(Sky.alpha(sky.shade, 0.82f), Tokens.GOLD_400_60, 2);
        b.setFocusScale(CARD_SCALE);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Ui.ipx(20), 0, Ui.ipx(24), 0);
        noteIcon = new Icon(this, Icon.DOWN, 2f);
        noteLabel = text(ui500, 24, Tokens.PLASTER_100);
        row.addView(noteIcon, new LinearLayout.LayoutParams(Ui.ipx(26), Ui.ipx(26)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.setMarginStart(Ui.ipx(12));
        row.addView(noteLabel, lp);
        b.addView(row, new FrameLayout.LayoutParams(-2, -1));
        b.setLook(f -> {
            noteLabel.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100);
            noteIcon.setColor(f ? Tokens.FOCUS_TEXT : Tokens.GOLD_400);
        });
        b.setOnClickListener(v -> openNote());
        placeEnd(b, START, Tokens.LAYOUT_BENTO_HINTS_TOP - 4, ViewGroup.LayoutParams.WRAP_CONTENT, 48);
        return b;
    }

    private void openNote() {
        if (note == FINISH_SETUP) startActivity(new Intent(this, SetupActivity.class));
        else if (note == ADHKAR) AdhkarActivity.open(this, Adhkar.due(this, day, now()));
        else if (note == KAHF) {
            Prefs.of(this).edit().putString("kahf", Adhkar.dayOf(now())).apply();
            Radio.recite(this, Surahs.station(Surahs.KAHF, Surahs.reciter(this)));
            refreshNote();
            nodes[QURAN].requestFocus();   // where it plays, and where it is stopped
        } else if (note == NEW_VERSION) {
            Updates.installFound(this);
            startSafely(new Intent(this, SettingsActivity.class).putExtra(SettingsActivity.EXTRA_UPDATES, true));
        }
    }

    /**
     * Setup's unanswered city comes before anything. Then Friday's surah, in the hours between the adhkar's times and
     * after them, the adhkar, and last an update, which waits while a prayer is near.
     */
    private int noteNow() {
        if (!Prefs.cityConfirmed(this)) return FINISH_SETUP;
        Date moment = now();
        if (day != null) {
            if (Adhkar.due(this, day, moment) != Adhkar.NONE) return ADHKAR;
            boolean today = day.friday && !moment.before(day.times[PrayerDay.FAJR]);
            if (today && !Adhkar.dayOf(moment).equals(Prefs.of(this).getString("kahf", ""))) return KAHF;
        }
        long now = moment.getTime();
        boolean near = day != null && day.nextTime.getTime() - now < Tokens.APPROACH_MIN * 60000L;
        if (day != null && day.nowIndex >= 0) near |= now >= day.times[day.nowIndex].getTime() && now - day.times[day.nowIndex].getTime() < 20 * 60000L;
        return Updates.found(this) != null && !near ? NEW_VERSION : NONE;
    }

    private void refreshNote() {
        if (nodes[NOTE] == null || viewName == null) return;
        note = card != null ? NONE : noteNow();   // the reminder stands where the note does
        if (note == NONE && nodes[NOTE].isFocused()) nodes[PRAYER].requestFocus();
        if (note != NONE) {
            int which = note == ADHKAR ? Adhkar.due(this, day, now()) : 0;
            noteIcon.setKind(note == FINISH_SETUP ? Icon.GEAR : note == KAHF ? Icon.BOOK : note == NEW_VERSION ? Icon.DOWN
                : which == Adhkar.MORNING ? Icon.SUN : Icon.MOON);
            noteLabel.setText(note == FINISH_SETUP ? t.finishSetup() : note == KAHF ? t.kahfNote() : note == ADHKAR ? t.adhkar(which) : t.updateReady());
            nodeLabel[NOTE] = note == FINISH_SETUP ? t.setupCity() : note == KAHF ? t.radioPlay() : note == ADHKAR ? t.adhkarRead() : t.updateInstall();
        }
        nodes[NOTE].setVisibility(note == NONE ? View.GONE : View.VISIBLE);
        // The country's name moves in from the edge to make room.
        int taken = 0;
        if (note != NONE) {
            nodes[NOTE].measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
            taken = nodes[NOTE].getMeasuredWidth() + Ui.ipx(24);
        }
        ((FrameLayout.LayoutParams) viewName.getLayoutParams()).setMarginEnd(Ui.ipx(START) + taken);
        viewName.requestLayout();
    }

    // ---------------------------------------------------------------- apps

    private void loadApps() {
        List<String> all = Apps.sorted(this, t);
        if (!installed.containsAll(all) || installed.size() != all.size()) icons.clear();
        installed = all;
        apps = new ArrayList<>(all.subList(0, Math.min(APPS, all.size())));
        List<String> names = new ArrayList<>();
        for (String pkg : all) names.add(Apps.name(this, t, pkg));
        List<String> notes = Apps.twins(this, t, all, names);
        twins.clear();
        for (int i = 0; i < all.size(); i++) twins.put(all.get(i), notes.get(i));
    }

    /**
     * Back on Home: the apps in their order now, which changes as they are used, come or go. Never while Home is in
     * front. Focus stays on its app wherever it moved, or goes to the next prayer if it left Home.
     */
    private void updateApps() {
        List<String> before = apps;
        int count = installed.size(), from = currentNode();
        loadApps();
        if (apps.size() != before.size()) Backdrop.home(root, sky, rtl, Prefs.weatherOn(this), apps.size());
        if (apps.equals(before) && installed.size() == count) return;
        String focused = from >= APP0 && from - APP0 < before.size() ? before.get(from - APP0) : null;
        boolean all = from == APP0 + before.size();
        placeApps();
        if (from < APP0) return;
        int at = all ? apps.size() : apps.indexOf(focused);
        nodes[at < 0 ? PRAYER : APP0 + at].requestFocus();
    }

    /** The apps' tiles, two rows of six: the most used, then All apps right after the last. */
    private void placeApps() {
        appTiles.removeAllViews();
        for (int i = APP0; i < NODES; i++) nodes[i] = null;
        for (int i = 0; i <= apps.size(); i++) {
            FocusTile b = i < apps.size() ? appTile(apps.get(i), APP0 + i) : allAppsTile(APP0 + i);
            float r = FocusTile.REACH;
            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Ui.ipx(APP_W + 2 * r), Ui.ipx(APP_H + 2 * r), Gravity.TOP | Gravity.START);
            lp.setMarginStart(Ui.ipx(START + i % COLS * (APP_W + GAP) - r));
            lp.topMargin = Ui.ipx(Tokens.LAYOUT_BENTO_APPS_TOP + i / COLS * (APP_H + GAP) - r);
            appTiles.addView(b, lp);
            nodes[APP0 + i] = b;
            b.setFocusable(!covered() && chooser == null);
            hearFocus(APP0 + i);
        }
    }

    private FocusTile appTile(String pkg, int node) {
        if (!icons.containsKey(pkg)) icons.put(pkg, Apps.icon(this, pkg));
        String name = Apps.name(this, t, pkg);
        FocusTile tile = appButton(name, icons.get(pkg), twins.getOrDefault(pkg, ""));
        tile.setOnClickListener(v -> Apps.launch(this, pkg));
        nodeLabel[node] = name;
        return tile;
    }

    private FocusTile allAppsTile(int node) {
        FocusTile tile = appButton(t.all(installed.size()), null);
        tile.setOnClickListener(v -> startActivity(new Intent(this, AllAppsActivity.class)));
        nodeLabel[node] = t.allTitle();
        return tile;
    }

    // ---------------------------------------------------------------- live content

    /** Called every second. Recomputes the prayer day once a minute; the countdown changes every call. */
    private void render(boolean force) {
        Date now = now();
        long minute = now.getTime() / 60000;
        if (force || minute != lastMinute || day == null) {
            lastMinute = minute;
            day = new PrayerDay(this, now);
            renderMinute(now);
        }
        if (secondsUntil(day.nextTime, now) == 0) {
            // The prayer time has arrived: move on to the next one at once.
            day = new PrayerDay(this, new Date(now.getTime() + 1000));
            renderMinute(now);
        }
        renderCountdown(day, now, archFocused);
    }

    private void renderMinute(Date now) {
        if (!skyAt(day, now).key.equals(sky.key) && recolour()) return;   // built again, with this minute in it
        readClockFormat();
        Date from = day.times[PrayerDay.SUNRISE], to = day.times[PrayerDay.MAGHRIB];
        boolean up = !now.before(from) && now.before(to);
        String view = Views.of(this, now);
        // An occasion may have a place of its own in the window.
        viewName.setText(sky.placed() ? "" : t.viewToday(t.place(Views.city(this, t, view), Views.country(this, t, view))));
        refreshNote();
        window.show(sky, up ? (float) (now.getTime() - from.getTime()) / (to.getTime() - from.getTime()) : -1, day.hijriDay, view);
        clock.setText(displayTime(now, 0.4f));
        gdate.setText(gregorian(now));
        hdate.setText(hijri(day));
        styleWeather();

        String[] names = t.prayerNames();
        if (day.friday) names[PrayerDay.DHUHR] = t.jumuah();
        String nextTime = time(day.nextTime, 1f).toString();
        String label = t.nextPrayer(), name = names[day.nextIndex];
        String sub = t.adhanAt() + " " + nextTime, sub2 = "";
        if (day.friday && day.nextIndex == PrayerDay.DHUHR) label = t.jumuahLabel();
        if (day.kahf) sub2 = t.kahf();
        if (day.ramadan) {
            sub2 = t.suhoorEnds(hourMinute(day.suhoorEnd));
            if (day.nextIndex == PrayerDay.MAGHRIB) {
                if (sky.occasion == null) name = t.iftar();
                sub = sky.occasion == null ? t.prayerNames()[PrayerDay.MAGHRIB] + " " + nextTime : t.iftarAt() + " " + hourMinute(day.nextTime);
            }
        }
        int fast = Occasion.fast(day, Prefs.occasions(this));
        if (fast != 0) sub2 = t.fast(fast, day.evening);
        // The city when there is room for it: the second line takes its place.
        if (!Prefs.cityConfirmed(this)) sub2 = t.unconfirmed(t.city());
        if (sub2.isEmpty()) sub += t.sep() + t.city();
        if (sky.occasion != null) label = t.occasion(sky.occasion, day.hijriYear);
        // "Maghrib in" over the countdown, so the number says what it counts to.
        name = t.chip(name);
        archLabel.setText(label);
        archName.setText(name);
        archSub.setText(t.d(sub));
        archSub2.setText(t.d(sub2));
        archSub2.setVisibility(sub2.isEmpty() ? View.GONE : View.VISIBLE);

        for (int i = 0; i < 6; i++) {
            String tag = i == day.nowIndex ? t.nowTag() : (i == day.nextIndex ? t.nextTag() : "");
            if (day.ramadan && i == PrayerDay.FAJR) tag = t.suhoorTag();
            if (day.ramadan && i == PrayerDay.MAGHRIB) tag = t.iftarTag();
            boolean past = i != day.nextIndex && !day.times[i].after(now);
            boolean current = i == day.nowIndex, next = i == day.nextIndex;
            boolean bold = current || next;
            int fg = current ? Tokens.CURRENT_TEXT : next ? Tokens.GOLD_400 : past ? sky.quiet() : Tokens.PLASTER_100;
            // Status and remote focus must remain distinguishable from across the room.
            if (current || next) {
                int tint = current ? Tokens.CURRENT_FILL : Sky.mix(sky.card(), Tokens.GOLD_400, 0.1f);
                Glass g = new Glass(Glass.CELL, Sky.alpha(tint, 0.95f));
                g.setStroke(Ui.ipx(2), fg);
                cell[i].setBackground(g);
            } else {
                cell[i].setBackground(null);
            }
            cellTag[i].setText(tag);
            cellName[i].setText(names[i]);
            cellTime[i].setText(time(day.times[i], 0.55f));
            Typeface tf = bold ? ui600 : ui400;
            for (TextView v : new TextView[] {cellTag[i], cellName[i], cellTime[i]}) v.setTextColor(fg);
            cellTag[i].setTypeface(ui400);
            cellName[i].setTypeface(tf);
            cellTime[i].setTypeface(tf);
            if (!t.ar) cellTag[i].setLetterSpacing(0.1f);
        }
    }

    /**
     * The hour or the occasion has turned while Home is in front: the same screen in the new colours, focus where it
     * was. Not under something open over it, which waits for the next minute.
     */
    private boolean recolour() {
        if (covered() || chooser != null || greeting != null) return false;
        int at = currentNode();
        sameApps = true;
        build();
        if (at >= 0 && nodes[at] != null) nodes[at].requestFocus();
        return true;
    }

    // ---------------------------------------------------------------- greeting

    /** Opens Ramadan and the two Eids with {@link Greeting}, once each (pref greeted), when Home is in front and clear. */
    private void greet() {
        Occasion o = sky.occasion;
        if (o == null || !o.greets() || shift != 0 || greeting != null || covered() || chooser != null) return;
        if (!greetingKey(o).equals(prefs().getString("greeted", ""))) showGreeting(o);
    }

    private String greetingKey(Occasion o) {
        return o + "/" + day.hijriYear;
    }

    private void showGreeting(Occasion o) {
        if (greeting != null || covered() || chooser != null) return;
        Sky colours = sky.occasion == o ? sky : Sky.at(day, now(), o);
        greeting = new Greeting(this, colours, day, o);
        root.addView(greeting, new FrameLayout.LayoutParams(-1, -1));
    }

    /** seen: it was closed on purpose, so it doesn't come back this year. */
    private void closeGreeting(boolean seen) {
        if (greeting == null) return;
        if (seen && shift == 0 && sky.occasion != null) prefs().edit().putString("greeted", greetingKey(sky.occasion)).apply();
        View was = greeting;
        greeting = null;
        was.animate().cancel();
        was.animate().alpha(0).setDuration(Tokens.MOTION_OVERLAY_FADE_MS).withEndAction(() -> {
            if (was.getParent() != null) ((ViewGroup) was.getParent()).removeView(was);
        }).start();
    }

    // ---------------------------------------------------------------- focus

    private void onNodeFocused(int n) {
        setArchFocused(n == PRAYER);
        boolean quick = n >= WIFI && n <= SETTINGS;
        quickLabel.setText(quick ? nodeLabel[n] : "");
        gdate.setVisibility(quick ? View.INVISIBLE : View.VISIBLE);   // the name takes its place on the line
        List<String> h = new ArrayList<>();
        if (n == RADIO || n == QURAN) {
            h.add(t.hintOk(Radio.active(this, n == QURAN) ? t.radioStop() : playWords(Radio.choice(this, n == QURAN))));
            h.add(t.hintRadioMore(n == QURAN));
        } else if (n == WIFI) {
            // The network's name only while the button is focused.
            String ssid = ssid();
            h.add(t.hintOk(ssid == null ? t.network() : t.network() + t.sep() + ssid));
        } else if (n == PRAYER) {
            h.add(t.hintOk(t.today()));
            h.add(t.hintApps());
        } else {
            h.add(t.hintOk(n >= APP0 && n < APP0 + apps.size() ? t.open(nodeLabel[n]) : nodeLabel[n]));
        }
        setHints(hints, h);
    }

    private void setArchFocused(boolean f) {
        archFocused = f;
        if (arch != null) render(false);
    }

    // ---------------------------------------------------------------- radio

    /** One tap plays this card's last choice. Only the playing card shows live bars. */
    private final class AudioTile extends FocusTile {
        final boolean reciter;
        final Icon source, control;
        final TextView title, detail, status, more;
        final RadioBars bars;

        AudioTile(boolean reciter) {
            super(MainActivity.this, Glass.PANEL);
            this.reciter = reciter;
            setFocusScale(CARD_SCALE);
            LinearLayout col = new LinearLayout(MainActivity.this);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.CENTER_VERTICAL);
            col.setPadding(Ui.ipx(24), 0, Ui.ipx(24), 0);
            LinearLayout header = new LinearLayout(MainActivity.this);
            header.setGravity(Gravity.CENTER_VERTICAL);
            source = new Icon(MainActivity.this, reciter ? Icon.BOOK : Icon.RADIO, 1.7f);
            header.addView(source, new LinearLayout.LayoutParams(Ui.ipx(36), Ui.ipx(36)));
            title = text(ui600, 28, Tokens.PLASTER_100);
            title.setText(t.audioTitle(reciter));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
            lp.setMarginStart(Ui.ipx(14));
            header.addView(title, lp);
            col.addView(header);
            detail = text(ui400, 21, sky.quiet());
            detail.setSingleLine(true);
            detail.setEllipsize(TextUtils.TruncateAt.END);
            col.addView(detail);
            LinearLayout line = new LinearLayout(MainActivity.this);
            line.setGravity(Gravity.CENTER_VERTICAL);
            control = new Icon(MainActivity.this, Icon.PLAY, 2f);
            line.addView(control, new LinearLayout.LayoutParams(Ui.ipx(28), Ui.ipx(28)));
            status = text(ui500, 21, Tokens.PLASTER_100);
            status.setSingleLine(true);
            status.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, -2, 1);
            slp.setMarginStart(Ui.ipx(10));
            line.addView(status, slp);
            bars = new RadioBars(MainActivity.this, 5);
            line.addView(bars, new LinearLayout.LayoutParams(Ui.ipx(40), Ui.ipx(32)));
            LinearLayout.LayoutParams bottom = new LinearLayout.LayoutParams(-1, -2);
            bottom.topMargin = Ui.ipx(8);
            col.addView(line, bottom);
            // On the card itself while it is focused: the rest is one long press away.
            more = text(ui400, 20, Tokens.FOCUS_TEXT);
            more.setText(t.holdOptions());
            more.setSingleLine(true);
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(-2, -2);
            mlp.topMargin = Ui.ipx(2);
            col.addView(more, mlp);
            addView(col, new FrameLayout.LayoutParams(-1, -1));
            setLook(f -> refresh());
            setOnClickListener(v -> Radio.toggle(MainActivity.this, reciter));
            float width = skyTemp == null ? QUARTER : APP_W;
            float x = END_HALF + HALF - width - (reciter ? 0 : width + GAP);
            placeTile(this, x, TOP + ROW + GAP, width, ROW);
        }

        void refresh() {
            Radio.Station choice = Radio.choice(MainActivity.this, reciter);
            boolean on = Radio.active(MainActivity.this, reciter);
            boolean playing = on && Radio.state() == Radio.PLAYING;
            boolean focused = isFocused();
            int ink = focused ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100;
            int accent = focused ? Tokens.FOCUS_TEXT : Tokens.GOLD_400;
            title.setTextColor(ink);
            more.setVisibility(focused ? VISIBLE : INVISIBLE);
            source.setColor(accent);
            detail.setText(reciter ? t.station(choice) : t.stationWhere(choice));
            detail.setTextColor(focused ? ink : sky.quiet());
            status.setText(on ? t.radioStatus(choice, Radio.state()) : playWords(choice));
            status.setTextColor(on ? accent : ink);
            control.setKind(on ? Icon.STOP : Icon.PLAY);
            control.setColor(accent);
            bars.setLive(playing);
            bars.setVisibility(playing ? VISIBLE : GONE);
            bars.setColor(accent);
            setRest(0, Tokens.GOLD_400_60, on ? 2 : 0);
            setContentDescription(title.getText() + t.sep() + t.stationChoice(choice) + t.sep() + status.getText());
        }
    }

    private void styleRadio() {
        broadcast.refresh();
        quran.refresh();
        if (radioCard == null) {
            int n = currentNode();
            if ((n == RADIO || n == QURAN) && !covered()) onNodeFocused(n);
            return;
        }
        Radio.Station station = Radio.choice(this, panelReciter);
        boolean on = Radio.active(this, panelReciter);
        int state = on ? Radio.state() : Radio.OFF;
        cardTitle.setText(t.station(station));
        cardStatus.setText(t.stationWhere(station) + t.sep() + (!on && station.surah > 0 && Surahs.place(this) > 0 ? playWords(station) : t.radioStatus(station, state)));
        cardBars.setLive(state == Radio.PLAYING);
        boolean midway = !on && station.surah > 0 && Surahs.place(this) > 0;
        playLabel.setText(on ? t.radioStop() : midway ? t.radioResume() : t.radioPlay());
        playIcon.setKind(on ? Icon.STOP : Icon.PLAY);
        darkLabel.setText(on ? t.screenOff() : t.playDark());
        for (View b : new View[] {cardPlay, cardSurah, cardStation, cardDark}) if (b != null && b.isFocused()) cardHints(b);
    }

    private void showRadioCard(boolean reciter) {
        panelReciter = reciter;
        if (greeting != null) return;
        if (radioCard != null || card != null || inputsPanel != null) return;
        radioCard = new LinearLayout(this);
        radioCard.setOrientation(LinearLayout.VERTICAL);
        radioCard.setPadding(Ui.ipx(36), Ui.ipx(30), Ui.ipx(36), Ui.ipx(30));
        Backdrop.panel(radioCard, sky, rtl);
        radioCard.setClipChildren(false);
        radioCard.setClipToPadding(false);

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        cardBars = new RadioBars(this, 5);
        cardBars.setColor(Tokens.GOLD_400);
        top.addView(cardBars, new LinearLayout.LayoutParams(Ui.ipx(72), Ui.ipx(64)));
        LinearLayout words = new LinearLayout(this);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView label = caps(text(ui400, 20, sky.quiet()));
        label.setText(t.audioTitle(reciter));
        label.setTextColor(Tokens.GOLD_400);
        cardTitle = text(displayBold, 48, Tokens.PLASTER_100);
        cardStatus = text(ui400, 24, Tokens.GOLD_400);
        words.addView(label);
        words.addView(cardTitle);
        words.addView(cardStatus);
        lineHeight(cardTitle, 1.15f);
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(0, -2, 1);
        wlp.setMarginStart(Ui.ipx(28));
        top.addView(words, wlp);
        radioCard.addView(top);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setClipChildren(false);
        playIcon = new Icon(this, Icon.PLAY, 2f);
        playLabel = text(ui400, 24, Tokens.PLASTER_100);
        cardPlay = radioButton(playIcon, playLabel, t.radioPlay());
        cardPlay.setOnClickListener(v -> Radio.toggle(this, reciter));
        cardSurah = null;
        if (reciter) {
            cardSurah = radioButton(new Icon(this, Icon.BOOK, 2f), text(ui400, 24, Tokens.PLASTER_100), t.surah());
            cardSurah.setOnClickListener(v -> { asked = cardSurah; openSurahs(s -> Radio.recite(this, s)); });
        }
        cardStation = radioButton(new Icon(this, Icon.RADIO, 2f),
            text(ui400, 24, Tokens.PLASTER_100), t.sourceRow(reciter));
        cardStation.setOnClickListener(v -> {
            asked = cardStation;
            openStations(reciter, station -> {
                Radio.remember(this, station);
                styleRadio();
            });
        });
        darkLabel = text(ui400, 24, Tokens.PLASTER_100);
        cardDark = radioButton(new Icon(this, Icon.MOON, 2f), darkLabel, t.screenOff());
        cardDark.setOnClickListener(v -> {
            closeRadioCard(true);
            Radio.play(this, reciter);
            ScreenOffActivity.start(this);
        });
        float r = FocusTile.REACH;
        buttons.addView(cardPlay, new LinearLayout.LayoutParams(-2, Ui.ipx(68 + 2 * r)));
        for (FocusTile b : new FocusTile[] {cardSurah, cardStation, cardDark}) {
            if (b == null) continue;
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-2, Ui.ipx(68 + 2 * r));
            blp.setMarginStart(Ui.ipx(16 - 2 * r));
            buttons.addView(b, blp);
        }
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-2, -2);
        blp.topMargin = Ui.ipx(28 - r);
        blp.setMarginStart(-Ui.ipx(r));
        radioCard.addView(buttons, blp);

        TextView note = text(ui400, 20, sky.quiet());
        note.setText(t.radioNote());
        LinearLayout.LayoutParams nlp = new LinearLayout.LayoutParams(-1, -2);
        nlp.topMargin = Ui.ipx(20 - r);
        radioCard.addView(note, nlp);

        // Hangs from the radio's card, over the prayer times and the apps.
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Ui.ipx(reciter ? 1010 : 720), -2, Gravity.TOP | Gravity.END);
        lp.setMarginEnd(Ui.ipx(START));
        lp.topMargin = Ui.ipx(Tokens.LAYOUT_BENTO_TIMES_TOP);
        root.addView(radioCard, lp);
        focusable(false);
        styleRadio();
        cardPlay.requestFocus();
        cardHints(cardPlay);
    }

    private void cardHints(View focused) {
        if (radioCard == null || hints == null) return;
        List<String> h = new ArrayList<>();
        h.add(t.hintOk(focused == cardDark ? darkLabel.getText().toString() : focused == cardStation ? t.sourceRow(panelReciter) : focused == cardSurah ? t.surahPick()
            : playLabel.getText().toString()));
        h.add(t.hintClose());
        setHints(hints, h);
    }

    @Override
    LinearLayout hintLine() {
        return hints;
    }

    private int beforeChooser;

    /** Return focus to the tile under the chooser, or to Station when the radio card is open. */
    @Override
    void onChooser(boolean open) {
        if (radioCard == null) {
            if (open) beforeChooser = currentNode();
            focusable(!open);
            if (!open) nodes[beforeChooser == COFFEE && nodes[COFFEE] != null ? COFFEE : PRAYER].requestFocus();
            return;
        }
        for (View b : new View[] {cardPlay, cardSurah, cardStation, cardDark}) if (b != null) b.setFocusable(!open);
        if (!open) asked.requestFocus();
    }

    /** A 68px pill on the card with an icon: lapis at rest, glass when focused. */
    private FocusTile radioButton(Icon icon, TextView v, String label) {
        FocusTile b = new FocusTile(this, 34);
        b.setRest(Sky.alpha(sky.shade, 0.82f), sky.line(), 2);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Ui.ipx(28), 0, Ui.ipx(32), 0);
        v.setText(label);
        v.setSingleLine(true);
        row.addView(icon, new LinearLayout.LayoutParams(Ui.ipx(26), Ui.ipx(26)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.setMarginStart(Ui.ipx(12));
        row.addView(v, lp);
        b.addView(row, new FrameLayout.LayoutParams(-2, -1));
        b.setLook(f -> {
            int c = f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100;
            v.setTextColor(c);
            icon.setColor(c);
            if (f) cardHints(b);
        });
        return b;
    }

    private void closeRadioCard(boolean focusPill) {
        if (radioCard == null) return;
        if (chooser != null) closeChooser();
        root.removeView(radioCard);
        radioCard = null;
        focusable(true);
        if (focusPill) nodes[panelReciter ? QURAN : RADIO].requestFocus();
    }

    /** Whether something is open over Home, which then keeps focus to itself. */
    private boolean covered() {
        return card != null || radioCard != null || inputsPanel != null;
    }

    private void focusable(boolean on) {
        for (View n : nodes) if (n != null) n.setFocusable(on);
    }

    // ---------------------------------------------------------------- inputs

    /**
     * design/Inputs.dc.html: a 600px panel on the end side over a scrim, one row per source with its badge, name
     * and whether something is plugged in. OK switches to it, Back closes; the first row takes focus.
     */
    private void showInputsPanel(List<Inputs.Source> sources) {
        if (inputsPanel != null || card != null) return;
        closeGreeting(true);
        closeRadioCard(false);
        inputsPanel = new FrameLayout(this);
        inputsPanel.setBackgroundColor(Tokens.SCRIM_PANEL);
        inputsPanel.setClipChildren(false);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPaddingRelative(Ui.ipx(56), Ui.ipx(56), Ui.ipx(48), Ui.ipx(56));
        Backdrop.panel(panel, sky, rtl);
        panel.setClipChildren(false);
        panel.setClipToPadding(false);

        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        Icon mihrab = new Icon(this, Icon.INPUT, 1.6f);
        mihrab.setColor(Tokens.GOLD_400);
        head.addView(mihrab, new LinearLayout.LayoutParams(Ui.ipx(56), Ui.ipx(56)));
        TextView title = text(displayBold, 56, Tokens.PLASTER_100);
        title.setText(t.inputs());
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-2, -2);
        tlp.setMarginStart(Ui.ipx(18));
        head.addView(title, tlp);
        lineHeight(title, 1.1f);
        panel.addView(head);

        // The rows scroll if a TV lists more than fit; moving focus to a row brings it into view.
        float r = FocusTile.REACH;
        LinearLayout rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        rows.setClipChildren(false);
        inputRows.clear();
        for (Inputs.Source s : sources) {
            FocusTile row = inputRow(s);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Ui.ipx(104 + 2 * r));
            if (!inputRows.isEmpty()) lp.topMargin = Ui.ipx(14 - 2 * r);
            rows.addView(row, lp);
            inputRows.add(row);
        }
        // None listed now (the button can outlive them): say so, and look again on OK.
        if (sources.isEmpty()) {
            TextView none = text(ui400, 26, Tokens.PLASTER_100);
            none.setText(t.inputsNone());
            rows.addView(none);
            FocusTile again = cardButton(t.inputsRefresh());
            again.setOnClickListener(v -> {
                closeInputsPanel(false);
                showInputsPanel(Inputs.list(this));
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, Ui.ipx(68 + 2 * r));
            lp.topMargin = Ui.ipx(24);
            rows.addView(again, lp);
            inputRows.add(again);
        }
        ScrollView scroll = new ScrollView(this);
        scroll.setClipChildren(false);
        scroll.setClipToPadding(false);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.addView(rows);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, 0, 1);
        slp.topMargin = Ui.ipx(32 - r);
        slp.setMarginStart(-Ui.ipx(r));
        slp.setMarginEnd(-Ui.ipx(r));
        panel.addView(scroll, slp);

        LinearLayout panelHints = new LinearLayout(this);
        List<String> h = new ArrayList<>();
        h.add(t.hintOk(sources.isEmpty() ? t.inputsRefresh() : t.inputSwitch()));
        h.add(t.hintClose());
        setHints(panelHints, h);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-2, -2);
        hlp.topMargin = Ui.ipx(24);
        panel.addView(panelHints, hlp);

        inputsPanel.addView(panel, new FrameLayout.LayoutParams(Ui.ipx(600), -1, Gravity.END));
        root.addView(inputsPanel, new FrameLayout.LayoutParams(-1, -1));
        focusable(false);
        inputRows.get(0).requestFocus();
    }

    /**
     * One source: a badge (H1, AV…), its name over Connected / Not connected, and a dot that is filled when on.
     * Where the TV doesn't report it, just the badge and the name.
     */
    private FocusTile inputRow(Inputs.Source s) {
        FocusTile b = new FocusTile(this, Tokens.RADIUS_ROW);
        b.setRest(0, 0, 0).setFocusScale(Tokens.FOCUS_SCALE_ROW);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Ui.ipx(24), 0, Ui.ipx(24), 0);

        TextView badge = text(ui600, 16, Tokens.PLASTER_100);
        badge.setText(s.badge);
        badge.setGravity(Gravity.CENTER);
        badge.setSingleLine(true);
        badge.setTextDirection(View.TEXT_DIRECTION_LTR);
        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setColor(sky.shade);
        badgeBg.setCornerRadius(Ui.px(Tokens.RADIUS_BADGE));
        badge.setBackground(badgeBg);
        row.addView(badge, new LinearLayout.LayoutParams(Ui.ipx(60), Ui.ipx(44)));

        LinearLayout words = new LinearLayout(this);
        words.setOrientation(LinearLayout.VERTICAL);
        boolean known = s.connected != null, on = !known || s.connected;
        int rest = on ? Tokens.PLASTER_100 : sky.quiet();
        TextView name = text(ui500, 30, rest);
        name.setText(s.tuner ? t.inputChannels() : s.name);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        TextView status = text(ui400, 20, rest);
        status.setText(on ? t.inputOn() : t.inputOff());
        status.setAlpha(0.8f);
        words.addView(name);
        if (known) words.addView(status);
        lineHeight(name, 1.2f);
        if (known) ((LinearLayout.LayoutParams) status.getLayoutParams()).topMargin += Ui.ipx(4);
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(0, -2, 1);
        wlp.setMarginStart(Ui.ipx(20));
        wlp.setMarginEnd(Ui.ipx(20));
        row.addView(words, wlp);

        View dot = new View(this);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setShape(GradientDrawable.OVAL);
        dot.setBackground(dotBg);
        if (known) row.addView(dot, new LinearLayout.LayoutParams(Ui.ipx(14), Ui.ipx(14)));

        b.addView(row, new FrameLayout.LayoutParams(-1, -1));
        b.setLook(f -> {
            int fg = f ? Tokens.FOCUS_TEXT : rest;
            name.setTextColor(fg);
            status.setTextColor(fg);
            badgeBg.setColor(f ? Tokens.FOCUS_TEXT : sky.shade);
            badge.setTextColor(f ? Tokens.FOCUS_FILL : Tokens.PLASTER_100);
            badgeBg.setStroke(f ? 0 : Ui.ipx(1), Tokens.LINE_SOFT);
            if (on) {
                dotBg.setColor(f ? Tokens.FOCUS_TEXT : Tokens.GOLD_400);
                dotBg.setStroke(0, 0);
            } else {
                dotBg.setColor(0);
                dotBg.setStroke(Ui.ipx(2), f ? Tokens.FOCUS_TEXT : sky.quiet());
            }
        });
        b.setOnClickListener(v -> {
            // The panel goes once the input has opened; if it won't, the row says so and OK tries again.
            if (tryLaunch(new Intent(s.open).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))) {
                closeInputsPanel(true);
                return;
            }
            status.setText(t.inputFailed());
            status.setTextColor(Tokens.FOCUS_TEXT);
            if (status.getParent() == null) words.addView(status);
        });
        return b;
    }

    private void closeInputsPanel(boolean focusButton) {
        if (inputsPanel == null) return;
        root.removeView(inputsPanel);
        inputsPanel = null;
        inputRows.clear();
        focusable(true);
        if (focusButton && nodes[INPUTS] != null) nodes[INPUTS].requestFocus();
    }

    // ---------------------------------------------------------------- reminder card

    /** "Asr in 13 minutes" at the bottom end, over the apps; it takes focus until Got it, Today's prayers or Back. */
    private void showReminder() {
        // Something is open over Home: it stays, and the reminder passes over it as it does over other apps.
        if ((chooser != null || radioCard != null || inputsPanel != null) && RemoteKeys.watch != null) {
            Date at = new Date();
            RemoteKeys.watch.showBanner(new PrayerDay(this, at), at);
            return;
        }
        if (card != null) dismissReminder();
        if (chooser != null) closeChooser();
        closeGreeting(false);   // it comes back after the reminder
        closeRadioCard(false);
        closeInputsPanel(false);
        Date now = now();
        day = new PrayerDay(this, now);
        cardFor = day.nextTime;
        readClockFormat();

        card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(Ui.ipx(36), Ui.ipx(32), Ui.ipx(36), Ui.ipx(32));
        Backdrop.panel(card, sky, rtl);
        card.setClipChildren(false);
        card.setClipToPadding(false);
        reminder = new PrayerNotice(this, t, sky, day, now);
        card.addView(reminder);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setClipChildren(false);
        cardOk = cardButton(t.apOk());
        cardOk.setOnClickListener(v -> dismissReminder());
        cardDay = cardButton(t.dayTitle());
        cardDay.setOnClickListener(v -> {
            dismissReminder();
            startSafely(new Intent(this, PrayerDayActivity.class));
        });
        float r = FocusTile.REACH;
        buttons.addView(cardOk, new LinearLayout.LayoutParams(-2, Ui.ipx(68 + 2 * r)));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-2, Ui.ipx(68 + 2 * r));
        dlp.setMarginStart(Ui.ipx(16 - 2 * r));
        buttons.addView(cardDay, dlp);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-2, -2);
        blp.topMargin = Ui.ipx(24 - r);
        blp.setMarginStart(-Ui.ipx(r));
        card.addView(buttons, blp);

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Ui.ipx(Tokens.LAYOUT_TOAST_WIDTH), -2, Gravity.BOTTOM | Gravity.END);
        lp.setMarginEnd(Ui.ipx(START));
        lp.bottomMargin = Ui.ipx(TOP);
        root.addView(card, lp);
        focusable(false);
        cardOk.requestFocus();
        refreshNote();
        reminderHints(t.apOk());
    }

    /** OK does what the focused button says. */
    private void reminderHints(String action) {
        if (card == null) return;
        List<String> h = new ArrayList<>();
        h.add(t.hintOk(action));
        h.add(t.hintBackHome().replace(t.home(), t.dismiss()));
        setHints(hints, h);
    }

    /** A 68px pill on the reminder card. */
    private FocusTile cardButton(String label) {
        FocusTile b = new FocusTile(this, 34);
        b.setRest(Sky.alpha(sky.shade, 0.82f), sky.line(), 2);
        TextView v = text(ui400, 24, Tokens.PLASTER_100);
        v.setText(label);
        v.setGravity(Gravity.CENTER);
        v.setPadding(Ui.ipx(32), 0, Ui.ipx(32), 0);
        b.addView(v, new FrameLayout.LayoutParams(-2, -1));
        b.setLook(f -> {
            v.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100);
            if (f) reminderHints(label);
        });
        return b;
    }

    private void dismissReminder() {
        if (card == null) return;
        root.removeView(card);
        card = null;
        reminder = null;
        focusable(true);
        nodes[PRAYER].requestFocus();
        refreshNote();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode();
        // Source, where the firmware leaves it to the app in front (CVTE) and nothing else opens the source menu.
        if (k == KeyEvent.KEYCODE_TV_INPUT) {
            Intent source = FirmwareKeys.sourceMenu(this);
            if (source != null) {
                if (e.getAction() == KeyEvent.ACTION_UP && !e.isCanceled()) {
                    try {
                        startActivity(source.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                    } catch (RuntimeException ignored) {
                        // Not exported or gone after all; the key just does nothing.
                    }
                }
                return true;
            }
        }
        if (greeting != null) {
            // Any button but the volume closes it; OK doesn't reach Home's own button behind it.
            if (k == KeyEvent.KEYCODE_VOLUME_UP || k == KeyEvent.KEYCODE_VOLUME_DOWN || k == KeyEvent.KEYCODE_VOLUME_MUTE) {
                return super.dispatchKeyEvent(e);
            }
            if (e.getAction() == KeyEvent.ACTION_DOWN && e.getRepeatCount() == 0) closeGreeting(true);
            return true;
        }
        if (heldOk(e)) return true;
        // The station list (from the radio's panel): Back steps back, Up/Down move through it.
        if (chooser != null) return chooserKey(e);
        if (inputsPanel != null) {
            if (k == KeyEvent.KEYCODE_BACK) {
                if (e.getAction() == KeyEvent.ACTION_UP) closeInputsPanel(true);
                return true;
            }
            if (k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN) {
                int i = inputRows.indexOf(getCurrentFocus());
                int to = i < 0 ? 0 : i + (k == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : -1);
                if (e.getAction() == KeyEvent.ACTION_DOWN && to >= 0 && to < inputRows.size()) inputRows.get(to).requestFocus();
                return true;
            }
            if (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT) return true;
            return super.dispatchKeyEvent(e);
        }
        if (radioCard != null) {
            if (k == KeyEvent.KEYCODE_BACK) {
                if (e.getAction() == KeyEvent.ACTION_UP) closeRadioCard(true);
                return true;
            }
            if (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT) {
                // Play, Surah, Station, Screen off from the start side; toward the end is Left in Arabic.
                boolean toEnd = (k == KeyEvent.KEYCODE_DPAD_RIGHT) != rtl;
                if (e.getAction() == KeyEvent.ACTION_DOWN) {
                    List<View> row = new ArrayList<>(java.util.Arrays.asList(cardPlay, cardSurah, cardStation, cardDark));
                    row.remove(null);
                    int i = row.indexOf(getCurrentFocus());
                    row.get(i < 0 ? 0 : Math.max(0, Math.min(row.size() - 1, i + (toEnd ? 1 : -1)))).requestFocus();
                }
                return true;
            }
            if (k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN) return true;
            return super.dispatchKeyEvent(e);
        }
        if (card != null) {
            if (k == KeyEvent.KEYCODE_BACK) {
                if (e.getAction() == KeyEvent.ACTION_UP) dismissReminder();
                return true;
            }
            if (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT) {
                // Got it sits at the start; toward the end is Today's prayers (Left in Arabic).
                boolean toEnd = (k == KeyEvent.KEYCODE_DPAD_RIGHT) != rtl;
                if (e.getAction() == KeyEvent.ACTION_DOWN) (toEnd ? cardDay : cardOk).requestFocus();
                return true;
            }
            if (k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN) return true;
            return super.dispatchKeyEvent(e);
        }
        if (k == KeyEvent.KEYCODE_BACK) {
            // Back on Home returns focus to the next prayer and never leaves Home.
            if (e.getAction() == KeyEvent.ACTION_UP) nodes[PRAYER].requestFocus();
            return true;
        }
        if (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT
                || k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN) {
            if (e.getAction() == KeyEvent.ACTION_DOWN) move(k);
            return true;
        }
        int node = currentNode();
        if (isOk(k) && (node == RADIO || node == QURAN)) {
            return holdOk(e, () -> nodes[node].performClick(), () -> showRadioCard(node == QURAN));
        }
        return super.dispatchKeyEvent(e);
    }

    /** The focus map (HANDOFF.md, "Home: the bento grid"), written for LTR; in Arabic every Left/Right swaps. */
    private void move(int key) {
        if (rtl && key == KeyEvent.KEYCODE_DPAD_LEFT) key = KeyEvent.KEYCODE_DPAD_RIGHT;
        else if (rtl && key == KeyEvent.KEYCODE_DPAD_RIGHT) key = KeyEvent.KEYCODE_DPAD_LEFT;
        int from = currentNode(), last = APP0 + apps.size();   // All apps
        if (from < 0) { nodes[PRAYER].requestFocus(); return; }
        boolean left = key == KeyEvent.KEYCODE_DPAD_LEFT, right = key == KeyEvent.KEYCODE_DPAD_RIGHT;
        boolean up = key == KeyEvent.KEYCODE_DPAD_UP, down = key == KeyEvent.KEYCODE_DPAD_DOWN;
        int to = -1;
        switch (from) {
            case PRAYER: to = right ? RADIO : down ? APP0 : -1; break;
            case RADIO: to = left ? PRAYER : right ? QURAN : up ? WIFI : Math.min(last, APP0 + COLS - 2); break;
            case QURAN: to = left ? RADIO : up ? SETTINGS : down ? Math.min(last, APP0 + COLS - 1) : -1; break;
            case NOTE: to = up ? last : -1; break;
            case WIFI: case INPUTS: case NIGHT: case COFFEE: case SETTINGS:
                // Along the clock's buttons, past those this TV doesn't have; before the first is the next prayer.
                if (down) to = from <= INPUTS ? RADIO : QURAN;
                else if (left || right) for (to = from + (right ? 1 : -1); to > PRAYER && to <= SETTINGS && nodes[to] == null; ) to += right ? 1 : -1;
                if (to > SETTINGS && !down) to = -1;
                break;
            default: {
                int i = from - APP0, col = i % COLS;
                if (left) to = col == 0 ? -1 : from - 1;
                else if (right) to = col == COLS - 1 || from == last ? -1 : from + 1;
                else if (up) to = i >= COLS ? from - COLS : col < COLS / 2 ? PRAYER : col == COLS - 1 ? QURAN : RADIO;
                // Down to the app below, or the end of a shorter second row.
                else if (i < COLS && last >= APP0 + COLS) to = Math.min(last, from + COLS);
                else if (nodes[NOTE].getVisibility() == View.VISIBLE) to = NOTE;
            }
        }
        if (to >= 0 && nodes[to] != null) {
            int direction = up ? View.FOCUS_UP : down ? View.FOCUS_DOWN :
                (left != rtl ? View.FOCUS_LEFT : View.FOCUS_RIGHT);
            nodes[to].requestFocus(direction);
        }
    }

    private int currentNode() {
        View f = getCurrentFocus();
        if (f == null) return -1;   // nodes has nulls of its own: Inputs on a TV without any
        for (int i = 0; i < NODES; i++) if (nodes[i] == f) return i;
        return -1;
    }
}
