package tv.afnon.home;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.batoulapps.adhan.CalculationMethod;
import com.batoulapps.adhan.Madhab;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * Settings: the sections in a card down the start side, the open section's rows beside it. Every change is saved at
 * once; the other screens rebuild when they come back to the front.
 *
 * <p>Keys: the arrows only ever move. Up/Down go through the sections or the rows, toward the end side (or OK)
 * goes into the rows, toward the start side goes back to the sections. OK is the only key that changes anything:
 * it opens a list, flips a switch, or starts editing a choice or a stepper. While editing, ◀▶ move the choice,
 * OK saves it and Back cancels. Back on a row returns to the sections, Back again goes Home. Network settings
 * opens the TV's own screen; Updates has what is new under its rows. Every save shows ✓ Saved at the end of the hint
 * line for a moment.
 */
public class SettingsActivity extends Screen {

    private static final int PRAYER = 0, ADJUST = 1, REMINDERS = 2, ADHAN = 3, RADIO = 4, DISPLAY = 5, DEVICE = 6,
        NEWS = 7, SUPPORT = 8, SECTIONS = 9;
    private static final int[] ICONS = {Icon.CLOCK, Icon.SLIDERS, Icon.BELL, Icon.MIHRAB, Icon.BOOK, Icon.GLOBE, Icon.TV, Icon.DOWN, Icon.HEART};
    /** Opens at Updates (Home's note). */
    static final String EXTRA_UPDATES = "updates";
    private static final int VALUE = 0, SEG = 1, STEP = 2, TOGGLE = 3, ACTION = 4;
    private static final float ROWS_X = 564, ROWS_W = 1260, ROWS_TOP = 192, ROW_H = 92, ROW_GAP = 12, HINTS_TOP = 990;
    private static final float NAV_X = 96, NAV_W = 420, NAV_TOP = 176, NAV_H = 72, NAV_GAP = 12;

    /** One row: what it shows and what OK (and ◀▶ while editing) do. */
    private abstract class Row {
        final int kind;
        FocusTile tile;
        TextView label, help;
        LinearLayout control;

        Row(int kind) {
            this.kind = kind;
        }

        abstract String label();

        String help() { return ""; }

        /** VALUE rows. */
        String value() { return ""; }

        /** SEG rows: the choices (already in the screen's digits) and the chosen one. */
        String[] segs() { return new String[0]; }

        int selected() { return 0; }

        void select(int i) {}

        /** STEP rows: the saved amount, its range, and how an amount reads. */
        int amount() { return 0; }

        void setAmount(int n) {}

        int lowest() { return 0; }

        int highest() { return 0; }

        String valueOf(int n) { return ""; }

        boolean on() { return false; }

        void set(boolean on) {}

        /** VALUE rows: OK. */
        void open() {}
    }

    private int section = PRAYER;
    private boolean onNav = true;
    private int rowIndex;
    private final FocusTile[] nav = new FocusTile[SECTIONS];
    private final TextView[] navLabel = new TextView[SECTIONS];
    private final Icon[] navIcon = new Icon[SECTIONS];
    private final List<Row> rows = new ArrayList<>();
    private TextView sectionLabel, sectionHelp;
    private LinearLayout hints;
    private TextView saved;
    private final Runnable hideSaved = () -> saved.animate().alpha(0).setDuration(Tokens.MOTION_OVERLAY_FADE_MS);
    /** The SEG or STEP row being edited (null: none) and its unsaved choice or amount. */
    private Row editing;
    private int draft;
    /** What's new: its page, in the rows' place while that section is open. */
    private ScrollView newsPage;
    /** The voice being previewed in the adhan list. */
    private android.media.MediaPlayer previewPlayer;
    /** Held while a voice plays, so the radio or a video underneath is lowered. */
    private AudioFocusRequest previewFocus;
    /** While a sample plays at the level for a muted TV: puts the volume back. */
    private AdhanVolume previewVolume;
    private PrayerDay day;
    private static final int AUDIO_REQUEST = 41, WIFI_REQUEST = 42;
    private boolean offerInstall, awaitingInstall;

    @Override
    protected void onCreate(android.os.Bundle state) {
        if (getIntent().getBooleanExtra(EXTRA_UPDATES, false)) {
            section = NEWS;
            offerInstall = state == null;
            onNav = false;
        }
        if (state != null) awaitingInstall = state.getBoolean("awaitingInstall");
        super.onCreate(state);
    }

