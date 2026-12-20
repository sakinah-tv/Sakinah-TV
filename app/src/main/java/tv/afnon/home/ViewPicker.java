package tv.afnon.home;

import android.annotation.SuppressLint;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Date;
import java.util.function.Consumer;

/**
 * Settings → Look & language → View in the window: "One each day", then every country as it looks in the window now, in
 * a grid over the screen. OK chooses, Back leaves it as it was. The small pictures are drawn one after another on a
 * worker thread, which stops when the grid closes.
 */
@SuppressLint("ViewConstructor")
final class ViewPicker extends FrameLayout {
    private static final int COLS = 5;
    private static final float X = 96, TOP = 176, GAP = 24, TILE_W = (1920 - 2 * X - (COLS - 1) * GAP) / COLS, PIC_H = 186, TILE_H = PIC_H + 60;

    private final FocusTile[] tiles;
    private final boolean rtl;
    private final Runnable close;
    private volatile boolean closed;

    ViewPicker(Screen s, Sky sky, PrayerDay day, Date now, Consumer<String> pick, Runnable close) {
        super(s);
        rtl = s.rtl;
        this.close = close;
        setClickable(true);
        setClipChildren(false);
        Backdrop.page(this, sky, rtl);
        Text t = s.t;
        TextView title = s.text(s.displayBold, 56, Tokens.PLASTER_100);
        title.setText(t.viewRow());
        LinearLayout head = new LinearLayout(s);
        head.setClipChildren(false);
        head.addView(title);
        Screen.lineHeight(title, 1.15f);
        TextView about = s.text(s.ui400, 24, sky.quiet());
        about.setText(t.viewHelp());
        add(about, X, 124, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        add(head, X, 44, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        String[] ids = Views.all(s);
        String chosen = Prefs.view(s);
        tiles = new FocusTile[ids.length + 1];
        ImageView[] pics = new ImageView[ids.length];
        int focus = 0;
        for (int i = 0; i < tiles.length; i++) {
            String id = i == 0 ? "" : ids[i - 1];
            boolean current = i == 0 ? chosen.isEmpty() : id.equals(chosen);
            if (current) focus = i;
            FocusTile b = tiles[i] = new FocusTile(s, 22);
            b.setFocusScale(1.03f);
            b.setRest(current ? sky.raised() : sky.card(), current ? Tokens.GOLD_400 : sky.line(), current ? 3 : 1.5f);
            LinearLayout col = new LinearLayout(s);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.CENTER);
            TextView name = s.text(current ? s.ui500 : s.ui400, 22, Tokens.PLASTER_100);
            name.setGravity(Gravity.CENTER);
            name.setSingleLine(true);
            if (i == 0) {
                Icon icon = new Icon(s, Icon.GLOBE, 1.4f);
                name.setText(t.viewDaily());
                col.addView(icon, new LinearLayout.LayoutParams(Ui.ipx(64), Ui.ipx(64)));
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                lp.topMargin = Ui.ipx(20);
                col.addView(name, lp);
                b.setLook(f -> {
                    name.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100);
                    icon.setColor(f ? Tokens.FOCUS_TEXT : Tokens.GOLD_400);
                });
            } else {
                name.setText(t.place(Views.city(s, t, id), Views.country(s, t, id)));
                ImageView pic = pics[i - 1] = new ImageView(s);
                pic.setScaleType(ImageView.ScaleType.FIT_XY);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, 0, 1);
                lp.setMargins(Ui.ipx(10), Ui.ipx(10), Ui.ipx(10), 0);
                col.addView(pic, lp);
                col.addView(name, new LinearLayout.LayoutParams(-1, Ui.ipx(54)));
                b.setLook(f -> name.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100));
            }
            b.addView(col, new LayoutParams(-1, -1));
            // The saved one keeps its tick while focus is elsewhere.
            if (current) {
                TextView tick = s.text(s.ui600, 22, Tokens.CARD_TEXT);
                tick.setText("✓  " + t.viewSaved());
                tick.setPadding(Ui.ipx(16), Ui.ipx(4), Ui.ipx(16), Ui.ipx(4));
                android.graphics.drawable.GradientDrawable badge = new android.graphics.drawable.GradientDrawable();
                badge.setCornerRadius(Ui.px(20));
                badge.setColor(Tokens.CARD_FILL);
                tick.setBackground(badge);
                LayoutParams tlp = new LayoutParams(-2, -2, Gravity.TOP | Gravity.START);
                tlp.setMargins(Ui.ipx(18), Ui.ipx(18), Ui.ipx(18), 0);
                b.addView(tick, tlp);
                b.setSelected(true);
            }
            b.setContentDescription(name.getText() + (current ? t.sep() + t.chosen() : ""));
            b.setOnClickListener(v -> {
                pick.accept(id);
                done();
            });
            float r = FocusTile.REACH;
            add(b, X + i % COLS * (TILE_W + GAP) - r, TOP + i / COLS * (TILE_H + GAP) - r, TILE_W + 2 * r, TILE_H + 2 * r);
        }

        LinearLayout hints = new LinearLayout(s);
        s.setHints(hints, java.util.Arrays.asList(t.hintArrows(), t.hintChoose(), t.hintBackCancel()));
        add(hints, X, 1012, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        FocusTile start = tiles[focus];
        post(start::requestFocus);

        new Thread(() -> {
            int w = Ui.ipx(TILE_W - 20), h = Ui.ipx(PIC_H - 4);
            for (int i = 0; i < ids.length && !closed; i++) {
                Bitmap b;
                try {
                    b = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                } catch (OutOfMemoryError e) {
                    return;   // names alone
                }
                Vista.card(getContext(), new Canvas(b), w, h, sky, ids[i]);
                ImageView pic = pics[i];
                post(() -> {
                    pic.setImageBitmap(b);
                    pic.setAlpha(0f);
                    pic.animate().alpha(1).setDuration(Tokens.MOTION_OVERLAY_FADE_MS).start();
                });
            }
        }, "views").start();
    }

    private void add(View v, float x, float y, float w, float h) {
        LayoutParams lp = new LayoutParams(Screen.size(w), Screen.size(h), Gravity.TOP | Gravity.START);
        lp.setMarginStart(Ui.ipx(x));
        lp.topMargin = Ui.ipx(y);
        addView(v, lp);
    }

    private void done() {
        closed = true;
        close.run();
    }

    @Override
    protected void onDetachedFromWindow() {
        closed = true;
        super.onDetachedFromWindow();
    }

    /** Every key while the grid is open. */
    boolean key(KeyEvent e) {
        int k = e.getKeyCode();
        boolean down = e.getAction() == KeyEvent.ACTION_DOWN;
        if (k == KeyEvent.KEYCODE_BACK) {
            if (!down) done();
            return true;
        }
        int at = 0;
        for (int i = 0; i < tiles.length; i++) if (tiles[i].isFocused()) at = i;
        if (Screen.isOk(k)) {
            if (down && e.getRepeatCount() == 0) tiles[at].performClick();
            return true;
        }
        int to = at;
        switch (k) {
            case KeyEvent.KEYCODE_DPAD_UP: to = at - COLS; break;
            case KeyEvent.KEYCODE_DPAD_DOWN: to = at + COLS; break;
            case KeyEvent.KEYCODE_DPAD_LEFT:
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                to = at + ((k == KeyEvent.KEYCODE_DPAD_RIGHT) != rtl ? 1 : -1);
                if (to < 0 || to / COLS != at / COLS) to = at;
                break;
            default: return false;
        }
        if (down && to >= 0 && to < tiles.length) tiles[to].requestFocus();
        return true;
    }
}
