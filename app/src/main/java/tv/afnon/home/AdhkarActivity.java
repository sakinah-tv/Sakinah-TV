package tv.afnon.home;

import android.content.Context;
import android.content.Intent;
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
 * The morning or the evening adhkar, one at a time, large enough to read from the sofa. OK counts: each press is one
 * time said, and the last goes on to the next dhikr. The arrows go back and forth without counting. The place is kept
 * for the day, so the reading can be left and taken up again.
 */
public class AdhkarActivity extends Screen {
    private static final String WHICH = "which";
    private static final float CARD_TOP = 196, CARD_H = 640, PAD_X = 88, PAD_Y = 44;

    static void open(Context c, int which) {
        c.startActivity(new Intent(c, AdhkarActivity.class).putExtra(WHICH, which));
    }

    private int which;
    private List<Adhkar.Dhikr> all;
    /** The one shown (all.size(): the closing words) and how many times it was said. */
    private int at, said;
    /** Finished earlier today: reading them again leaves it so. */
    private boolean done;
    private View[] steps;
    private FocusTile button;
    private Icon tick;
    private TextView position, arabic, translation, source, count;
    private LinearLayout words, hints;

    @Override
    protected void onCreate(android.os.Bundle state) {
        which = getIntent().getIntExtra(WHICH, Adhkar.MORNING);
        all = Adhkar.read(this, which);
        at = Adhkar.place(this, which, new Date());
        done = at == Adhkar.DONE;
        if (done) at = 0;
        if (at >= all.size()) at = 0;
        if (state != null) said = state.getInt("said");
        super.onCreate(state);
    }

    @Override
    protected void onSaveInstanceState(android.os.Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("said", said);
    }

    @Override
    void build() {
        newRoot();
        Date now = new Date();
        sky = skyAt(new PrayerDay(this, now), now);
        Backdrop.page(root, sky, rtl);

        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setClipChildren(false);
        head.setClipToPadding(false);
        TextView title = text(displayBold, 64, Tokens.PLASTER_100);
        title.setText(t.adhkar(which));
        head.addView(title);
        lineHeight(title, 1f);
        place(head, 96, 56, ViewGroup.LayoutParams.WRAP_CONTENT, 72);
        position = text(ui400, 26, sky.quiet());
        placeEnd(position, 96, 78, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        // One mark for each dhikr, filling from the start side.
        LinearLayout line = new LinearLayout(this);
        steps = new View[all.size()];
        for (int i = 0; i < steps.length; i++) {
            steps[i] = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1);
            if (i > 0) lp.setMarginStart(Ui.ipx(10));
            line.addView(steps[i], lp);
        }
        place(line, 96, 156, 1728, 8);

        FrameLayout card = new FrameLayout(this);
        card.setBackground(new Glass(Glass.PANEL, Sky.alpha(sky.shade, 0.76f)));
        card.setPadding(Ui.ipx(PAD_X), Ui.ipx(PAD_Y), Ui.ipx(PAD_X), Ui.ipx(PAD_Y));
        words = new LinearLayout(this);
        words.setOrientation(LinearLayout.VERTICAL);
        words.setGravity(Gravity.CENTER_HORIZONTAL);
        arabic = text(sacred, 60, Tokens.PLASTER_100);
        arabic.setGravity(Gravity.CENTER);
        arabic.setTextDirection(View.TEXT_DIRECTION_RTL);
        arabic.setLineSpacing(0, 1.14f);   // the marks over one line clear the letters under the last
        translation = text(ui400, 28, sky.quiet());
        translation.setGravity(Gravity.CENTER);
        source = text(ui400, 22, Tokens.GOLD_400);
        words.addView(arabic, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams elp = new LinearLayout.LayoutParams(-1, -2);
        elp.topMargin = Ui.ipx(22);
        words.addView(translation, elp);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-2, -2);
        slp.topMargin = Ui.ipx(26);
        words.addView(source, slp);
        card.addView(words, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER));
        place(card, 96, CARD_TOP, 1728, CARD_H);

