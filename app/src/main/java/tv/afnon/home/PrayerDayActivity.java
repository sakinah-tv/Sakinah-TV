package tv.afnon.home;

import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Prayer day (design/PrayerDay.dc.html), opened with OK on the arch: the six times with their status and an
 * adhan bell each, and the Qibla. Up/Down move through the rows, Up from the first reaches the Home pill, OK on
 * a row turns its adhan on or off, Back returns Home. Toward the end side, the Qibla panel's room-direction
 * button opens a picker (with a how-to tip) for the way the viewer faces, so the dial can point from the sofa.
 */
public class PrayerDayActivity extends Screen {

    /** The Qibla's card, beside the rows and as tall. */
    private static final float QIBLA_X = 1404, QIBLA_W = 420, QIBLA_H = 6 * 126 - 18;
    private static final int ROWS = 6, HOME = ROWS, ROOM = ROWS + 1, ADHKAR = ROWS + 2;
    private static final float ROW_TOP = 196, ROW_H = 108, ROW_GAP = 18;

    private final FocusTile[] row = new FocusTile[ROWS];
    private final TextView[] rowName = new TextView[ROWS], rowStatus = new TextView[ROWS], rowSound = new TextView[ROWS], rowTime = new TextView[ROWS];
    private final FrameLayout[] bell = new FrameLayout[ROWS];
    private final Icon[] bellIcon = new Icon[ROWS];
    /** 0 past, 1 now, 2 upcoming; the row's resting look. */
    private final int[] state = new int[ROWS];
    private FocusTile homePill, adhkarPill;
    private TextView dates, degrees, direction, northLabel, qiblaHint, roomLabel;
    private QiblaView dial;
    private FocusTile roomButton;
    /** The row focus returns to from the Qibla side. */
    private int lastRow;
    /** What opened the list now over the screen, where focus goes back to: ADHKAR, or a row. */
    private int asked = -1;
    // Room-direction picker, shown over the screen while open.
    private FrameLayout picker;
    private QiblaView pickerDial;
    private TextView pickerValue, pickerWhere;
    private int pickerFacing;
    // OK and Back act on release; Settings opens the picker on press, so that press's release must not close it.
    private boolean pickerPressed;
    /** Whether the picker's number is a reading: one saved before, or turned to with the arrows. */
    private boolean pickerTouched;
    private TextView pickerKeys;
    private LinearLayout hints;
    private PrayerDay day;
    private long lastMinute = -1;
    /** Opened by Settings for the room direction only (extra "room"). */
    private boolean fromSettings;

    @Override
    protected void onCreate(android.os.Bundle state) {
        fromSettings = getIntent().getBooleanExtra("room", false);
        super.onCreate(state);
    }