    @Override
    void build() {
        // A rebuild (back with settings changed elsewhere, or a language change) drops an open chooser with the
        // old root (newRoot forgets it), and its adhan preview.
        stopPreview();
        editing = null;
        newRoot();
        Date now = new Date();
        sky = skyAt(new PrayerDay(this, now), now);
        Backdrop.page(root, sky, rtl);
        readClockFormat();

        View side = new View(this);
        side.setBackground(new Glass(Glass.PANEL, Sky.alpha(sky.shade, 0.68f)));
        place(side, NAV_X, 56, NAV_W, 924);

        TextView title = text(displayBold, 60, Tokens.PLASTER_100);
        title.setText(t.settingsTitle());
        LinearLayout head = new LinearLayout(this);
        head.setClipChildren(false);
        head.addView(title);
        lineHeight(title, 1.1f);
        place(head, NAV_X + 36, 84, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        for (int i = 0; i < SECTIONS; i++) nav[i] = navItem(i);

        LinearLayout words = new LinearLayout(this);
        words.setOrientation(LinearLayout.VERTICAL);
        words.setClipChildren(false);
        sectionLabel = text(displayBold, 46, Tokens.PLASTER_100);
        sectionHelp = text(ui400, 24, sky.quiet());
        words.addView(sectionLabel);
        words.addView(sectionHelp);
        lineHeight(sectionLabel, 1.15f);
        ((LinearLayout.LayoutParams) sectionHelp.getLayoutParams()).topMargin += Ui.ipx(6);
        place(words, ROWS_X, 72, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        hints = new LinearLayout(this);
        hints.setOrientation(LinearLayout.HORIZONTAL);
        place(hints, ROWS_X, HINTS_TOP, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        // ✓ Saved: on the hint line, at the rows' end edge, so the hints never shift when it comes and goes.
        saved = text(ui500, 22, Tokens.GOLD_400);
        saved.setText(t.saved());
        saved.setAlpha(0);
        placeEnd(saved, 1920 - ROWS_X - ROWS_W, HINTS_TOP,
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        setContentView(root);
        showSection();
        if (onNav || rows.isEmpty()) focusNav();
        else focusRow(Math.min(rowIndex, rows.size() - 1));
    }

    @Override
    void onTick() {
        // Nothing moves on this screen; the preview changes only with the settings.
    }

    // ---------------------------------------------------------------- sections

    private String sectionName(int i) {
        switch (i) {
            case PRAYER: return t.sectionPrayer();
            case ADJUST: return t.sectionAdjust();
            case REMINDERS: return t.sectionReminders();
            case ADHAN: return t.sectionAdhan();
            case RADIO: return t.sectionRadio();
            case DISPLAY: return t.sectionDisplay();
            case NEWS: return t.sectionNews();
            case SUPPORT: return t.support();
            default: return t.sectionDevice();
        }
    }

    private FocusTile navItem(int i) {
        FocusTile b = new FocusTile(this, 18);
        b.setFocusScale(1.02f);
        LinearLayout line = new LinearLayout(this);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setPadding(Ui.ipx(22), 0, Ui.ipx(16), 0);
        navIcon[i] = new Icon(this, ICONS[i], 1.8f);
        line.addView(navIcon[i], new LinearLayout.LayoutParams(Ui.ipx(32), Ui.ipx(32)));
        TextView v = text(ui400, 25, sky.quiet());
        v.setText(sectionName(i));
        v.setSingleLine(true);
        v.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
        lp.setMarginStart(Ui.ipx(18));
        line.addView(v, lp);
        b.addView(line, new FrameLayout.LayoutParams(-1, -1));
        navLabel[i] = v;
        b.setLook(f -> styleNav(i));
        placeTile(b, NAV_X + 20, NAV_TOP + i * (NAV_H + NAV_GAP), NAV_W - 40, NAV_H);
        return b;
    }

    /** The open section keeps a soft outline when focus is in its rows; focused, it is the bright tile. */
    private void styleNav(int i) {
        boolean focused = nav[i] != null && nav[i].isFocused();
        boolean open = i == section;
        if (nav[i] != null) nav[i].setRest(open ? sky.raised() : 0, Tokens.GOLD_400_60, open ? 2 : 0);
        navLabel[i].setTextColor(focused ? Tokens.FOCUS_TEXT : open ? Tokens.PLASTER_100 : sky.quiet());
        navIcon[i].setColor(focused ? Tokens.FOCUS_TEXT : open ? Tokens.GOLD_400 : sky.quiet());
    }

    private void showSection() {
        for (Row r : rows) root.removeView(r.tile);
        rows.clear();
        sectionLabel.setText(sectionName(section));
        lineHeight(sectionLabel, 1.15f);
        for (int i = 0; i < SECTIONS; i++) styleNav(i);
        rows.addAll(rowsFor(section));
        for (int i = 0; i < rows.size(); i++) addRow(rows.get(i), i);
        if (newsPage != null) root.removeView(newsPage);
        newsPage = section == NEWS ? newsPage() : null;
        refresh();
    }

    /**
     * What's new: the latest releases, newest first, each its version and a few short lines (Text.news), in the chosen
     * language. Read-only, under the rows of Updates, built only while that is open. ▼ past the last row goes into it;
     * there ▲▼ scroll, ▲ at its top goes back to the rows, toward the start or Back to the sections.
     */
    private ScrollView newsPage() {
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        for (String[] group : t.news()) {
            TextView head = text(ui500, 26, Tokens.GOLD_400);
            head.setText(t.newsVersion(group[0]));
            LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, -2);
            if (list.getChildCount() > 0) hlp.topMargin = Ui.ipx(28);
            list.addView(head, hlp);
            for (int i = 1; i < group.length; i++) {
                TextView line = text(ui400, 24, Tokens.PLASTER_100);
                line.setText("•  " + t.d(group[i]));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                lp.topMargin = Ui.ipx(10);
                list.addView(line, lp);
            }
        }
        ScrollView page = new ScrollView(this);
        page.setVerticalScrollBarEnabled(false);
        page.setVerticalFadingEdgeEnabled(false);
        page.setFocusable(true);
        page.setPadding(Ui.ipx(36), Ui.ipx(28), Ui.ipx(36), Ui.ipx(28));
        page.addView(list);
        Glass bg = new Glass(20, Sky.alpha(sky.shade, 0.76f));
        bg.setStroke(Ui.ipx(1.5f), sky.line());
        page.setBackground(bg);
        page.setOnFocusChangeListener((v, has) -> bg.setStroke(Ui.ipx(has ? Tokens.FOCUS_RING_WIDTH : 1.5f), has ? Tokens.FOCUS_RING_COLOR : sky.line()));
        float top = ROWS_TOP + rows.size() * (ROW_H + ROW_GAP);
        place(page, ROWS_X, top, ROWS_W, HINTS_TOP - 22 - top);
        return page;
    }

    private void focusNews() {
        onNav = false;
        newsPage.requestFocus();
        List<String> h = new ArrayList<>();
        h.add(t.hintMove());
        h.add(t.hintBackMenu());
        setHints(hints, h);
        styleNav(section);
    }

    private List<Row> rowsFor(int s) {
        Context c = this;
        switch (s) {
            case NEWS: return Arrays.asList(
                new Row(VALUE) {
                    String label() { return t.updateRow(); }
                    String help() { return t.updateHelp(Updates.state(), Updates.failure(), Updates.current(c), Updates.latest()); }
                    String value() { return t.updateValue(Updates.state(), Updates.percent(), Updates.latest()); }
                    void open() {
                        if (Updates.canInstall()) confirmUpdate();
                        else Updates.check(c);
                        refresh();
                    }
                },
                new Row(TOGGLE) {
                    String label() { return t.updateWeekly(); }
                    String help() { return t.updateWeeklyHelp(); }
                    boolean on() { return Prefs.updateCheck(c); }
                    void set(boolean on) { Prefs.setUpdateCheck(c, on); }
                });
            case SUPPORT: {
                List<Row> list = new ArrayList<>();
                if (!Brand.SITE.isEmpty()) list.add(qrRow(Icon.SHARE, t.shareRow(), t.shareHelp(), t.shareBody(), Brand.SITE));
                if (!Brand.COFFEE.isEmpty()) list.add(qrRow(Icon.COFFEE, t.coffeeRow(), t.coffeeHelp(), t.coffeeBody(), Brand.COFFEE));
                return list;
            }
            case ADJUST: {
                List<Row> list = new ArrayList<>();
                for (int i = 0; i < 6; i++) list.add(adjustRow(i));
                list.add(new Row(ACTION) {
                    boolean any() { for (int n : Prefs.adjustments(c)) if (n != 0) return true; return false; }
                    String label() { return t.adjustReset(); }
                    String help() { return t.adjustResetHelp(any()); }
                    String value() { return t.reset(); }
                    void open() {
                        if (!any()) return;
                        for (int i = 0; i < 6; i++) Prefs.setAdjustment(c, i, 0);
                        showSaved();
                    }
                });
                return list;
            }
            case PRAYER: return Arrays.asList(
                new Row(VALUE) {
                    String label() { return t.location(); }
                    String help() { if (!Prefs.cityConfirmed(c)) return t.cityUnsure(); Prefs.City city = Prefs.city(c); return t.locationHelp(city.lat, city.lng); }
                    String value() { Prefs.City city = Prefs.city(c); return t.place(t.cityName(city), t.countryName(city)); }
                    void open() { chooseCity(SettingsActivity.this::showSaved); }
                },
                new Row(VALUE) {
                    String label() { return t.method(); }
                    String help() { return t.methodAngles(Prefs.method(c)); }
                    String value() { return t.methodName(Prefs.method(c)); }
                    void open() {
                        // The city's own first, then the rest; each with what it makes of today.
                        Prefs.City city = Prefs.city(c);
                        List<Method> methods = new ArrayList<>(Arrays.asList(Prefs.METHODS));
                        methods.remove(city.method);
                        methods.add(0, city.method);
                        String[] names = new String[methods.size()];
                        for (int i = 0; i < names.length; i++) {
                            PrayerDay d = new PrayerDay(new Date(), Prefs.where(c), methods.get(i), Prefs.madhab(c), Prefs.adjustments(c),
                                Prefs.hijriOffset(c), Habous.horizon(city.id));
                            names[i] = (i == 0 ? t.methodUsual(t.methodName(methods.get(i)), t.city()) : t.methodName(methods.get(i))) + "\n"
                                + t.prayerNames()[PrayerDay.FAJR] + " " + time(d.times[PrayerDay.FAJR], 1f) + t.sep()
                                + t.prayerNames()[PrayerDay.ISHA] + " " + time(d.times[PrayerDay.ISHA], 1f);
                        }
                        openChooser(t.method(), names, methods.indexOf(Prefs.method(c)), i -> { Prefs.setMethod(c, methods.get(i)); showSaved(); });
                    }
                },
                new Row(SEG) {
                    String label() { return t.asrSchool(); }
                    String help() { return t.asrSchoolHelp(time(day.times[PrayerDay.ASR], 1f).toString()); }
                    String[] segs() { return t.asrSchools(); }
                    int selected() { return Prefs.madhab(c) == Madhab.HANAFI ? 1 : 0; }
                    void select(int i) { Prefs.setMadhab(c, i == 1 ? Madhab.HANAFI : Madhab.SHAFI); }
                },
                new Row(STEP) {
                    String label() { return t.hijriAdjust(); }
                    String help() { return t.hijriToday(hijri(day)); }
                    int amount() { return Prefs.hijriOffset(c); }
                    void setAmount(int n) { Prefs.setHijriOffset(c, n); }
                    int lowest() { return -2; }
                    int highest() { return 2; }
                    String valueOf(int n) { return t.days(n); }
                },
                new Row(VALUE) {
                    String label() { return t.roomRow(); }
                    String help() { return t.roomHelp(); }
                    String value() { int f = facing(); return f < 0 ? t.notSet() : t.bearingLabel(f); }
                    void open() { startSafely(new Intent(c, PrayerDayActivity.class).putExtra("room", true)); }
                });
            case REMINDERS: return Arrays.asList(
                new Row(VALUE) {
                    // Six choices are too many for a segmented control: a list, like the adhan voices.
                    final int[] minutes = {5, 10, 15, 20, 30, 0};
                    String label() { return t.remind(); }
                    String help() { return t.remindHelp(); }
                    int selected() {
                        int m = Prefs.remindMinutes(c);
                        for (int i = 0; i < minutes.length; i++) if (minutes[i] == m) return i;
                        return 2;
                    }
                    String value() { return digits(t.remindChoices())[selected()]; }
                    void open() {
                        openChooser(t.remind(), digits(t.remindChoices()), selected(),
                            i -> {
                                Prefs.setRemindMinutes(c, minutes[i]);
                                showSaved();
                                if (minutes[i] > 0) root.post(SettingsActivity.this::offerAlerts);
                            });
                    }
                },
                new Row(TOGGLE) {
                    String label() { return t.remindVoiceRow(); }
                    String help() { return Prefs.silenceAll(c) ? t.silencedHere() : t.remindVoiceHelp(); }
                    boolean on() { return Prefs.remindVoice(c); }
                    void set(boolean on) { Prefs.setRemindVoice(c, on); }
                },
                new Row(VALUE) {
                    String label() { return t.alertsRow(); }
                    String help() { return t.alertsHelp(); }
                    String value() { return SetupActivity.alertStatus(c, t); }
                    void open() { if (!RemoteKeys.connected()) promptAlerts(null); else if (!openAccessibility()) unavailable(); }
                },
                new Row(TOGGLE) {
                    String label() { return t.adhkarRow(); }
                    String help() { return t.adhkarHelp(); }
                    boolean on() { return Prefs.adhkar(c); }
                    void set(boolean on) { Prefs.setAdhkar(c, on); }
                },
                new Row(VALUE) {
                    String label() { return t.adhkarRead(); }
                    String help() { return t.adhkarReadHelp(); }
                    void open() { openAdhkar(day, new Date()); }
                });
            case ADHAN: return Arrays.asList(
                new Row(TOGGLE) {
                    String label() { return t.silenceRow(); }
                    String help() { return t.silenceHelp(); }
                    boolean on() { return Prefs.silenceAll(c); }
                    void set(boolean on) { Prefs.setSilenceAll(c, on); }
                },
                new Row(SEG) {
                    String label() { return t.beginsRow(); }
                    String help() { return Prefs.soundOfAll(c) < 0 ? t.beginsMixed() : t.beginsHelp(); }
                    String[] segs() { return t.sounds(); }
                    int selected() { return Prefs.soundOfAll(c); }
                    void select(int i) { Prefs.setSoundOfAll(c, i); }
                },
                new Row(SEG) {
                    final int[] percents = {0, 10, 20, 35};
                    String label() { return t.mutedRow(); }
                    String help() { return listeningAtLevel() ? t.mutedSample() : t.mutedHelp(); }
                    String[] segs() { return digits(t.mutedChoices()); }
                    int selected() {
                        int p = Prefs.mutedVolume(c);
                        for (int i = 0; i < percents.length; i++) if (percents[i] == p) return i;
                        return 0;
                    }
                    void select(int i) { Prefs.setMutedVolume(c, percents[i]); if (i > 0) sample(percents[i]); }
                },
                new Row(SEG) {
                    final int[] minutes = {0, 1, 5, 10};
                    String label() { return t.callCloseRow(); }
                    String help() { return t.callCloseHelp(); }
                    String[] segs() { return digits(t.callCloseChoices()); }
                    int selected() {
                        int m = Prefs.callCloseMinutes(c);
                        for (int i = 0; i < minutes.length; i++) if (minutes[i] == m) return i;
                        return 0;
                    }
                    void select(int i) { Prefs.setCallCloseMinutes(c, minutes[i]); }
                },
                voiceRow(false),
                voiceRow(true));
            case RADIO: return Arrays.asList(
                new Row(VALUE) {
                    String label() { return t.surahRow(); }
                    String help() { return t.surahHelp(); }
                    String value() { Radio.Station s = Radio.choice(c, true); return s.surah == 0 ? t.surahNone() : t.stationChoice(s); }
                    void open() { openSurahs(s -> { Radio.remember(c, s); showSaved(); }); }
                },
                sourceRow(true), sourceRow(false),
                new Row(ACTION) {
                    boolean on() { return Radio.on(); }
                    String label() { return t.playingRow(on() ? Radio.state() : Radio.OFF); }
                    String help() { Radio.Station s = Radio.station(c); return t.audioTitle(s.reciter) + t.sep() + t.stationChoice(s); }
                    String value() { return on() ? t.radioStop() : t.radioPlay(); }
                    void open() { Radio.toggle(c); }
                },
                new Row(SEG) {
                    String label() { return t.afterAdhanRow(); }
                    String help() { return t.afterAdhanHelp(); }
                    String[] segs() { return t.afterAdhanChoices(); }
                    int selected() { return Prefs.radioResume(c) ? 0 : 1; }
                    void select(int i) { Prefs.setRadioResume(c, i == 0); }
                },
                new Row(SEG) {
                    final int[] minutes = {0, 15, -1};
                    String label() { return t.radioDarkRow(); }
                    String help() { return t.radioDarkHelp(); }
                    String[] segs() { return digits(t.radioDarkChoices()); }
                    int selected() {
                        int m = Prefs.radioScreenOff(c);
                        for (int i = 0; i < minutes.length; i++) if (minutes[i] == m) return i;
                        return 0;
                    }
                    void select(int i) { Prefs.setRadioScreenOff(c, minutes[i]); }
                });
            case DISPLAY: return Arrays.asList(
                new Row(SEG) {
                    final String[] values = Text.LOCALES;
                    String label() { return t.language(); }
                    String help() { return t.languageHelp(); }
                    String[] segs() { return t.languages(); }
                    int selected() { return Math.max(0, Arrays.asList(values).indexOf(prefs().getString("locale", "system"))); }
                    void select(int i) { prefs().edit().putString("locale", values[i]).apply(); relaunch(); }
                },
                new Row(SEG) {
                    String label() { return t.digits(); }
                    String[] segs() { return new String[] {"0123", "٠١٢٣"}; }
                    int selected() { return t.eastern ? 1 : 0; }
                    void select(int i) { prefs().edit().putString("digits", i == 1 ? "eastern" : "western").apply(); relaunch(); }
                },
                new Row(SEG) {
                    final String[] values = {"system", "12", "24"};
                    String label() { return t.clockRow(); }
                    String help() { return t.clockHelp(); }
                    String[] segs() { return digits(t.clocks()); }
                    int selected() { return Math.max(0, Arrays.asList(values).indexOf(Prefs.clock(c))); }
                    void select(int i) { prefs().edit().putString("clock", values[i]).apply(); readClockFormat(); }
                },
                new Row(TOGGLE) {
                    String label() { return t.nightRow(); }
                    String help() { return t.nightHelp(); }
                    boolean on() { return Prefs.night(c); }
                    // Every colour changes: rebuild this screen where it is, in the new palette.
                    void set(boolean on) { Prefs.setNight(c, on); relaunch(); }
                },
                new Row(SEG) {
                    final String[] values = {"off", "c", "f"};
                    String label() { return t.weatherRow(); }
                    String help() { return t.weatherHelp(); }
                    String[] segs() { return t.weatherChoices(); }
                    int selected() { return Math.max(0, Arrays.asList(values).indexOf(Prefs.weather(c))); }
                    void select(int i) { Prefs.setWeather(c, values[i]); }
                },
                new Row(SEG) {
                    final String[] values = {Occasion.OFF, Occasion.NO_MAWLID, Occasion.ALL};
                    String label() { return t.occasionsRow(); }
                    String help() { return t.occasionsHelp(); }
                    String[] segs() { return t.occasionsChoices(); }
                    int selected() { int i = Arrays.asList(values).indexOf(Prefs.occasions(c)); return i < 0 ? 2 : i; }
                    void select(int i) { Prefs.setOccasions(c, values[i]); }
                },
                new Row(VALUE) {
                    String label() { return t.viewRow(); }
                    String help() { return t.viewHelp(); }
                    String value() { String v = Prefs.view(c); return v.isEmpty() ? t.viewDaily() : t.place(Views.city(c, t, v), Views.country(c, t, v)); }
                    void open() {
                        onChooser(true);
                        chooser = new ViewPicker(SettingsActivity.this, sky, day, new Date(), id -> { Prefs.setView(c, id); showSaved(); },
                            SettingsActivity.this::closeChooser);
                        root.addView(chooser, new FrameLayout.LayoutParams(-1, -1));
                    }
                });
            default: return Arrays.asList(
                new Row(VALUE) {
                    String label() { return t.quickSetup(); }
                    String help() { return t.setupHelp(); }
                    void open() { startActivity(new Intent(c, SetupActivity.class)); }
                },
                new Row(VALUE) {
                    String label() { return t.networkRow(); }
                    String help() { return t.networkHelp(); }
                    String value() { String s = ssid(); return s == null ? "" : s; }
                    void open() { if (!tryLaunch(new Intent(Settings.ACTION_WIFI_SETTINGS), new Intent(Settings.ACTION_SETTINGS))) unavailable(); }
                },
                permissionRow(true), permissionRow(false),
                new Row(VALUE) {
                    String label() { return t.saverTitle(); }
                    String help() { return t.saverHelp(); }
                    String value() { return t.saverChosen(AfnonDream.chosen(c)); }
                    void open() {
                        openChooser(label(), new String[] {t.saverChoose(), t.saverTry()}, -1, i -> root.post(() -> {
                            // The TV's own command for "start the screensaver now", whichever one is chosen there.
                            boolean gone = i == 0 ? tryLaunch(new Intent(Settings.ACTION_DREAM_SETTINGS), new Intent(Settings.ACTION_SETTINGS))
                                : tryLaunch(new Intent(Intent.ACTION_MAIN).setClassName("com.android.systemui", "com.android.systemui.Somnambulator"));
                            if (!gone) unavailable();
                        }));
                    }
                },
                new Row(VALUE) {
                    String label() { return t.deviceRow(); }
                    String help() { return t.deviceHelp(); }
                    void open() { if (!tryLaunch(new Intent(Settings.ACTION_SETTINGS))) unavailable(); }
                });
        }
    }

    /** The Quran's reciter or the radio's station: its own list, whichever of the two is playing. */
    private Row sourceRow(boolean reciter) {
        Context c = this;
        return new Row(VALUE) {
            String label() { return t.sourceLong(reciter); }
            String help() { return reciter ? t.reciterHelp() : t.stationHelp(); }
            String value() { Radio.Station s = Radio.choice(c, reciter); return s.surah > 0 ? t.surahNone() : t.stationChoice(s); }
            void open() { openStations(reciter, s -> { Radio.remember(c, s); showSaved(); }); }
        };
    }

    // ---------------------------------------------------------------- hearing an adhan here

    /** The adhan at the level chosen for a muted TV, for a few seconds. */
    private void sample(int percent) {
        stopPreview();
        previewVolume = new AdhanVolume(getSystemService(AudioManager.class));
        previewVolume.raise(percent);
        preview(Prefs.voice(this, false));
        root.postDelayed(endSample, 6000);
        refresh();
    }

    private final Runnable endSample = () -> { stopPreview(); if (day != null) refresh(); };

    private boolean listeningAtLevel() {
        return previewVolume != null;
    }

    private void offerAlerts() {
        if (chooser == null && !RemoteKeys.connected()) promptAlerts(null);
    }

    private Intent packageSettings(String action) {
        return new Intent(action, Uri.fromParts("package", getPackageName(), null));
    }

    private void unavailable() {
        openChooser(t.settingMissing(), new String[] {t.dismiss()}, -1, i -> {});
    }

    private void appInfo() {
        if (!tryLaunch(packageSettings(Settings.ACTION_APPLICATION_DETAILS_SETTINGS))) unavailable();
    }

    /** The optional extras never interrupt normal playback or choosing a prayer city. */
    private Row permissionRow(boolean wifi) {
        String permission = wifi ? Manifest.permission.ACCESS_FINE_LOCATION : Manifest.permission.RECORD_AUDIO;
        return new Row(VALUE) {
            boolean granted() { return checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED; }
            String label() { return wifi ? t.wifiTitle() : t.barsTitle(); }
            String help() { return wifi ? t.wifiHelp() : t.barsHelp(); }
            boolean blocked() { return prefs().getBoolean("asked_" + permission, false) && !shouldShowRequestPermissionRationale(permission); }
            String value() { return granted() ? t.accessOn() : blocked() ? t.accessBlocked() : t.accessOff(); }
            void open() {
                if (granted()) { appInfo(); return; }
                boolean blocked = blocked();
                prompt(label(), blocked ? t.permissionHelp() : wifi ? t.wifiReason() : t.barsReason(),
                    blocked ? t.appInfo() : t.askAndroid(), () -> {
                        if (blocked) { appInfo(); return; }
                        String[] requested = wifi
                            ? new String[] { Manifest.permission.ACCESS_COARSE_LOCATION, permission }
                            : new String[] { permission };
                        try {
                            requestPermissions(requested, wifi ? WIFI_REQUEST : AUDIO_REQUEST);
                        } catch (SecurityException | android.content.ActivityNotFoundException e) {
                            appInfo();
                        }
                    });
            }
        };
    }

    @Override public void onRequestPermissionsResult(int code, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(code, permissions, results);
        if (code != WIFI_REQUEST && code != AUDIO_REQUEST) return;
        String permission = code == WIFI_REQUEST ? Manifest.permission.ACCESS_FINE_LOCATION : Manifest.permission.RECORD_AUDIO;
        if (results.length > 0) prefs().edit().putBoolean("asked_" + permission, true).apply();
        refreshAccess();
    }

    private void refreshAccess() {
        if (section == DEVICE || section == REMINDERS || section == ADHAN) refresh();
        Radio.refreshVisualizer();
    }

    private void confirmUpdate() {
        String version = Updates.latest();
        prompt(t.newsVersion(version), t.updateConfirm(), t.updateInstall(), () -> {
            if (!version.equals(Updates.latest())) return;
            Updates.installConfirmed(this);
            checkInstallAccess();
        });
    }

    /** Only offer install access after an explicit Install action, never on a background check. */
    private void checkInstallAccess() {
        if (Updates.state() != Updates.NOT_ALLOWED || chooser != null) return;
        prompt(t.updateInstall(), t.installReason(), t.openSettings(), () -> {
            awaitingInstall = true;
            if (!tryLaunch(packageSettings(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES),
                    new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES))) {
                awaitingInstall = false;
                unavailable();
            }
        });
    }

    @Override protected void onSaveInstanceState(android.os.Bundle state) {
        super.onSaveInstanceState(state);
        state.putBoolean("awaitingInstall", awaitingInstall);
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (!intent.getBooleanExtra(EXTRA_UPDATES, false)) return;
        if (chooser != null) closeChooser();
        editing = null;
        section = NEWS;
        showSection();
        focusRow(0);
        offerInstall = true;
    }

    /** A row that opens a link's QR code. */
    private Row qrRow(int icon, String name, String says, String body, String url) {
        return new Row(VALUE) {
            String label() { return name; }
            String help() { return says; }
            void open() { openQr(icon, name, body, url); }
        };
    }

    /**
     * Adjust the times (as in meypod/al-azan): one of the six times, up to 30 minutes earlier or later, with what it
     * is today under its name. Home, Prayer day, the reminders and the adhan all use it.
     */
    private Row adjustRow(int prayer) {
        return new Row(STEP) {
            String label() { return t.prayerNames()[prayer]; }
            String help() {
                // After Isha, PrayerDay holds tomorrow's Fajr.
                boolean tomorrow = prayer == PrayerDay.FAJR && day.times[prayer].after(day.times[PrayerDay.ISHA]);
                Date now = day.times[prayer];
                Date plain = new Date(now.getTime() - amount() * 60_000L), shown = editing == this ? new Date(plain.getTime() + draft * 60_000L) : now;
                return t.adjustTimeHelp(time(plain, 1f).toString(), time(shown, 1f).toString(), tomorrow);
            }
            int amount() { return Prefs.adjustments(SettingsActivity.this)[prayer]; }
            void setAmount(int n) { Prefs.setAdjustment(SettingsActivity.this, prayer, n); }
            int lowest() { return -30; }
            int highest() { return 30; }
            String valueOf(int n) { return t.minutesSigned(n); }
        };
    }

    /** The adhan recording for every prayer but Fajr, or for Fajr: a list where each voice can be heard before it is saved. */
    private Row voiceRow(boolean fajr) {
        return new Row(VALUE) {
            String label() { return fajr ? t.fajrVoiceRow() : t.voiceRow(); }
            String help() { return fajr ? t.fajrVoiceHelp() : t.voiceHelp(); }
            String value() { return Adhans.name(t, Prefs.voice(SettingsActivity.this, fajr)); }
            void open() {
                String[] names = new String[Adhans.VOICES.length];
                for (int i = 0; i < names.length; i++) names[i] = Adhans.name(t, Adhans.VOICES[i][0]);
                openChooser(label(), names, Adhans.index(Prefs.voice(SettingsActivity.this, fajr)),
                    i -> { Prefs.setVoice(SettingsActivity.this, fajr, Adhans.VOICES[i][0]); showSaved(); },
                    SettingsActivity.this::hear);
            }
        };
    }

    private void preview(String id) {
        Adhans.stop(previewPlayer);
        AudioManager am = getSystemService(AudioManager.class);
        if (am != null && previewFocus == null) {
            previewFocus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).build())
                .build();
            am.requestAudioFocus(previewFocus);
        }
        previewPlayer = Adhans.play(this, id);
        if (previewPlayer != null) previewPlayer.setOnCompletionListener(mp -> { if (mp == previewPlayer) stopPreview(); });
        else stopPreview();
    }

