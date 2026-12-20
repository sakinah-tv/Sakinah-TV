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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Afnon Home: a bento grid of cards under one dome. The next prayer in a window on the sky on the start side; the clock,
 * weather and radio on the end side; the day's six times; and the most used apps, with All apps last. The page and the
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
    private static final int PRAYER = 0, WIFI = 1, INPUTS = 2, NIGHT = 3, SETTINGS = 4, RADIO = 5, APP0 = 6;
    private static final int COLS = 6, APPS = 2 * COLS - 1, NODES = APP0 + APPS + 1;

    private final View[] nodes = new View[NODES];
    private final TextView[] cellTag = new TextView[6], cellName = new TextView[6], cellTime = new TextView[6];
    private final View[] cell = new View[6];
    private final String[] nodeLabel = new String[NODES];

    private TextView clock, gdate, hdate;
    /** The weather card; null while it is off. */
    private Icon skyIcon;
    private TextView skyTemp, skyWords, skyHigh, skyLow;
    private LinearLayout hints;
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
    /** The reminder card (design/Home.dc.html, mode "approach") and the prayer it is for. */
    private LinearLayout card;
    private FocusTile cardOk, cardDay;
    private Date cardFor;
    /** The radio's card and, while open, its panel (holding OK on the card). */
    private Icon radioIcon, playIcon;
    private RadioBars homeBars, cardBars;
    private TextView radioName, radioWhere, radioLabel, cardTitle, cardStatus, playLabel;
    private LinearLayout radioCard;
    /** The panel's buttons from the start side: Play/Stop, Station, Screen off. */
    private FocusTile cardPlay, cardStation, cardDark;
    /** The Inputs side panel (design/Inputs.dc.html) while open, and its rows top to bottom. */
    private FrameLayout inputsPanel;
    private final List<FocusTile> inputRows = new ArrayList<>();
    private final Radio.Listener onRadio = state -> styleRadio();
    /** Test only (shiftTo): how far Home's clock is moved. */
    private long shift;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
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
        runTest(intent);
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
            for (int k = 0; k < Radio.STATIONS.length; k++) if (Radio.STATIONS[k].id.equals(station)) Radio.switchTo(this, k);
        }
        String kind = i == null ? null : i.getStringExtra("test");
        if (kind == null) return;
        i.removeExtra("test");
        if ("reminder".equals(kind)) root.post(() -> {
            showReminder();
            if (Prefs.remindVoice(this)) Announce.before(this, day.nextIndex, day.friday);
        });
        else if ("friday".equals(kind) || "now".equals(kind) || hijriTest(kind) != null) shiftTo(kind);
        else if ("greeting".equals(kind)) root.post(() -> {
            Occasion o = sky.occasion != null && sky.occasion.greets() ? sky.occasion : Occasion.RAMADAN;
            showGreeting(o);
        });
        else if ("radio".equals(kind)) Radio.toggle(this);
        else if ("inputs".equals(kind)) root.post(() -> { if (nodes[INPUTS] != null) nodes[INPUTS].performClick(); });
        else if ("inputs-panel".equals(kind)) root.post(() -> {
            List<Inputs.Source> sources = Inputs.list(this);
            if (!sources.isEmpty()) showInputsPanel(sources);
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
    }

    @Override
    protected void onPause() {
        Reminders.home = null;
        Radio.unlisten(onRadio);
        super.onPause();
    }

    @Override
    void onTick() {
        render(false);
        if (skyTemp != null) Weather.refresh(this, this::styleWeather);
        greet();
        // The prayer the card was about has arrived (the call takes over) or the card outlived its prayer.
        if (card != null && day != null && !day.nextTime.equals(cardFor)) dismissReminder();
    }

    // ---------------------------------------------------------------- layout

    @Override
    void build() {
        newRoot();
        card = null;   // a reminder card went with the old root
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
        nodes[RADIO] = radioTile();
        prayerTimes();

        appTiles = new FrameLayout(this);
        appTiles.setClipChildren(false);
        root.addView(appTiles, new FrameLayout.LayoutParams(-1, -1));
        placeApps();

        hints = new LinearLayout(this);
        hints.setOrientation(LinearLayout.HORIZONTAL);
        place(hints, START, Tokens.LAYOUT_BENTO_HINTS_TOP, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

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

        // From the end side: Settings, night mode, Inputs (on a TV that has any) and Wi-Fi, 16px apart.
        nodes[SETTINGS] = settingsButton();
        nodes[NIGHT] = nightButton();
        nodes[INPUTS] = inputsButton();
        nodes[WIFI] = roundButton(new Icon(this, Icon.WIFI, 2f), nodes[INPUTS] != null ? 3 : 2, t.network(), WIFI,
            v -> startSafely(new Intent(Settings.ACTION_WIFI_SETTINGS)));
    }

    /** A 72px round button on the clock card, the place-th from its end. */
    private FocusTile roundButton(Icon icon, int place, String label, int node, View.OnClickListener click) {
        FocusTile b = new FocusTile(this, 36);
        b.setRest(Sky.alpha(sky.shade, 0.82f), sky.line(), 1.5f);
        b.addView(icon, new FrameLayout.LayoutParams(Ui.ipx(34), Ui.ipx(34), Gravity.CENTER));
        b.setContentDescription(label);
        b.setLook(f -> icon.setColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100));
        b.setOnClickListener(click);
        nodeLabel[node] = label;
        placeEnd(b, START + 28 + place * (72 + 16), TOP + 28, 72, 72);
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
        skyTemp = text(numbers, Tokens.FONT_SIZE_TITLE_L, Tokens.PLASTER_100);
        TextView city = text(ui400, 22, sky.quiet());
        city.setText(t.city());
        city.setSingleLine(true);
        city.setEllipsize(TextUtils.TruncateAt.END);
        city.setGravity(Gravity.END);
        top.addView(skyIcon, new LinearLayout.LayoutParams(Ui.ipx(64), Ui.ipx(64)));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-2, -2);
        tlp.setMarginStart(Ui.ipx(18));
        top.addView(skyTemp, tlp);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, -2, 1);
        clp.setMarginStart(Ui.ipx(16));
        top.addView(city, clp);
        lineHeight(skyTemp, 1.1f);
        col.addView(top, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout line = new LinearLayout(this);
        line.setGravity(Gravity.CENTER_VERTICAL);
        skyWords = text(ui400, 24, Tokens.PLASTER_100);
        skyWords.setSingleLine(true);
        skyWords.setEllipsize(TextUtils.TruncateAt.END);
        skyHigh = text(ui400, 22, sky.quiet());
        skyLow = text(ui400, 22, sky.quiet());
        line.addView(skyWords, new LinearLayout.LayoutParams(0, -2, 1));
        for (TextView v : new TextView[] {skyHigh, skyLow}) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.setMarginStart(Ui.ipx(16));
            line.addView(v, lp);
        }
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(-1, -2);
        llp.topMargin = Ui.ipx(12);
        col.addView(line, llp);
        place(col, END_HALF + 28, TOP + ROW + GAP, QUARTER - 56, ROW);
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
        for (int i = 0; i < 6; i++) {
            LinearLayout v = new LinearLayout(this);
            v.setOrientation(LinearLayout.VERTICAL);
            v.setGravity(Gravity.CENTER_VERTICAL);
            v.setPadding(Ui.ipx(24), 0, Ui.ipx(24), 0);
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
            place(v, START + i * (w + Tokens.LAYOUT_GAP_PRAYER_CELLS), Tokens.LAYOUT_BENTO_TIMES_TOP, w, Tokens.LAYOUT_BENTO_TIMES_HEIGHT);
        }
    }

    private View settingsButton() {
        return roundButton(new Icon(this, Icon.GEAR, 1.8f), 0, t.settings(), SETTINGS,
            v -> startSafely(new Intent(this, SettingsActivity.class)));
    }

    /**
     * Night mode, beside Settings: a full moon with a star while it is off, a sun while it is on. OK switches at
     * once: every colour comes from {@link Tokens}, so Home is built again in the new palette (with the apps it
     * already has) and focus stays here.
     */
    private View nightButton() {
        return roundButton(new Icon(this, Tokens.night ? Icon.SUN : Icon.NIGHT, 1.8f), 1,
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
        return roundButton(new Icon(this, Icon.INPUT, 1.8f), 2, t.inputs(), INPUTS, v -> {
            Intent screen = Inputs.screen(this);
            if (screen != null) startSafely(screen.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            else showInputsPanel(Inputs.list(this));
        });
    }

    // ---------------------------------------------------------------- apps

    private void loadApps() {
        List<String> all = Apps.sorted(this, t);
        if (!installed.containsAll(all) || installed.size() != all.size()) icons.clear();
        installed = all;
        apps = new ArrayList<>(all.subList(0, Math.min(APPS, all.size())));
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
            b.setFocusable(!covered());
            hearFocus(APP0 + i);
        }
    }

    private FocusTile appTile(String pkg, int node) {
        FocusTile b = new FocusTile(this, Tokens.RADIUS_TILE);
        b.setRest(0, 0, 0);   // its ground is on the backdrop
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(Ui.ipx(24), Ui.ipx(22), Ui.ipx(24), Ui.ipx(20));
        ImageView icon = new ImageView(this);
        icon.setScaleType(ImageView.ScaleType.FIT_START);
        if (!icons.containsKey(pkg)) icons.put(pkg, Apps.icon(this, pkg));
        Apps.showIcon(icon, icons.get(pkg));
        String name = Apps.name(this, t, pkg);
        TextView label = text(ui500, Apps.isLatin(name) ? 24 : 26, Tokens.PLASTER_100);
        label.setText(name);
        label.setSingleLine(true);
        label.setEllipsize(TextUtils.TruncateAt.END);
        col.addView(icon, new LinearLayout.LayoutParams(Ui.ipx(56), Ui.ipx(56)));
        col.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1));
        col.addView(label, new LinearLayout.LayoutParams(-1, -2));
        b.addView(col, new FrameLayout.LayoutParams(-1, -1));
        b.setLook(f -> label.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100));
        b.setOnClickListener(v -> Apps.launch(this, pkg));
        nodeLabel[node] = name;
        return b;
    }

    private FocusTile allAppsTile(int node) {
        FocusTile b = new FocusTile(this, Tokens.RADIUS_TILE);
        b.setRest(0, Sky.alpha(sky.light, 0.5f), 2).setDashed();
        TextView label = text(ui400, 24, Tokens.PLASTER_100);
        label.setText(t.all(installed.size()));
        label.setPadding(Ui.ipx(24), Ui.ipx(20), Ui.ipx(24), Ui.ipx(20));
        label.setGravity(Gravity.BOTTOM | Gravity.START);
        b.addView(label, new FrameLayout.LayoutParams(-1, -1));
        b.setLook(f -> label.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100));
        b.setOnClickListener(v -> startActivity(new Intent(this, AllAppsActivity.class)));
        nodeLabel[node] = t.allTitle();
        return b;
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
        window.show(sky, up ? (float) (now.getTime() - from.getTime()) / (to.getTime() - from.getTime()) : -1, day.hijriDay);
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
            sub2 = t.suhoorEnds(time(day.suhoorEnd, 1f).toString());
            if (day.nextIndex == PrayerDay.MAGHRIB) {
                label = t.iftarIn();
                if (sky.occasion == null) name = t.iftar();
                sub = sky.occasion == null ? t.prayerNames()[PrayerDay.MAGHRIB] + " " + nextTime : t.iftarAt() + " " + nextTime;
            }
        }
        int fast = Occasion.fast(day, Prefs.occasions(this));
        if (fast != 0) sub2 = t.fast(fast, day.evening);
        // The city when there is room for it: the second line takes its place.
        if (sub2.isEmpty()) sub += t.sep() + t.city();
        if (sky.occasion != null) label = t.occasion(sky.occasion, day.hijriYear);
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
            int bg, fg, ring = 0;
            boolean bold;
            if (i == day.nowIndex) { bg = Tokens.CURRENT_FILL; fg = Tokens.CURRENT_TEXT; bold = true; }
            else if (i == day.nextIndex) { bg = Sky.alpha(sky.shade, 0.8f); fg = Tokens.GOLD_400; ring = Tokens.GOLD_400; bold = true; }
            else if (past) { bg = Sky.alpha(sky.shade, 0.62f); fg = sky.quiet(); bold = false; }
            else { bg = Sky.alpha(sky.shade, 0.8f); fg = Tokens.PLASTER_100; bold = false; }
            GradientDrawable g = new GradientDrawable();
            g.setCornerRadius(Ui.px(Tokens.RADIUS_CELL));
            g.setColor(bg);
            if (ring != 0) g.setStroke(Ui.ipx(3), ring);
            else if (i != day.nowIndex) g.setStroke(Ui.ipx(1.5f), sky.line());
            cell[i].setBackground(g);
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
        List<String> h = new ArrayList<>();
        if (n == RADIO) {
            h.add(t.hintOk(Radio.on() ? t.radioStop() : t.radioPlay()));
            h.add(t.hintRadioMore());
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

    /**
     * The radio's card: the station with its level bars, where it is and its state. OK plays and stops it; holding OK
     * opens the panel with Station and Screen off. A gold outline while it is on. With the weather off it is as wide
     * as the clock.
     */
    private View radioTile() {
        FocusTile b = new FocusTile(this, Tokens.RADIUS_PANEL);
        b.setFocusScale(CARD_SCALE);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_VERTICAL);
        col.setPadding(Ui.ipx(28), 0, Ui.ipx(28), 0);
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        homeBars = new RadioBars(this, 5);
        top.addView(homeBars, new LinearLayout.LayoutParams(Ui.ipx(60), Ui.ipx(52)));
        LinearLayout words = new LinearLayout(this);
        words.setOrientation(LinearLayout.VERTICAL);
        radioName = text(ui500, 26, Tokens.PLASTER_100);
        radioWhere = text(ui400, 20, sky.quiet());
        for (TextView v : new TextView[] {radioName, radioWhere}) {
            v.setSingleLine(true);
            v.setEllipsize(TextUtils.TruncateAt.END);
            words.addView(v);
        }
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(0, -2, 1);
        wlp.setMarginStart(Ui.ipx(20));
        top.addView(words, wlp);
        col.addView(top, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout line = new LinearLayout(this);
        line.setGravity(Gravity.CENTER_VERTICAL);
        radioIcon = new Icon(this, Icon.PLAY, 2f);
        radioLabel = text(ui400, 24, Tokens.PLASTER_100);
        radioLabel.setSingleLine(true);
        radioLabel.setEllipsize(TextUtils.TruncateAt.END);
        line.addView(radioIcon, new LinearLayout.LayoutParams(Ui.ipx(32), Ui.ipx(32)));
        LinearLayout.LayoutParams llp = new LinearLayout.LayoutParams(0, -2, 1);
        llp.setMarginStart(Ui.ipx(12));
        line.addView(radioLabel, llp);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-1, -2);
        blp.topMargin = Ui.ipx(18);
        col.addView(line, blp);
        b.addView(col, new FrameLayout.LayoutParams(-1, -1));
        nodes[RADIO] = b;
        b.setLook(f -> styleRadio());
        b.setOnClickListener(v -> Radio.toggle(this));
        boolean wide = skyTemp == null;
        placeTile(b, wide ? END_HALF : END_HALF + QUARTER + GAP, TOP + ROW + GAP, wide ? HALF : QUARTER, ROW);
        return b;
    }

    /** Puts the radio's card and its open panel in step with the radio. */
    private void styleRadio() {
        if (radioLabel == null || nodes[RADIO] == null) return;
        int state = Radio.state();
        boolean on = Radio.on(), playing = state == Radio.PLAYING, focused = nodes[RADIO].isFocused();
        Radio.Station station = Radio.station(this);
        nodeLabel[RADIO] = t.station(station);
        radioName.setText(t.station(station));
        radioWhere.setText(t.stationWhere(station));
        radioLabel.setText(on ? t.radioStatus(state) : t.radioPlay());
        radioIcon.setKind(on ? Icon.STOP : Icon.PLAY);
        homeBars.setLive(playing);
        int ink = focused ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100;
        radioName.setTextColor(ink);
        radioWhere.setTextColor(focused ? Tokens.FOCUS_TEXT : sky.quiet());
        radioLabel.setTextColor(focused ? Tokens.FOCUS_TEXT : on ? Tokens.GOLD_400 : Tokens.PLASTER_100);
        radioIcon.setColor(focused ? Tokens.FOCUS_TEXT : Tokens.GOLD_400);
        homeBars.setColor(focused ? Tokens.FOCUS_TEXT : Tokens.GOLD_400);
        ((FocusTile) nodes[RADIO]).setRest(0, Tokens.GOLD_400_60, on ? 2 : 0);   // its ground is on the backdrop
        if (focused && hints != null && !covered()) onNodeFocused(RADIO);   // OK now does the other thing
        if (radioCard != null) {
            cardTitle.setText(t.station(Radio.station(this)));
            cardStatus.setText(t.stationWhere(Radio.station(this)) + t.sep() + t.radioStatus(state));
            cardBars.setLive(playing);
            playLabel.setText(on ? t.radioStop() : t.radioPlay());
            playIcon.setKind(on ? Icon.STOP : Icon.PLAY);
            if (cardPlay != null && cardPlay.isFocused()) cardHints(cardPlay);   // OK now does the other thing
        }
    }

    /**
     * The panel under the radio's card: the station, its state and live bars; Play/Stop (focused), Station and Screen off.
     * Station opens Settings' station list over Home (groups, then stations); playing radio moves to the pick. Back
     * closes the panel and the radio carries on. Built like the reminder card, in the hour's colours.
     */
    private void showRadioCard() {
        if (greeting != null) return;
        if (radioCard != null || card != null || inputsPanel != null) return;
        radioCard = new LinearLayout(this);
        radioCard.setOrientation(LinearLayout.VERTICAL);
        radioCard.setPadding(Ui.ipx(36), Ui.ipx(30), Ui.ipx(36), Ui.ipx(30));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(sky.raised());
        bg.setCornerRadius(Ui.px(24));
        bg.setStroke(Ui.ipx(2), Tokens.GOLD_400_60);
        radioCard.setBackground(bg);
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
        label.setText(t.radio());
        cardTitle = text(displayBold, 48, Tokens.PLASTER_100);
        cardTitle.setText(t.station(Radio.station(this)));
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
        cardPlay.setOnClickListener(v -> Radio.toggle(this));
        cardStation = radioButton(new Icon(this, Icon.RADIO, 2f), text(ui400, 24, Tokens.PLASTER_100), t.stationRow());
        cardStation.setOnClickListener(v -> chooseStation(this::styleRadio));
        cardDark = radioButton(new Icon(this, Icon.MOON, 2f), text(ui400, 24, Tokens.PLASTER_100), t.screenOff());
        cardDark.setOnClickListener(v -> {
            closeRadioCard(true);
            ScreenOffActivity.start(this);
        });
        float r = FocusTile.REACH;
        buttons.addView(cardPlay, new LinearLayout.LayoutParams(-2, Ui.ipx(68 + 2 * r)));
        for (FocusTile b : new FocusTile[] {cardStation, cardDark}) {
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
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Ui.ipx(720), -2, Gravity.TOP | Gravity.END);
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
        h.add(t.hintOk(focused == cardDark ? t.screenOff() : focused == cardStation ? t.stationRow()
            : (Radio.on() ? t.radioStop() : t.radioPlay())));
        h.add(t.hintClose());
        setHints(hints, h);
    }

    @Override
    LinearLayout hintLine() {
        return hints;
    }

    /** The station list over the card: the card's buttons step aside, then Station takes focus back. */
    @Override
    void onChooser(boolean open) {
        if (radioCard == null) return;
        for (View b : new View[] {cardPlay, cardStation, cardDark}) b.setFocusable(!open);
        if (!open) cardStation.requestFocus();
    }

    /** A 68px pill on the card with an icon: lapis at rest, gold when focused. */
    private FocusTile radioButton(Icon icon, TextView v, String label) {
        FocusTile b = new FocusTile(this, 34);
        b.setRest(Tokens.LAPIS_900, Tokens.LINE_SOFT, 2);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(Ui.ipx(28), 0, Ui.ipx(32), 0);
        v.setText(label);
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
        if (focusPill) nodes[RADIO].requestFocus();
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
        // The button can outlive the sources it was made for (none listed now): nothing to show.
        if (inputsPanel != null || card != null || sources.isEmpty()) return;
        closeGreeting(true);
        closeRadioCard(false);
        inputsPanel = new FrameLayout(this);
        inputsPanel.setBackgroundColor(Tokens.SCRIM_PANEL);
        inputsPanel.setClipChildren(false);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPaddingRelative(Ui.ipx(56), Ui.ipx(56), Ui.ipx(48), Ui.ipx(56));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(sky.card());
        bg.setStroke(Ui.ipx(2), Tokens.GOLD_400_60);
        panel.setBackground(bg);
        panel.setClipChildren(false);
        panel.setClipToPadding(false);

        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        Icon mihrab = new Icon(this, Icon.MIHRAB, 1.4f);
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
        h.add(t.hintOk(t.inputSwitch()));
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
        badgeBg.setColor(Tokens.LAPIS_900);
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
            int fg = f ? Tokens.LAPIS_900 : rest;
            name.setTextColor(fg);
            status.setTextColor(fg);
            badge.setTextColor(f ? Tokens.GOLD_400 : Tokens.PLASTER_100);
            badgeBg.setStroke(f ? 0 : Ui.ipx(1), Tokens.LINE_SOFT);
            if (on) {
                dotBg.setColor(f ? Tokens.LAPIS_900 : Tokens.GOLD_400);
                dotBg.setStroke(0, 0);
            } else {
                dotBg.setColor(0);
                dotBg.setStroke(Ui.ipx(2), f ? Tokens.LAPIS_900 : sky.quiet());
            }
        });
        b.setOnClickListener(v -> {
            closeInputsPanel(true);
            startSafely(new Intent(s.open).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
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
        if (card != null) dismissReminder();
        closeGreeting(false);   // it comes back after the reminder
        closeRadioCard(false);
        closeInputsPanel(false);
        Date now = new Date();
        day = new PrayerDay(this, now);
        cardFor = day.nextTime;
        readClockFormat();

        card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(Ui.ipx(36), Ui.ipx(32), Ui.ipx(36), Ui.ipx(32));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Tokens.CARD_FILL);
        bg.setCornerRadius(Ui.px(24));
        bg.setStroke(Ui.ipx(6), Tokens.ON_PLASTER_BORDER);
        card.setBackground(bg);
        card.setClipChildren(false);
        card.setClipToPadding(false);

        String[] names = t.prayerNames();
        if (day.friday) names[PrayerDay.DHUHR] = t.jumuah();
        TextView label = caps(text(ui400, 20, Tokens.ON_PLASTER_LABEL));
        label.setText(t.apLabel());
        TextView title = text(displayBold, 52, Tokens.CARD_TEXT);
        title.setText(t.apTitle(names[day.nextIndex], Reminders.minutesLeft(day, now), duration(secondsUntil(day.nextTime, now), false)));
        TextView sub = text(ui400, 24, Tokens.ON_PLASTER_SECONDARY);
        sub.setText(t.apSub(time(day.nextTime, 1f)));
        card.addView(label);
        card.addView(title);
        card.addView(sub);
        lineHeight(title, 1.15f);
        ((LinearLayout.LayoutParams) sub.getLayoutParams()).topMargin += Ui.ipx(6);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setClipChildren(false);
        cardOk = cardButton(t.apOk(), true);
        cardOk.setOnClickListener(v -> dismissReminder());
        cardDay = cardButton(t.dayTitle(), false);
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

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(Ui.ipx(680), -2, Gravity.BOTTOM | Gravity.END);
        lp.setMarginEnd(Ui.ipx(96));
        lp.bottomMargin = Ui.ipx(56);
        root.addView(card, lp);
        focusable(false);
        cardOk.requestFocus();
        List<String> h = new ArrayList<>();
        h.add(t.hintOk(t.apOk()));
        h.add(t.hintBackHome().replace(t.home(), t.dismiss()));
        setHints(hints, h);
    }

    /** A 68px pill on the cream card: lapis (Got it) or outlined; gold when focused. */
    private FocusTile cardButton(String label, boolean filled) {
        FocusTile b = new FocusTile(this, 34);
        b.setRest(filled ? Tokens.LAPIS_900 : 0, Tokens.ON_PLASTER_BUTTON_BORDER, filled ? 0 : 2);
        TextView v = text(ui400, 24, filled ? Tokens.PLASTER_100 : Tokens.CARD_TEXT);
        v.setText(label);
        v.setGravity(Gravity.CENTER);
        v.setPadding(Ui.ipx(32), 0, Ui.ipx(32), 0);
        b.addView(v, new FrameLayout.LayoutParams(-2, -1));
        b.setLook(f -> v.setTextColor(f ? Tokens.FOCUS_TEXT : (filled ? Tokens.PLASTER_100 : Tokens.CARD_TEXT)));
        return b;
    }

    private void dismissReminder() {
        if (card == null) return;
        root.removeView(card);
        card = null;
        focusable(true);
        nodes[PRAYER].requestFocus();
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
                // Play, Station, Screen off from the start side; toward the end is Left in Arabic.
                boolean toEnd = (k == KeyEvent.KEYCODE_DPAD_RIGHT) != rtl;
                if (e.getAction() == KeyEvent.ACTION_DOWN) {
                    View[] row = {cardPlay, cardStation, cardDark};
                    int i = java.util.Arrays.asList(row).indexOf(getCurrentFocus());
                    row[i < 0 ? 0 : Math.max(0, Math.min(row.length - 1, i + (toEnd ? 1 : -1)))].requestFocus();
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
        if (isOk(k) && currentNode() == RADIO) return holdOk(e, () -> nodes[RADIO].performClick(), this::showRadioCard);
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
            case RADIO: to = left ? PRAYER : up ? SETTINGS : down ? Math.min(last, APP0 + COLS - 1) : -1; break;
            case WIFI: to = left ? PRAYER : right ? (nodes[INPUTS] != null ? INPUTS : NIGHT) : down ? RADIO : -1; break;
            case INPUTS: to = left ? WIFI : right ? NIGHT : down ? RADIO : -1; break;
            case NIGHT: to = left ? (nodes[INPUTS] != null ? INPUTS : WIFI) : right ? SETTINGS : down ? RADIO : -1; break;
            case SETTINGS: to = left ? NIGHT : down ? RADIO : -1; break;
            default: {
                int i = from - APP0, col = i % COLS;
                if (left) to = col == 0 ? -1 : from - 1;
                else if (right) to = col == COLS - 1 || from == last ? -1 : from + 1;
                else if (up) to = i >= COLS ? from - COLS : col < COLS / 2 ? PRAYER : RADIO;
                // Down to the app below, or the end of a shorter second row.
                else if (i < COLS && last >= APP0 + COLS) to = Math.min(last, from + COLS);
            }
        }
        if (to >= 0 && nodes[to] != null) nodes[to].requestFocus();
    }

    private int currentNode() {
        View f = getCurrentFocus();
        if (f == null) return -1;   // nodes has nulls of its own: Inputs on a TV without any
        for (int i = 0; i < NODES; i++) if (nodes[i] == f) return i;
        return -1;
    }
}