    @Override
    void build() {
        newRoot();
        Date now = new Date();
        sky = skyAt(new PrayerDay(this, now), now);
        Backdrop.page(root, sky, rtl);
        buildArch();

        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.VERTICAL);
        TextView title = text(displayBold, 64, Tokens.PLASTER_100);
        title.setText(t.dayTitle());
        dates = text(ui400, 24, sky.hint());
        head.addView(title);
        head.addView(dates);
        lineHeight(title, 1.1f);
        ((LinearLayout.LayoutParams) dates.getLayoutParams()).topMargin += Ui.ipx(8);
        head.setClipChildren(false);
        place(head, Tokens.COURT_X, 56, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        homePill = pill(Icon.BACK, t.home(), () -> t.home(), v -> finish());
        placeEnd(homePill, 1920 - (Tokens.COURT_X + Tokens.COURT_W), 56, ViewGroup.LayoutParams.WRAP_CONTENT, 72);
        homePill.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
        int which = Adhkar.time(new PrayerDay(this, now), now);
        String adhkar = which == Adhkar.NONE ? t.adhkarAny() : t.adhkar(which);
        adhkarPill = pill(Icon.BOOK, adhkar, () -> t.adhkarRead(), v -> { asked = ADHKAR; openAdhkar(day, new Date()); });
        placeEnd(adhkarPill, 1920 - (Tokens.COURT_X + Tokens.COURT_W), 56, ViewGroup.LayoutParams.WRAP_CONTENT, 72);
        ((FrameLayout.LayoutParams) adhkarPill.getLayoutParams()).setMarginEnd(
            ((FrameLayout.LayoutParams) homePill.getLayoutParams()).getMarginEnd() + homePill.getMeasuredWidth() + Ui.ipx(20 - 2 * FocusTile.REACH));

        for (int i = 0; i < ROWS; i++) row[i] = prayerRow(i);

        buildQibla();

        hints = new LinearLayout(this);
        hints.setOrientation(LinearLayout.HORIZONTAL);
        place(hints, Tokens.COURT_X, 990, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        setContentView(root);
        lastMinute = -1;
        render(true);
        row[day.nextIndex].requestFocus();
        // From Settings' room direction row: straight into the picker, and back to Settings when it closes.
        if (fromSettings) openPicker();
    }

    private FocusTile pill(int icon, String name, java.util.function.Supplier<String> hint, View.OnClickListener open) {
        FocusTile b = new FocusTile(this, 36);
        b.setRest(0, Tokens.LINE_SOFT, 2);
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPadding(Ui.ipx(28), 0, Ui.ipx(28), 0);
        Icon back = new Icon(this, icon, 2f);
        TextView label = text(ui400, 24, Tokens.PLASTER_100);
        label.setText(name);
        r.addView(back, new LinearLayout.LayoutParams(Ui.ipx(28), Ui.ipx(28)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
        lp.setMarginStart(Ui.ipx(12));
        r.addView(label, lp);
        b.addView(r, new FrameLayout.LayoutParams(-2, -1));
        b.setLook(f -> {
            int c = f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100;
            label.setTextColor(c);
            back.setColor(c);
        });
        b.setOnClickListener(open);
        b.setOnFocusChangeListener((v, has) -> { if (has) setHints(hints, java.util.Collections.singletonList(t.hintOk(hint.get()))); });
        return b;
    }

    private FocusTile prayerRow(int i) {
        FocusTile b = new FocusTile(this, 20);
        b.setFocusScale(1.02f);
        LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        r.setPaddingRelative(Ui.ipx(28), 0, Ui.ipx(20), 0);
        rowName[i] = text(ui400, 32, Tokens.PLASTER_100);
        rowStatus[i] = text(ui400, 22, Tokens.PLASTER_100);
        rowStatus[i].setAlpha(0.85f);
        rowTime[i] = text(numbers, 40, Tokens.PLASTER_100);
        rowTime[i].setTextAlignment(View.TEXT_ALIGNMENT_VIEW_END);
        rowTime[i].setTextDirection(rtl ? View.TEXT_DIRECTION_RTL : View.TEXT_DIRECTION_LTR);
        rowTime[i].setMinWidth(Ui.ipx(120));
        rowTime[i].setSingleLine(true);
        // Under the name, what will really be heard, every other setting counted.
        rowSound[i] = text(ui400, 20, sky.quiet());
        rowSound[i].setSingleLine(true);
        LinearLayout words = new LinearLayout(this);
        words.setOrientation(LinearLayout.VERTICAL);
        words.addView(rowName[i]);
        words.addView(rowSound[i]);
        words.setClipChildren(false);
        lineHeight(rowName[i], 1.2f);
        lineHeight(rowSound[i], 1.3f);
        ((LinearLayout.LayoutParams) rowSound[i].getLayoutParams()).topMargin += Ui.ipx(4);
        bell[i] = new FrameLayout(this);
        bellIcon[i] = new Icon(this, Icon.BELL, 2f);
        bell[i].addView(bellIcon[i], new FrameLayout.LayoutParams(Ui.ipx(26), Ui.ipx(26), Gravity.CENTER));

        r.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
        r.addView(rowStatus[i], gap(new LinearLayout.LayoutParams(-2, -2)));
        r.addView(rowTime[i], gap(new LinearLayout.LayoutParams(-2, -2)));
        r.addView(bell[i], gap(new LinearLayout.LayoutParams(Ui.ipx(56), Ui.ipx(56))));
        b.addView(r, new FrameLayout.LayoutParams(-1, -1));
        b.setLook(f -> paintRow(i));
        // Sunrise is a marker, not a prayer: it has no adhan, so no bell either.
        boolean hasBell = i != PrayerDay.SUNRISE;
        bell[i].setVisibility(hasBell ? View.VISIBLE : View.INVISIBLE);
        b.setOnClickListener(v -> {
            if (!hasBell) return;
            openChooser(rowName[i].getText() + t.sep() + time(day.times[i], 1f), t.soundWhy(), t.soundChoices(), Prefs.sound(this, i), s -> {
                Prefs.setSound(this, i, s);
                for (int k = 0; k < ROWS; k++) paintRow(k);
            }, null);
        });
        b.setOnFocusChangeListener((v, has) -> {
            if (has) rowHints(i);
        });
        placeTile(b, Tokens.COURT_X, ROW_TOP + i * (ROW_H + ROW_GAP), 620, ROW_H);
        return b;
    }

    private void rowHints(int i) {
        lastRow = i;
        List<String> h = new ArrayList<>();
        if (i != PrayerDay.SUNRISE) h.add(t.hintOk(t.soundFor()));
        h.add(t.hintQibla());
        h.add(t.hintBackHome());
        setHints(hints, h);
    }

    /** The list of sounds over the rows: they step aside, then take focus back where it was. */
    @Override
    void onChooser(boolean open) {
        for (FocusTile b : row) b.setFocusable(!open);
        homePill.setFocusable(!open);
        adhkarPill.setFocusable(!open);
        roomButton.setFocusable(!open);
        if (open) return;
        if (asked == ADHKAR) {
            asked = -1;
            adhkarPill.requestFocus();
            return;
        }
        row[lastRow].requestFocus();
        rowHints(lastRow);
    }

    @Override
    LinearLayout hintLine() {
        return hints;
    }

    private LinearLayout.LayoutParams gap(LinearLayout.LayoutParams lp) {
        lp.setMarginStart(Ui.ipx(20));
        return lp;
    }

    private void buildQibla() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(Ui.ipx(32), Ui.ipx(28), Ui.ipx(32), Ui.ipx(28));
        panel.setBackground(new Glass(Glass.PANEL, Sky.alpha(sky.shade, 0.76f)));

        TextView label = caps(text(ui400, 22, sky.quiet()));
        label.setText(t.qibla());
        dial = new QiblaView(this);
        northLabel = text(ui400, 20, sky.quiet());
        degrees = text(numbers, 64, Tokens.GOLD_400);
        degrees.setTextDirection(View.TEXT_DIRECTION_LTR);
        direction = text(ui400, 24, Tokens.PLASTER_100);
        direction.setGravity(Gravity.CENTER_HORIZONTAL);
        qiblaHint = text(ui400, 20, sky.quiet());
        qiblaHint.setGravity(Gravity.CENTER_HORIZONTAL);

        panel.addView(label, new LinearLayout.LayoutParams(-1, -2));
        for (View v : new View[] {dial, northLabel, degrees, direction, qiblaHint}) {
            LinearLayout.LayoutParams lp = v == dial
                ? new LinearLayout.LayoutParams(Ui.ipx(280), Ui.ipx(280))
                : new LinearLayout.LayoutParams(-2, -2);
            lp.topMargin = Ui.ipx(v == northLabel ? 8 : 14);
            panel.addView(v, lp);
        }
        // CSS line boxes for the single lines; the hint may wrap to two, so its spacing is set directly.
        lineHeight(label, 1.3f);
        lineHeight(northLabel, 1.3f);
        lineHeight(degrees, 1f);
        lineHeight(direction, 1.3f);
        qiblaHint.setIncludeFontPadding(false);
        wrapHeight(qiblaHint, Ui.ipx(20 * 1.4f));
        panel.setClipChildren(false);
        place(panel, QIBLA_X, ROW_TOP, QIBLA_W, QIBLA_H);

        roomButton = new FocusTile(this, 34);
        roomButton.setRest(sky.raised(), sky.line(), 1.5f);
        roomLabel = text(ui400, 22, Tokens.PLASTER_100);
        roomLabel.setGravity(Gravity.CENTER);
        roomButton.addView(roomLabel, new FrameLayout.LayoutParams(-1, -1));
        roomButton.setLook(f -> roomLabel.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100));
        roomButton.setOnClickListener(v -> openPicker());
        roomButton.setOnFocusChangeListener((v, has) -> {
            if (has) {
                List<String> h = new ArrayList<>();
                h.add(t.hintOk(roomLabel.getText().toString()));
                h.add(t.hintTimes());
                setHints(hints, h);
            }
        });
        placeTile(roomButton, QIBLA_X + 36, ROW_TOP + QIBLA_H - 32 - 68, QIBLA_W - 72, 68);
    }

    /** The picker: a dimmed screen with the tip, the value and a preview dial. Keys are handled in dispatchKeyEvent. */
    private void openPicker() {
        int f = facing();
        pickerFacing = f < 0 ? 0 : f;
        pickerPressed = false;
        pickerTouched = f >= 0;
        picker = new FrameLayout(this);
        picker.setBackgroundColor(Tokens.SCRIM_MENU);
        picker.setClickable(true);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(Ui.ipx(56), Ui.ipx(48), Ui.ipx(56), Ui.ipx(48));
        Backdrop.panel(card, sky, rtl);

        TextView title = text(displayBold, 52, Tokens.GOLD_400);
        title.setText(t.roomTitle());
        TextView tip = text(ui400, 26, Tokens.PLASTER_100);
        tip.setText(t.roomTip());
        wrapHeight(tip, Ui.ipx(26 * 1.6f));

        LinearLayout body = new LinearLayout(this);
        body.setGravity(Gravity.CENTER_VERTICAL);
        pickerDial = new QiblaView(this);
        LinearLayout values = new LinearLayout(this);
        values.setOrientation(LinearLayout.VERTICAL);
        pickerValue = text(display, 56, Tokens.PLASTER_100);
        pickerWhere = text(ui400, 28, Tokens.GOLD_200);
        values.setClipChildren(false);
        values.addView(pickerValue);
        values.addView(pickerWhere);
        body.addView(pickerDial, new LinearLayout.LayoutParams(Ui.ipx(240), Ui.ipx(240)));
        LinearLayout.LayoutParams vlp = new LinearLayout.LayoutParams(0, -2, 1);
        vlp.setMarginStart(Ui.ipx(48));
        body.addView(values, vlp);

        TextView keys = pickerKeys = text(ui400, 24, sky.quiet());
        keys.setTextDirection(rtl ? View.TEXT_DIRECTION_RTL : View.TEXT_DIRECTION_LTR);

        card.addView(title);
        card.addView(tip, gapTop(20));
        card.addView(body, gapTop(32));
        card.addView(keys, gapTop(32));
        lineHeight(title, 1.2f);
        lineHeight(pickerValue, 1.1f);

        FrameLayout.LayoutParams clp = new FrameLayout.LayoutParams(Ui.ipx(1100), -2, Gravity.CENTER);
        picker.addView(card, clp);
        root.addView(picker, new FrameLayout.LayoutParams(-1, -1));
        renderPicker();
    }

    private LinearLayout.LayoutParams gapTop(float px) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = Ui.ipx(px);
        return lp;
    }