    /** A voice in the list: plays it, or stops it if it is the one playing. */
    private void hear(int i) {
        boolean stop = listening() == i;
        stopPreview();
        if (stop) return;
        preview(Adhans.VOICES[i][0]);
        if (previewPlayer != null) setListening(i);
    }

    private void stopPreview() {
        Adhans.stop(previewPlayer);
        previewPlayer = null;
        if (root != null) root.removeCallbacks(endSample);
        if (previewVolume != null) previewVolume.restore();
        previewVolume = null;
        if (chooser != null) setListening(-1);
        AudioManager am = getSystemService(AudioManager.class);
        if (am != null && previewFocus != null) am.abandonAudioFocusRequest(previewFocus);
        previewFocus = null;
    }

    @Override
    protected void onResume() {
        super.onResume();
        // A check or download shows its progress while Updates is open.
        Updates.listen(() -> { if (section == NEWS && newsPage != null) refresh(); });
        Radio.listen(onRadio);
        refreshAccess();
        if (awaitingInstall) {
            awaitingInstall = false;
            if (Updates.state() == Updates.NOT_ALLOWED && getPackageManager().canRequestPackageInstalls())
                Updates.installConfirmed(this);
        }
        if (offerInstall) {
            offerInstall = false;
            if (Updates.offerFound(this)) confirmUpdate();
        }
        if (section == NEWS && day != null) refresh();
    }

