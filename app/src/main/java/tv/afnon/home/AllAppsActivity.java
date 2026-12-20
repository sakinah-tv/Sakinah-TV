package tv.afnon.home;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.text.TextUtils;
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
 * All apps (design/AllApps.dc.html): five columns, three rows in view, paging a row at a time. The info bar
 * names the focused app. The most used apps come first, as on Home ({@link Usage}). Hold OK on an app the user
 * installed uninstalls it. The chip shows the next prayer and opens Prayer day; Back returns Home.
 */
public class AllAppsActivity extends Screen {

    private static final int COLS = 5, VISIBLE_ROWS = 3;
    private static final float GRID_TOP = 200, TILE_H = 168, GAP = 32;
    private static final int BACK_BTN = -2, CHIP = -3, NONE = -1;

    private final List<FocusTile> tiles = new ArrayList<>();
    private List<String> apps = new ArrayList<>();
    private FocusTile backButton, chip;
    private TextView chipLabel, chipTime, infoName, infoNote, count, range;
    private int topRow;
    /** The column Up and Down keep to, also past a shorter last row; Left and Right move it. */
    private int column;
    private List<String> names = new ArrayList<>(), notes = new ArrayList<>();
    private PrayerDay day;
    private long lastMinute = -1;
    /** The app to focus after a rebuild. */
    private String focusPkg;

    // Hold-OK handling and its menu.
    private FrameLayout menu;
    private final List<FocusTile> menuItems = new ArrayList<>();
    private final List<Runnable> menuActions = new ArrayList<>();
    /** The tile the menu was opened from, focused again when it closes without a change. */
    private int menuFrom;
    /** The app sent to the system uninstaller, checked again when the screen comes back. */
    private String uninstalling;

    @Override
    void build() {
        newRoot();
        Date now = new Date();
        sky = skyAt(new PrayerDay(this, now), now);
        Backdrop.page(root, sky, rtl);
        apps = Apps.sorted(this, t);
        tiles.clear();
        names = new ArrayList<>();
        for (String pkg : apps) names.add(Apps.name(this, t, pkg));
        notes = Apps.twins(this, t, apps, names);

        backButton = new FocusTile(this, 36);
        backButton.setRest(sky.card(), Tokens.LINE_SOFT, 2);
        Icon back = new Icon(this, Icon.BACK, 2f);
        backButton.addView(back, new FrameLayout.LayoutParams(Ui.ipx(32), Ui.ipx(32), Gravity.CENTER));
        backButton.setLook(f -> back.setColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100));
        backButton.setContentDescription(t.back());
        backButton.setOnClickListener(v -> finish());
        backButton.setOnFocusChangeListener((v, has) -> { if (has) info(t.back(), t.hintBackHome()); });
        placeTile(backButton, 96, 56, 72, 72);

        LinearLayout head = new LinearLayout(this);
        head.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = text(displayBold, 64, Tokens.PLASTER_100);
        title.setText(t.allTitle());
        count = text(ui400, 26, sky.quiet());
        count.setText(t.mostUsed());
        head.addView(title);
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(-2, -2);
        clp.setMarginStart(Ui.ipx(28));
        head.addView(count, clp);
        // Amiri's tall letters reach above a 64px line box; let them draw past the 72px row instead of clipping.
        lineHeight(title, 1f);
        head.setClipChildren(false);
        head.setClipToPadding(false);
        place(head, 96 + 72 + 28, 56, ViewGroup.LayoutParams.WRAP_CONTENT, 72);