    private void renderPicker() {
        double relative = ((day.qibla - pickerFacing) % 360 + 360) % 360;
        pickerDial.setNorth((360 - pickerFacing) % 360);
        pickerDial.setBearing(relative);
        // Not a reading yet: the number starts as an example until it is turned to the compass's.
        pickerValue.setText(pickerTouched ? t.bearingLabel(pickerFacing) : t.roomPreview());
        pickerValue.setTextColor(pickerTouched ? Tokens.PLASTER_100 : sky.quiet());
        pickerKeys.setText(t.roomKeys(pickerTouched));
        pickerWhere.setText(pickerTouched ? t.qiblaRelative(relative) : "");
    }

    private void closePicker(boolean save) {
        if (save) setFacing(pickerFacing);
        if (fromSettings) {
            finish();
            return;
        }
        root.removeView(picker);
        picker = null;
        renderMinute(new Date());
        roomButton.requestFocus();
        // Still focused from before the picker, so the focus listener won't run: refresh the hint's wording here.
        List<String> h = new ArrayList<>();
        h.add(t.hintOk(roomLabel.getText().toString()));
        h.add(t.hintTimes());
        setHints(hints, h);
    }

    @Override
    void onTick() {
        render(false);
    }

    /** Every second: countdown and row statuses. Once a minute, or when a prayer time arrives: everything else. */
    private void render(boolean force) {
        Date now = new Date();
        long minute = now.getTime() / 60000;
        boolean arrived = day != null && secondsUntil(day.nextTime, now) == 0;
        if (force || arrived || minute != lastMinute || day == null) {
            lastMinute = minute;
            // At the moment a prayer arrives, look a second ahead so the next one takes over at once.
            day = new PrayerDay(this, arrived ? new Date(now.getTime() + 1000) : now);
            renderMinute(now);
        }
        renderCountdown(day, now, false);
        for (int i = 0; i < ROWS; i++) {
            String status;
            if (state[i] == 1) status = t.rowNow();
            else if (state[i] == 0) status = t.passed(i == PrayerDay.SUNRISE);
            else status = t.in(duration(secondsUntil(day.times[i], now), false));
            rowStatus[i].setText(status);
        }
    }