    @Override
    protected void onPause() {
        Updates.listen(null);
        Radio.unlisten(onRadio);
        stopPreview();
        super.onPause();
    }

    private final Radio.Listener onRadio = state -> {
        if (section != RADIO || day == null || editing != null) return;
        refresh();
        if (chooser == null && !onNav) focusRow(rowIndex);
    };

    private String[] digits(String[] s) {
        String[] out = new String[s.length];
        for (int i = 0; i < s.length; i++) out[i] = t.d(s[i]);
        return out;
    }

    /** Language, digits or night mode changed: every string or colour on the screen changes, so rebuild it where it was. */
    private void relaunch() {
        loadSettings(null);
        build();
    }

    // ---------------------------------------------------------------- rows

    private void addRow(Row r, int i) {
        r.tile = new FocusTile(this, 20);
        r.tile.setFocusScale(Tokens.FOCUS_SCALE_SETTINGS_ROW);
        r.tile.setRest(Sky.alpha(sky.shade, 0.64f), 0, 0);
        LinearLayout line = new LinearLayout(this);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setPadding(Ui.ipx(28), 0, Ui.ipx(28), 0);
        LinearLayout words = new LinearLayout(this);
        words.setOrientation(LinearLayout.VERTICAL);
        r.label = text(ui500, 26, Tokens.PLASTER_100);
        r.help = text(ui400, 22, Tokens.PLASTER_100);
        r.help.setSingleLine(true);
        r.help.setEllipsize(android.text.TextUtils.TruncateAt.END);
        words.addView(r.label);
        words.addView(r.help);
        lineHeight(r.label, 1.25f);
        lineHeight(r.help, 1.35f);
        line.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
        r.control = new LinearLayout(this);
        r.control.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-2, -2);
        clp.setMarginStart(Ui.ipx(24));
        line.addView(r.control, clp);
        r.tile.addView(line, new FrameLayout.LayoutParams(-1, -1));
        r.tile.setLook(f -> render(r, f));
        placeTile(r.tile, ROWS_X, ROWS_TOP + i * (ROW_H + ROW_GAP), ROWS_W, ROW_H);
    }

    /** Every row and the line under the section's name, from the saved settings. */
    private void refresh() {
        day = new PrayerDay(this, new Date());
        for (Row r : rows) render(r, r.tile.isFocused());
        sectionHelp.setText(section == REMINDERS && !RemoteKeys.connected() ? t.accessHelp() : section == ADHAN ? nextSound()
            : t.sectionHelp(section, time(day.times[PrayerDay.ASR], 1f).toString()));
    }

    /** What will be heard next, or why nothing will. */
    private String nextSound() {
        if (!Prefs.cityConfirmed(this)) return t.soundNoCity();
        if (Prefs.silenceAll(this)) return t.soundSilenced();
        if (!RemoteKeys.connected()) return t.soundNoService();
        Reminders.Sound s = Reminders.next(this, new Date());
        if (s == null) return t.soundNone();
        String name = s.friday && s.prayer == PrayerDay.DHUHR ? t.jumuah() : t.prayerNames()[s.prayer];
        boolean muted = Prefs.mutedVolume(this) == 0 && new AdhanVolume(getSystemService(AudioManager.class)).silent();
        return t.soundNext(name, time(s.at, 1f).toString(), s.kind) + (muted ? t.sep() + t.mutedNow() : "");
    }

    private void render(Row r, boolean focused) {
        if (day == null) return;
        int ink = focused ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100;
        r.label.setText(r.label());
        r.label.setTextColor(ink);
        // While editing, the row itself says what the keys do.
        String help = r == editing ? (r.kind == STEP ? r.help() + "      " : "") + t.hintEditing() : r.help();
        r.help.setText(help);
        r.help.setVisibility(help.isEmpty() ? View.GONE : View.VISIBLE);
        r.help.setTextColor(focused ? ink : sky.quiet());
        r.help.setAlpha(focused ? 0.85f : 1);
        r.control.removeAllViews();
        boolean edit = r == editing;
        if (edit) {
            // Editing: outline the control in the same ink as the row.
            GradientDrawable ring = round(0, 34);
            ring.setStroke(Ui.ipx(3), Tokens.FOCUS_TEXT);
            r.control.setBackground(ring);
            int pad = Ui.ipx(6);
            r.control.setPadding(pad, pad, pad, pad);
        } else {
            r.control.setBackground(null);
            r.control.setPadding(0, 0, 0, 0);
        }
        switch (r.kind) {
            case VALUE: {
                TextView v = text(ui400, 24, focused ? ink : Tokens.GOLD_400);
                v.setText(r.value());
                v.setSingleLine(true);
                r.control.addView(v);
                Chevron ch = new Chevron(this, ink);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Ui.ipx(22), Ui.ipx(22));
                lp.setMarginStart(Ui.ipx(12));
                r.control.addView(ch, lp);
                break;
            }
            case SEG: {
                LinearLayout track = new LinearLayout(this);
                int pad = Ui.ipx(6);
                track.setPadding(pad, pad, pad, pad);
                track.setBackground(round(focused ? Tokens.SEG_TRACK_FOCUSED : Sky.alpha(sky.shade, 0.82f), 30));
                String[] segs = r.segs();
                for (int i = 0; i < segs.length; i++) {
                    boolean chosen = i == (edit ? draft : r.selected());
                    boolean kept = edit && i == r.selected();
                    TextView s = text(ui400, 22, chosen ? (focused ? Tokens.FOCUS_FILL : Tokens.CARD_TEXT) : (focused ? Tokens.FOCUS_TEXT : sky.quiet()));
                    // Editing: the tick stays on the saved choice, the arrows are on the one OK would save.
                    s.setText((kept ? "✓ " : "") + (edit && chosen ? t.between(segs[i]) : segs[i]));
                    s.setGravity(Gravity.CENTER);
                    int inset = Ui.ipx(segs.length > 4 ? 12 : 24);
                    s.setPadding(inset, 0, inset, 0);
                    if (chosen) {
                        GradientDrawable bg = round(focused ? Tokens.FOCUS_TEXT : Tokens.CARD_FILL, 26);
                        s.setBackground(bg);
                    }
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, Ui.ipx(52));
                    if (i > 0) lp.setMarginStart(Ui.ipx(6));
                    track.addView(s, lp);
                }
                r.control.addView(track);
                break;
            }
            case ACTION: {
                TextView v = text(ui500, 24, focused ? Tokens.FOCUS_FILL : Tokens.GOLD_400);
                v.setText(r.value());
                v.setGravity(Gravity.CENTER);
                v.setPadding(Ui.ipx(28), 0, Ui.ipx(28), 0);
                v.setBackground(round(focused ? Tokens.FOCUS_TEXT : Sky.alpha(sky.shade, 0.82f), 26));
                r.control.addView(v, new LinearLayout.LayoutParams(-2, Ui.ipx(52)));
                break;
            }
            case STEP: {
                r.control.addView(stepButton("−"), new LinearLayout.LayoutParams(Ui.ipx(48), Ui.ipx(48)));
                TextView v = text(ui400, 26, ink);
                v.setText(r.valueOf(edit ? draft : r.amount()));
                v.setGravity(Gravity.CENTER);
                v.setMinWidth(Ui.ipx(150));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
                lp.setMarginStart(Ui.ipx(18));
                lp.setMarginEnd(Ui.ipx(18));
                r.control.addView(v, lp);
                r.control.addView(stepButton("+"), new LinearLayout.LayoutParams(Ui.ipx(48), Ui.ipx(48)));
                break;
            }
            default:
                TextView word = text(ui400, 22, focused ? ink : r.on() ? Tokens.GOLD_400 : sky.quiet());
                word.setText(t.onOff(r.on()));
                LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(-2, -2);
                wlp.setMarginEnd(Ui.ipx(18));
                r.control.addView(word, wlp);
                r.control.addView(new Switch(this, r.on(), focused), new LinearLayout.LayoutParams(Ui.ipx(88), Ui.ipx(48)));
        }
    }

    private TextView stepButton(String sign) {
        TextView b = text(ui400, 26, Tokens.PLASTER_100);
        b.setText(sign);
        b.setGravity(Gravity.CENTER);
        b.setIncludeFontPadding(false);
        b.setBackground(round(sky.shade, 24));
        return b;
    }

    private static GradientDrawable round(int color, float radiusDesignPx) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(Ui.px(radiusDesignPx));
        return d;
    }

    // ---------------------------------------------------------------- focus and keys

    private void focusNav() {
        onNav = true;
        nav[section].requestFocus();
        List<String> h = new ArrayList<>();
        h.add(t.hintMove());
        h.add(t.hintOpen());
        h.add(t.hintBackHome());
        setHints(hints, h);
    }

    private void focusRow(int i) {
        onNav = false;
        rowIndex = i;
        Row r = rows.get(i);
        r.tile.requestFocus();
        List<String> h = new ArrayList<>();
        h.add(t.hintMove());
        h.add(r.kind == VALUE ? t.hintOpen() : r.kind == ACTION ? t.hintOk(r.value()) : r.kind == TOGGLE ? t.hintSwitch() : t.hintEdit());
        h.add(t.hintBackMenu());
        setHints(hints, h);
        styleNav(section);
        describe(r);
    }

    /** What a screen reader says for a row: its name, value and note. */
    private void describe(Row r) {
        String value = r.kind == SEG ? (r.selected() < 0 ? "" : r.segs()[r.selected()]) : r.kind == STEP ? r.valueOf(r.amount())
            : r.kind == TOGGLE ? t.onOff(r.on()) : r.value();
        r.tile.setContentDescription(r.label() + t.sep() + value + t.sep() + r.help());
    }

    /** OK on a SEG or STEP row: ◀▶ now move an unsaved choice, OK saves it, Back cancels. */
    private void startEditing(Row r) {
        editing = r;
        draft = r.kind == SEG ? r.selected() : r.amount();
        render(r, true);
        List<String> h = new ArrayList<>();
        h.add(t.hintChange());
        h.add(t.hintSave());
        h.add(t.hintBackCancel());
        setHints(hints, h);
    }

    /** Leaves editing; save keeps the draft if it differs from what is saved. */
    private void stopEditing(boolean save) {
        Row r = editing;
        editing = null;
        if (save && draft != (r.kind == SEG ? r.selected() : r.amount())) {
            if (r.kind == SEG) { if (draft >= 0) r.select(draft); }
            else r.setAmount(draft);
            showSaved();
        }
        // A language or digits change rebuilt the screen and its rows already.
        if (rows.contains(r)) {
            refresh();
            focusRow(rowIndex);
        }
    }

    /** ✓ Saved fades in at the end of the hint line, then out; a new save restarts it. */
    private void showSaved() {
        saved.removeCallbacks(hideSaved);
        saved.announceForAccessibility(t.saved());
        saved.animate().alpha(1).setDuration(Tokens.MOTION_OVERLAY_FADE_MS);
        saved.postDelayed(hideSaved, Tokens.MOTION_SAVED_LIFETIME_MS);
    }

    private void navTo(int i) {
        if (i < 0 || i >= SECTIONS || i == section) return;
        section = i;
        showSection();
        focusNav();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode();
        boolean down = e.getAction() == KeyEvent.ACTION_DOWN;
        if (chooser != null) return chooserKey(e);
        if (k == KeyEvent.KEYCODE_BACK) {
            if (!down) {
                if (editing != null) stopEditing(false);
                else if (onNav) finish();
                else focusNav();
            }
            return true;
        }
        boolean ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER;
        boolean horizontal = k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT;
        boolean vertical = k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN;
        if (!ok && !horizontal && !vertical) return super.dispatchKeyEvent(e);
        if (!down || (ok && e.getRepeatCount() > 0)) return true;
        // "Toward the end" is Right in English and Left in Arabic; choices and steppers run the same way.
        boolean toEnd = (k == KeyEvent.KEYCODE_DPAD_RIGHT) != rtl;
        int up = k == KeyEvent.KEYCODE_DPAD_UP ? -1 : 1;

        if (onNav) {
            if (vertical) navTo(section + up);
            else if ((ok || toEnd) && !rows.isEmpty()) focusRow(0);
            return true;
        }

        if (newsPage != null && newsPage.isFocused()) {
            // What's new: ▲▼ scroll it, toward the start returns to the sections (as Back does).
            if (vertical && up < 0 && newsPage.getScrollY() == 0) focusRow(rows.size() - 1);
            else if (vertical) newsPage.smoothScrollBy(0, up * Ui.ipx(240));
            else if (horizontal && !toEnd) focusNav();
            return true;
        }

        if (editing != null) {
            if (ok) stopEditing(true);
            else if (horizontal) {
                Row r = editing;
                int lo = r.kind == SEG ? 0 : r.lowest();
                int hi = r.kind == SEG ? r.segs().length - 1 : r.highest();
                int to = Math.max(lo, Math.min(hi, draft + (toEnd ? 1 : -1)));
                if (to != draft) {
                    draft = to;
                    render(r, true);
                }
            }
            // Up/Down stay on the row being edited.
            return true;
        }

        Row r = rows.get(rowIndex);
        if (vertical) {
            int to = rowIndex + up;
            if (to >= 0 && to < rows.size()) focusRow(to);
            else if (to > 0 && newsPage != null) focusNews();
            return true;
        }
        if (horizontal) {
            if (!toEnd) focusNav();
            return true;
        }
        switch (r.kind) {
            case SEG:
            case STEP:
                startEditing(r);
                return true;
            case TOGGLE:
                r.set(!r.on());
                showSaved();
                if (section == REMINDERS && r.on()) offerAlerts();
                refresh();
                describe(r);
                return true;
            default:
                r.open();
                if (r.kind == ACTION) refresh();
                return true;
        }
    }

    // ---------------------------------------------------------------- list chooser

    // The list chooser itself (and Station's two steps) is Screen's, shared with Home's radio card.

    @Override
    LinearLayout hintLine() {
        return hints;
    }

    /** While a list is open the sections and rows step aside; closed, the row it came from takes focus again. */
    @Override
    void onChooser(boolean open) {
        setRowsFocusable(!open);
        if (open) return;
        stopPreview();
        refresh();
        focusRow(rowIndex);
    }

    private void setRowsFocusable(boolean on) {
        for (FocusTile n : nav) n.setFocusable(on);
        for (Row r : rows) r.tile.setFocusable(on);
    }

    // ---------------------------------------------------------------- small views

    /** The value row's chevron toward the end side (design: M9 5l7 7-7 7); mirrored in Arabic. */
    private static final class Chevron extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        Chevron(Context c, int color) {
            super(c);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setColor(color);
        }

        @Override
        protected void onDraw(Canvas c) {
            float k = getWidth() / 24f;
            p.setStrokeWidth(2.2f * k);
            if (getLayoutDirection() == LAYOUT_DIRECTION_RTL) c.scale(-1, 1, getWidth() / 2f, 0);
            path.reset();
            path.moveTo(9 * k, 5 * k);
            path.lineTo(16 * k, 12 * k);
            path.lineTo(9 * k, 19 * k);
            c.drawPath(path, p);
        }
    }

    /** The enabled switch uses the inverse glass colours on a focused row. */
    private static final class Switch extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final boolean on, focused;

        Switch(Context c, boolean on, boolean focused) {
            super(c);
            this.on = on;
            this.focused = focused;
        }

        @Override
        protected void onDraw(Canvas c) {
            float w = getWidth(), h = getHeight(), r = h / 2;
            p.setColor(on ? (focused ? Tokens.FOCUS_TEXT : Tokens.GOLD_400) : Tokens.LAPIS_700);
            c.drawRoundRect(0, 0, w, h, r, r, p);
            float knob = h * 18 / 48, inset = h * 6 / 48;
            boolean atEnd = on;
            boolean rtl = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
            float cx = (atEnd != rtl) ? w - inset - knob : inset + knob;
            p.setColor(on ? (focused ? Tokens.FOCUS_FILL : Tokens.LAPIS_900) : Tokens.MIST_400);
            c.drawCircle(cx, r, knob, p);
        }
    }
}