        chip = new FocusTile(this, 36);
        chip.setRest(0, Tokens.GOLD_400, 2);
        LinearLayout cr = new LinearLayout(this);
        cr.setGravity(Gravity.CENTER_VERTICAL);
        cr.setPadding(Ui.ipx(28), 0, Ui.ipx(28), 0);
        Icon mihrab = new Icon(this, Icon.MIHRAB, 2f);
        chipLabel = text(ui400, 26, Tokens.GOLD_400);
        chipTime = text(display, 32, Tokens.PLASTER_100);
        chipTime.setTextDirection(View.TEXT_DIRECTION_LTR);
        chipTime.setIncludeFontPadding(false);
        cr.addView(mihrab, new LinearLayout.LayoutParams(Ui.ipx(26), Ui.ipx(26)));
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(-2, -2);
        lp1.setMarginStart(Ui.ipx(16));
        cr.addView(chipLabel, lp1);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(-2, -2);
        lp2.setMarginStart(Ui.ipx(16));
        cr.addView(chipTime, lp2);
        chip.addView(cr, new FrameLayout.LayoutParams(-2, -1));
        chip.setLook(f -> {
            chipLabel.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.GOLD_400);
            chipTime.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100);
            mihrab.setColor(f ? Tokens.FOCUS_TEXT : Tokens.GOLD_400);
        });
        chip.setOnClickListener(v -> startActivity(new Intent(this, PrayerDayActivity.class)));
        chip.setOnFocusChangeListener((v, has) -> { if (has) info(t.today(), t.hintOk(t.today())); });
        placeEnd(chip, 96, 56, ViewGroup.LayoutParams.WRAP_CONTENT, 72);

        float w = (1728 - (COLS - 1) * GAP) / COLS;
        for (int i = 0; i < apps.size(); i++) {
            FocusTile tile = appTile(i);
            tiles.add(tile);
            placeTile(tile, 96 + (i % COLS) * (w + GAP), GRID_TOP + (i / COLS) * (TILE_H + GAP), w, TILE_H);
        }

        // Info bar: the focused app on the start side, key hints on the end side.
        FrameLayout bar = new FrameLayout(this);
        bar.setBackground(new Glass(Glass.PANEL, Sky.alpha(sky.shade, 0.76f)));
        bar.setPadding(Ui.ipx(32), Ui.ipx(24), Ui.ipx(32), Ui.ipx(24));
        LinearLayout who = new LinearLayout(this);
        who.setOrientation(LinearLayout.VERTICAL);
        infoName = text(ui500, 30, Tokens.PLASTER_100);
        infoNote = text(ui400, 22, sky.quiet());
        who.addView(infoName);
        who.addView(infoNote);
        ((LinearLayout.LayoutParams) infoNote.getLayoutParams()).topMargin = Ui.ipx(6);
        bar.addView(who, new FrameLayout.LayoutParams(-2, -2, Gravity.START | Gravity.CENTER_VERTICAL));
        LinearLayout keys = new LinearLayout(this);
        List<String> h = new ArrayList<>();
        h.add(t.hintOpen());
        h.add(t.hintBackHome());
        for (int i = 0; i < h.size(); i++) {
            TextView k = text(ui400, 24, sky.quiet());
            k.setText(h.get(i));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            if (i > 0) lp.setMarginStart(Ui.ipx(36));
            keys.addView(k, lp);
        }
        bar.addView(keys, new FrameLayout.LayoutParams(-2, -2, Gravity.END | Gravity.CENTER_VERTICAL));
        place(bar, 96, 830, 1728, ViewGroup.LayoutParams.WRAP_CONTENT);
        range = text(ui400, 22, sky.hint());
        placeEnd(range, 96, 1000, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

        setContentView(root);
        lastMinute = -1;
        onTick();
        int start = focusPkg != null && apps.contains(focusPkg) ? apps.indexOf(focusPkg) : 0;
        focusPkg = null;
        topRow = 0;
        focusTile(start);
    }

    private FocusTile appTile(int i) {
        String pkg = apps.get(i), name = names.get(i), note = notes.get(i);
        FocusTile b = appButton(name, Apps.icon(this, pkg), note);
        b.setRest(Sky.alpha(sky.shade, 0.62f), 0, 0);
        b.setOnClickListener(v -> Apps.launch(this, pkg));
        b.setOnFocusChangeListener((v, has) -> {
            if (has) info(note.isEmpty() ? name : name + t.sep() + note, removable(pkg) ? t.holdUninstall() : t.builtIn());
        });
        return b;
    }

    private void info(String name, String note) {
        infoName.setText(name);
        infoName.setTextDirection(Apps.isLatin(name) ? View.TEXT_DIRECTION_LTR : View.TEXT_DIRECTION_RTL);
        infoNote.setText(note);
    }

    // ---------------------------------------------------------------- live chip

    @Override
    void onTick() {
        Date now = new Date();
        long minute = now.getTime() / 60000;
        if (day == null || minute != lastMinute || secondsUntil(day.nextTime, now) == 0) {
            lastMinute = minute;
            boolean arrived = day != null && secondsUntil(day.nextTime, now) == 0;
            day = new PrayerDay(this, arrived ? new Date(now.getTime() + 1000) : now);
            String[] names = t.prayerNames();
            if (day.friday) names[PrayerDay.DHUHR] = t.jumuah();
            chipLabel.setText(t.chip(names[day.nextIndex]));
        }
        chipTime.setText(t.d(duration(secondsUntil(day.nextTime, now), false)));
    }

    // ---------------------------------------------------------------- focus and paging

    private void focusTile(int i) {
        if (i < 0 || i >= tiles.size()) return;
        focusTile(i, i % COLS);
    }

    private void focusTile(int i, int keep) {
        column = keep;
        int row = i / COLS;
        if (row < topRow) topRow = row;
        else if (row >= topRow + VISIBLE_ROWS) topRow = row - VISIBLE_ROWS + 1;
        float shift = -Ui.px(topRow * (TILE_H + GAP));
        for (int j = 0; j < tiles.size(); j++) {
            int r = j / COLS;
            FocusTile tile = tiles.get(j);
            tile.setTranslationY(shift);
            tile.setVisibility(r >= topRow && r < topRow + VISIBLE_ROWS ? View.VISIBLE : View.INVISIBLE);
        }
        tiles.get(i).requestFocus();
        range.setText(t.range(topRow * COLS + 1, Math.min(tiles.size(), (topRow + VISIBLE_ROWS) * COLS), tiles.size()));
    }

    /** The tile in this row nearest the kept column. */
    private void focusRow(int row) {
        focusTile(Math.min(tiles.size() - 1, row * COLS + column), column);
    }

    private int current() {
        View f = getCurrentFocus();
        if (f == backButton) return BACK_BTN;
        if (f == chip) return CHIP;
        return tiles.indexOf(f);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        if (heldOk(e)) return true;
        if (menu != null) return menuKey(e);
        int k = e.getKeyCode();
        boolean down = e.getAction() == KeyEvent.ACTION_DOWN;
        if (k == KeyEvent.KEYCODE_BACK) {
            if (!down) finish();
            return true;
        }
        if (isOk(k)) {
            int at = current();
            boolean menu = at >= 0 && removable(apps.get(at));
            return holdOk(e, () -> { View f = getCurrentFocus(); if (f != null) f.performClick(); },
                menu ? () -> openMenu(apps.get(at)) : null);
        }
        boolean nav = k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN
            || k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT;
        if (!nav) return super.dispatchKeyEvent(e);
        if (!down) return true;
        // Written for LTR; in Arabic Left/Right swap.
        if (rtl && k == KeyEvent.KEYCODE_DPAD_LEFT) k = KeyEvent.KEYCODE_DPAD_RIGHT;
        else if (rtl && k == KeyEvent.KEYCODE_DPAD_RIGHT) k = KeyEvent.KEYCODE_DPAD_LEFT;
        int from = current();
        if (from == BACK_BTN) {
            if (k == KeyEvent.KEYCODE_DPAD_RIGHT) chip.requestFocus();
            else if (k == KeyEvent.KEYCODE_DPAD_DOWN) focusRow(topRow);
        } else if (from == CHIP) {
            if (k == KeyEvent.KEYCODE_DPAD_LEFT) backButton.requestFocus();
            else if (k == KeyEvent.KEYCODE_DPAD_DOWN) focusRow(topRow);
        } else if (from == NONE) {
            focusTile(0);
        } else {
            int col = from % COLS, row = from / COLS;
            if (k == KeyEvent.KEYCODE_DPAD_LEFT && col > 0) focusTile(from - 1);
            else if (k == KeyEvent.KEYCODE_DPAD_RIGHT && col < COLS - 1 && from + 1 < tiles.size()) focusTile(from + 1);
            else if (k == KeyEvent.KEYCODE_DPAD_DOWN && row < (tiles.size() - 1) / COLS) focusRow(row + 1);
            else if (k == KeyEvent.KEYCODE_DPAD_UP && row > 0) focusRow(row - 1);
            else if (k == KeyEvent.KEYCODE_DPAD_UP) (column < 3 ? backButton : chip).requestFocus();
        }
        return true;
    }

    // ---------------------------------------------------------------- hold-OK menu

    private void openMenu(String pkg) {
        menuFrom = apps.indexOf(pkg);
        menuItems.clear();
        menuActions.clear();
        List<String> labels = new ArrayList<>();
        labels.add(t.uninstall());
        menuActions.add(() -> uninstall(pkg));
        labels.add(t.cancel());
        menuActions.add(null);

        menu = new FrameLayout(this);
        menu.setBackgroundColor(Tokens.SCRIM_MENU);
        menu.setClickable(true);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setClipChildren(false);
        // The focused item's ring reaches past the card's padding.
        card.setClipToPadding(false);
        card.setPadding(Ui.ipx(48), Ui.ipx(40), Ui.ipx(48), Ui.ipx(40));
        Backdrop.panel(card, sky, rtl);
        TextView title = text(displayBold, 48, Tokens.GOLD_400);
        String name = names.get(menuFrom), twin = notes.get(menuFrom);
        title.setText(t.uninstallAsk(name));
        title.setSingleLine(true);
        title.setEllipsize(TextUtils.TruncateAt.END);
        // Which app it is, beyond doubt: its icon, and its package where the name alone could be another's.
        LinearLayout which = new LinearLayout(this);
        which.setGravity(Gravity.CENTER_VERTICAL);
        android.widget.ImageView icon = new android.widget.ImageView(this);
        Apps.showIcon(icon, Apps.icon(this, pkg));
        which.addView(icon, new LinearLayout.LayoutParams(Ui.ipx(84), Ui.ipx(84)));
        LinearLayout words = new LinearLayout(this);
        words.setOrientation(LinearLayout.VERTICAL);
        words.setClipChildren(false);
        words.addView(title, new LinearLayout.LayoutParams(-1, -2));
        lineHeight(title, 1.2f);
        TextView id = text(ui400, 22, sky.quiet());
        id.setText(twin.isEmpty() ? t.uninstallNote() : twin);
        words.addView(id);
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(0, -2, 1);
        wlp.setMarginStart(Ui.ipx(28));
        which.addView(words, wlp);
        card.addView(which);
        for (int i = 0; i < labels.size(); i++) {
            FocusTile item = new FocusTile(this, 36);
            item.setFocusScale(1.04f);
            item.setRest(sky.raised(), 0, 0);
            TextView l = text(ui400, 26, Tokens.PLASTER_100);
            l.setText(labels.get(i));
            l.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
            l.setPadding(Ui.ipx(32), 0, Ui.ipx(32), 0);
            item.addView(l, new FrameLayout.LayoutParams(-1, -1));
            item.setLook(f -> l.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100));
            float r = FocusTile.REACH;
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, Ui.ipx(72 + 2 * r));
            lp.topMargin = Ui.ipx(i == 0 ? 24 - r : 12 - 2 * r);
            card.addView(item, lp);
            menuItems.add(item);
        }
        menu.addView(card, new FrameLayout.LayoutParams(Ui.ipx(820), -2, Gravity.CENTER));
        root.addView(menu, new FrameLayout.LayoutParams(-1, -1));
        menuItems.get(menuItems.size() - 1).requestFocus();   // Cancel: one more press must not remove anything
    }

    private boolean menuKey(KeyEvent e) {
        int k = e.getKeyCode();
        boolean down = e.getAction() == KeyEvent.ACTION_DOWN;
        if (k == KeyEvent.KEYCODE_BACK) {
            if (!down) closeMenu(-1);
            return true;
        }
        if (isOk(k)) {
            if (down) return true;
            closeMenu(menuItems.indexOf(getCurrentFocus()));
            return true;
        }
        if (down && (k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN)) {
            int i = menuItems.indexOf(getCurrentFocus());
            int to = Math.max(0, Math.min(menuItems.size() - 1, i + (k == KeyEvent.KEYCODE_DPAD_UP ? -1 : 1)));
            menuItems.get(to).requestFocus();
        }
        return true;
    }

    /** Runs the chosen action (the last item is Cancel), or just returns focus to the tile. */
    private void closeMenu(int choice) {
        root.removeView(menu);
        menu = null;
        if (choice >= 0 && choice < menuActions.size() - 1) menuActions.get(choice).run();
        else focusTile(menuFrom);
    }

    /** Apps the user installed (or a system app's update); never Afnon itself. */
    private boolean removable(String pkg) {
        if (pkg.equals(getPackageName())) return false;
        try {
            int f = getPackageManager().getApplicationInfo(pkg, 0).flags;
            return (f & ApplicationInfo.FLAG_SYSTEM) == 0 || (f & ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    /** Android's own confirmation dialog does the removal; onResume rebuilds the grid if it went. */
    private void uninstall(String pkg) {
        uninstalling = pkg;
        focusTile(menuFrom);
        try {
            startActivity(new Intent(Intent.ACTION_DELETE, Uri.fromParts("package", pkg, null)));
        } catch (RuntimeException e) {
            uninstalling = null;
        }
    }

    /** Back in front: rebuilt if apps came or went (removed here, or installed from a store), with focus kept. */
    @Override
    protected void onResume() {
        super.onResume();
        if (uninstalling != null) Apps.forget();
        uninstalling = null;
        List<String> now = Apps.installed(this);
        if (now.size() == apps.size() && now.containsAll(apps)) return;
        // The focused app, or the nearest one still there.
        int at = Math.max(0, tiles.indexOf(getCurrentFocus()));
        for (int step = 0; step < apps.size() && focusPkg == null; step++) {
            for (int i : new int[] {at + step, at - step}) {
                if (focusPkg == null && i >= 0 && i < apps.size() && now.contains(apps.get(i))) focusPkg = apps.get(i);
            }
        }
        build();
    }
}