    private void renderMinute(Date now) {
        readClockFormat();
        Date from = day.times[PrayerDay.SUNRISE], to = day.times[PrayerDay.MAGHRIB];
        boolean up = !now.before(from) && now.before(to);
        ((TallWindow) arch).show(sky, up ? (float) (now.getTime() - from.getTime()) / (to.getTime() - from.getTime()) : -1,
            day.hijriDay, Views.of(this, now));
        // The Hijri date first, as on Home.
        dates.setText(hijri(day) + t.sep() + gregorian(now) + t.sep() + (Prefs.cityConfirmed(this) ? t.city() : t.unconfirmed(t.city())));

        String[] names = t.prayerNames();
        if (day.friday) names[PrayerDay.DHUHR] = t.jumuah();
        archLabel.setText(day.friday && day.nextIndex == PrayerDay.DHUHR ? t.jumuahLabel() : t.nextPrayer());
        archName.setText(t.chip(names[day.nextIndex]));
        archSub.setText(t.methodName(Prefs.method(this)));
        archSub2.setText(t.school(Prefs.madhab(this)));

        for (int i = 0; i < ROWS; i++) {
            state[i] = i == day.nowIndex ? 1 : (i != day.nextIndex && !day.times[i].after(now) ? 0 : 2);
            rowName[i].setText(names[i]);
            rowTime[i].setText(displayTime(day.times[i], 0.55f));
            paintRow(i);
        }

        degrees.setText(t.d(Math.round(day.qibla) + "°"));
        int facing = facing();
        roomLabel.setText(t.roomButton(facing >= 0));
        if (facing < 0) {
            // Room direction unknown: north-up, as in the design.
            dial.setNorth(Double.NaN);
            dial.setBearing(day.qibla);
            northLabel.setText(t.north());
            direction.setText(t.qiblaDirection(day.qibla));
            qiblaHint.setText(t.qiblaHint());
        } else {
            // The top of the dial is the TV, so the needle points the way to turn from the sofa.
            double relative = ((day.qibla - facing) % 360 + 360) % 360;
            dial.setNorth((360 - facing) % 360);
            dial.setBearing(relative);
            northLabel.setText(t.tvMarker());
            direction.setText(t.qiblaRelative(relative));
            qiblaHint.setText(t.facingLine(facing));
        }
    }