        button = new FocusTile(this, 44);
        button.setRest(sky.card(), sky.line(), 2);
        button.setFocusScale(1.03f);
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER);
        tick = new Icon(this, Icon.CHECK, 2f);
        count = text(ui500, 30, Tokens.PLASTER_100);
        row.addView(tick, new LinearLayout.LayoutParams(Ui.ipx(34), Ui.ipx(34)));
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-2, -2);
        clp.setMarginStart(Ui.ipx(16));
        row.addView(count, clp);
        button.addView(row, new FrameLayout.LayoutParams(-1, -1));
        button.setLook(f -> {
            count.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100);
            tick.setColor(f ? Tokens.FOCUS_TEXT : Tokens.GOLD_400);
        });
        button.setOnClickListener(v -> say());
        placeTile(button, 960 - 230, 868, 460, 88);

        hints = new LinearLayout(this);
        FrameLayout.LayoutParams hlp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        hlp.topMargin = Ui.ipx(Tokens.LAYOUT_BENTO_HINTS_TOP);
        root.addView(hints, hlp);

        setContentView(root);
        show();
        button.requestFocus();
    }

    @Override
    void onTick() {
        // Nothing here follows the clock.
    }

    /** One more time said; the last of them goes on. */
    private void say() {
        if (at == all.size()) {
            finish();
            return;
        }
        said++;
        if (said >= all.get(at).times) go(at + 1);
        else show();
    }

    private void go(int to) {
        if (to < 0 || to > all.size()) return;
        at = to;
        said = 0;
        if (!done) Adhkar.keepPlace(this, which, new Date(), at == all.size() ? Adhkar.DONE : at);
        show();
        words.setAlpha(0);
        words.animate().alpha(1).setDuration(Tokens.MOTION_OVERLAY_FADE_MS).start();
    }

    private void show() {
        boolean end = at == all.size();
        Adhkar.Dhikr d = end ? null : all.get(at);
        position.setText(end ? "" : t.position(at + 1, all.size()));
        for (int i = 0; i < steps.length; i++) {
            android.graphics.drawable.GradientDrawable g = new android.graphics.drawable.GradientDrawable();
            g.setCornerRadius(Ui.px(4));
            g.setColor(i < at ? Tokens.GOLD_400 : i == at ? Tokens.PLASTER_100 : sky.line());
            steps[i].setBackground(g);
        }
        arabic.setText(end ? t.adhkarClosing() : d.arabic);
        translation.setText(end ? t.adhkarDone(which) : t.latin(d.english, d.spanish, d.french));
        translation.setVisibility(end || !t.ar ? View.VISIBLE : View.GONE);
        source.setText(end ? "" : t.d(t.adhkarSource(d)));
        source.setVisibility(end ? View.GONE : View.VISIBLE);
        fit();
        count.setText(end ? t.dismiss() : d.times == 1 ? t.adhkarNext() : t.adhkarTime(said + 1, d.times));
        button.setContentDescription((end ? "" : d.arabic + t.sep()) + count.getText());
        List<String> h = new ArrayList<>();
        h.add(t.hintOk(end ? t.dismiss() : d.times == 1 ? t.adhkarNext() : t.adhkarCount()));
        h.add(end ? t.hintPrevious() : t.hintTurn());
        h.add(t.hintClose());
        setHints(hints, h);
    }

    /** The largest size at which all of it fits the card, so the short ones read from furthest away. */
    private void fit() {
        int width = View.MeasureSpec.makeMeasureSpec(Ui.ipx(1728 - 2 * PAD_X), View.MeasureSpec.EXACTLY);
        int most = Ui.ipx(CARD_H - 2 * PAD_Y);
        for (float size = 76; size >= 34; size -= 2) {
            arabic.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, Ui.px(size));
            translation.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, Ui.px(Math.max(24, Math.min(30, size / 2))));
            words.measure(width, View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            if (words.getMeasuredHeight() <= most) return;
        }
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode();
        boolean down = e.getAction() == KeyEvent.ACTION_DOWN;
        if (k == KeyEvent.KEYCODE_BACK) {
            if (!down) finish();
            return true;
        }
        // One press, one count: a held OK must not run through them.
        if (isOk(k)) return holdOk(e, this::say, null);
        if (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT) {
            if (down) go(at + ((k == KeyEvent.KEYCODE_DPAD_RIGHT) != rtl ? 1 : -1));
            return true;
        }
        return k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN || super.dispatchKeyEvent(e);
    }
}