    /** The prayer's sound as it will be: silent when every prayer sound is. */
    private int soundOf(int i) {
        return Prefs.silenceAll(this) ? Prefs.SILENT : Prefs.sound(this, i);
    }

    /**
     * Glass focus takes precedence over current, past and upcoming prayer styling.
     */
    private void paintRow(int i) {
        if (rowName[i] == null || bell[i] == null) return;
        boolean focused = row[i] != null && row[i].isFocused();
        int s = state[i];
        int fill = s == 1 ? Tokens.CURRENT_FILL : (s == 0 ? Sky.alpha(sky.card(), 0.6f) : sky.card());
        if (row[i] != null) row[i].setRest(fill, s == 1 ? Tokens.CURRENT_TEXT : sky.line(), s == 1 ? 2 : 1.5f);
        boolean highlighted = focused || s == 1;
        int ink = focused ? Tokens.FOCUS_TEXT : Tokens.CURRENT_TEXT;
        int fg = highlighted ? ink : (s == 0 ? sky.quiet() : Tokens.PLASTER_100);
        for (TextView v : new TextView[] {rowName[i], rowStatus[i], rowTime[i]}) v.setTextColor(fg);
        rowName[i].setTypeface(highlighted ? ui600 : ui400);

        rowSound[i].setText(i == PrayerDay.SUNRISE ? t.sunriseNote() : !Prefs.cityConfirmed(this) ? t.soundWaits()
            : Prefs.silenceAll(this) ? t.silencedAll() : t.sounds()[Prefs.sound(this, i)]);
        rowSound[i].setTextColor(highlighted ? ink : sky.quiet());
        boolean on = soundOf(i) != Prefs.SILENT;
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        if (on) {
            g.setColor(highlighted ? ink : sky.raised());
            bellIcon[i].setColor(focused ? Tokens.FOCUS_FILL : s == 1 ? Tokens.CURRENT_FILL : Tokens.GOLD_400);
            bell[i].setAlpha(1f);
        } else {
            g.setColor(0);
            g.setStroke(Ui.ipx(2), Tokens.BELL_OFF_BORDER);
            bellIcon[i].setColor(highlighted ? ink : sky.quiet());
            bell[i].setAlpha(0.7f);
        }
        bell[i].setBackground(g);
        if (row[i] != null) row[i].setContentDescription(rowName[i].getText() + t.sep() + rowTime[i].getText() + t.sep() + rowSound[i].getText());
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode();
        if (picker != null) return pickerKey(e);
        if (chooser != null) return chooserKey(e);
        if (k == KeyEvent.KEYCODE_BACK) {
            if (e.getAction() == KeyEvent.ACTION_UP) finish();
            return true;
        }
        boolean nav = k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN
            || k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT;
        if (!nav) return super.dispatchKeyEvent(e);
        if (e.getAction() != KeyEvent.ACTION_DOWN) return true;
        // Written for LTR, where the Qibla side is to the right; in Arabic Left/Right swap.
        if (rtl && k == KeyEvent.KEYCODE_DPAD_LEFT) k = KeyEvent.KEYCODE_DPAD_RIGHT;
        else if (rtl && k == KeyEvent.KEYCODE_DPAD_RIGHT) k = KeyEvent.KEYCODE_DPAD_LEFT;
        int from = current();
        int to;
        if (from < 0) to = day.nextIndex;
        else if (from == ADHKAR) to = k == KeyEvent.KEYCODE_DPAD_RIGHT ? HOME : k == KeyEvent.KEYCODE_DPAD_DOWN ? 0 : -1;
        else if (from == ROOM) to = k == KeyEvent.KEYCODE_DPAD_LEFT ? lastRow : (k == KeyEvent.KEYCODE_DPAD_UP ? HOME : -1);
        else if (k == KeyEvent.KEYCODE_DPAD_RIGHT) to = from == HOME ? -1 : ROOM;
        else if (k == KeyEvent.KEYCODE_DPAD_LEFT) to = from == HOME ? ADHKAR : -1;
        else if (from == HOME) to = k == KeyEvent.KEYCODE_DPAD_DOWN ? 0 : -1;
        else if (k == KeyEvent.KEYCODE_DPAD_UP) to = from == 0 ? ADHKAR : from - 1;
        else to = Math.min(ROWS - 1, from + 1);
        if (to == HOME) homePill.requestFocus();
        else if (to == ADHKAR) adhkarPill.requestFocus();
        else if (to == ROOM) roomButton.requestFocus();
        else if (to >= 0) row[to].requestFocus();
        return true;
    }

    /**
     * Picker keys: Right/Left turn by 5° (clockwise is always Right, as on a compass, in either language),
     * Up/Down by 45° to the next whole direction, OK saves, Back cancels.
     */
    private boolean pickerKey(KeyEvent e) {
        int k = e.getKeyCode();
        boolean up = e.getAction() == KeyEvent.ACTION_UP;
        boolean ok = k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER;
        if (k == KeyEvent.KEYCODE_BACK || ok) {
            if (!up) pickerPressed = true;
            else if (pickerPressed && (!ok || pickerTouched)) closePicker(ok);
            return true;
        }
        if (e.getAction() == KeyEvent.ACTION_DOWN) {
            int v = pickerFacing;
            if (k == KeyEvent.KEYCODE_DPAD_RIGHT) v += 5;
            else if (k == KeyEvent.KEYCODE_DPAD_LEFT) v -= 5;
            else if (k == KeyEvent.KEYCODE_DPAD_UP) v = (v / 45 + 1) * 45;
            else if (k == KeyEvent.KEYCODE_DPAD_DOWN) v = ((v + 44) / 45 - 1) * 45;
            if (v != pickerFacing) pickerTouched = true;
            pickerFacing = ((v % 360) + 360) % 360;
            renderPicker();
        }
        return true;
    }

    private int current() {
        View f = getCurrentFocus();
        if (f == homePill) return HOME;
        if (f == adhkarPill) return ADHKAR;
        if (f == roomButton) return ROOM;
        for (int i = 0; i < ROWS; i++) if (row[i] == f) return i;
        return -1;
    }
}
