package tv.afnon.home;

import android.app.role.RoleManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Date;

/** A single, skippable setup card. The TV owns all system choices. */
public final class SetupActivity extends Screen {
    static final String SEEN = "setup_seen";
    private static final int CITY = 0, HOME = 1, ALERTS = 2, DONE = 3, MANAGE = 4;
    /** Not now was chosen for the alerts: the row says so instead of asking again. */
    static final String ALERTS_SKIPPED = "alerts_skipped";
    private final FocusTile[] tiles = new FocusTile[4];
    private final TextView[] values = new TextView[3];
    private int current, pending = -1;
    private TextView note;

    static boolean isHome(Context c) {
        Intent home = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
        ResolveInfo result = c.getPackageManager().resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY);
        if (result != null && result.activityInfo != null && c.getPackageName().equals(result.activityInfo.packageName)) return true;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            RoleManager roles = c.getSystemService(RoleManager.class);
            return roles != null && roles.isRoleAvailable(RoleManager.ROLE_HOME) && roles.isRoleHeld(RoleManager.ROLE_HOME);
        }
        return false;
    }

    @Override protected void onCreate(Bundle state) {
        if (state != null) {
            current = state.getInt("current");
            pending = state.getInt("pending", -1);
        } else if (Prefs.of(this).contains("city")) {
            current = nextStep();
        }
        super.onCreate(state);
    }

    /**
     * Setup is over once the city is settled, or put off on purpose. Left any other way (the TV was switched off, Home
     * was pressed) it comes back the next time Sakinah TV is opened.
     */
    private void done() {
        if (Prefs.cityConfirmed(this)) {
            leave();
            return;
        }
        String city = t.city();
        openChooser(t.cityAsk(), t.cityAskWhy(city), new String[] {t.cityUse(city), t.cityChoose(), t.cityLater()}, -1, i -> {
            if (i == 0) {
                Prefs.setCity(this, Prefs.cityIndex(this));
                leave();
            } else if (i == 1) root.post(this::pickCity);
            else leave();
        }, null);
    }

    private void leave() {
        prefs().edit().putBoolean(SEEN, true).apply();
        finish();
    }

    private void pickCity() {
        chooseCity(() -> {
            current = nextStep();
            refresh();
            if (chooser == null) tiles[current].requestFocus();
        });
    }

    @Override protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putInt("current", current);
        state.putInt("pending", pending);
    }

    private int nextStep() {
        if (!isHome(this)) return HOME;
        return RemoteKeys.connected() ? DONE : ALERTS;
    }

    @Override void build() {
        newRoot();
        Date now = new Date();
        sky = skyAt(new PrayerDay(this, now), now);
        Backdrop.page(root, sky, rtl);
        View panel = new View(this);
        panel.setBackground(new Glass(Glass.PANEL, Sky.alpha(sky.shade, 0.81f)));
        place(panel, 304, 102, 1312, 876);
        TextView title = text(displayBold, 56, Tokens.PLASTER_100);
        title.setText(t.welcome());
        LinearLayout head = new LinearLayout(this);
        head.setClipChildren(false);
        head.addView(title);
        lineHeight(title, 1.2f);
        place(head, 376, 158, ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        TextView intro = text(ui400, 25, Tokens.GOLD_400);
        intro.setText(t.setupIntro());
        place(intro, 378, 248, 1164, 56);
        row(CITY, Icon.GLOBE, t.setupCity(), t.cityReason(), this::pickCity);
        row(HOME, Icon.TV, t.setupHome(), t.homeReason(), this::chooseHome);
        row(ALERTS, Icon.BELL, t.setupAlerts(), t.alertReason(), this::chooseAlerts);

        FocusTile done = tiles[DONE] = new FocusTile(this, 40);
        done.setRest(Sky.alpha(sky.raised(), 0.86f), Tokens.GOLD_400_60, 2);
        TextView label = text(ui500, 27, Tokens.PLASTER_100);
        label.setGravity(Gravity.CENTER);
        label.setText(t.setupDone());
        done.addView(label, new FrameLayout.LayoutParams(-1, -1));
        done.setLook(f -> label.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100));
        done.setOnClickListener(v -> done());
        placeTile(done, 376, 782, 1168, 80);
        note = text(ui400, 24, sky.quiet());
        note.setGravity(Gravity.CENTER);
        note.setText(RemoteKeys.twice(this) ? t.twice() : t.setupLater());
        place(note, 368, 882, 1184, 72);
        setContentView(root);
        refresh();
        tiles[current].requestFocus();
    }

    private void row(int i, int kind, String title, String detail, Runnable action) {
        FocusTile tile = tiles[i] = new FocusTile(this, Glass.CELL);
        tile.setFocusScale(Tokens.FOCUS_SCALE_SETTINGS_ROW);
        tile.setRest(Sky.alpha(sky.raised(), 0.58f), 0, 0);
        LinearLayout line = new LinearLayout(this);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setPadding(Ui.ipx(32), 0, Ui.ipx(32), 0);
        Icon icon = new Icon(this, kind, 1.8f);
        line.addView(icon, new LinearLayout.LayoutParams(Ui.ipx(40), Ui.ipx(40)));
        LinearLayout words = new LinearLayout(this);
        words.setOrientation(LinearLayout.VERTICAL);
        words.setPadding(Ui.ipx(26), 0, Ui.ipx(20), 0);
        TextView name = text(ui600, 28, Tokens.PLASTER_100);
        TextView help = text(ui400, 22, sky.quiet());
        name.setText(title);
        help.setText(detail);
        words.addView(name);
        words.addView(help);
        line.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
        TextView value = values[i] = text(ui500, 24, Tokens.GOLD_400);
        value.setMaxWidth(Ui.ipx(320));
        value.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        line.addView(value);
        tile.addView(line, new FrameLayout.LayoutParams(-1, -1));
        tile.setLook(f -> {
            icon.setColor(f ? Tokens.FOCUS_TEXT : Tokens.GOLD_400);
            name.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100);
            help.setTextColor(f ? Tokens.FOCUS_TEXT : sky.quiet());
            value.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.GOLD_400);
        });
        tile.setOnClickListener(v -> action.run());
        placeTile(tile, 376, 322 + i * 144, 1168, 124);
    }

    private void refresh() {
        Prefs.City city = Prefs.city(this);
        String name = t.ar ? city.ar : city.en;
        values[CITY].setText(Prefs.cityConfirmed(this) ? "✓ " + name : t.cityChoose());
        values[HOME].setText(isHome(this) ? t.homeCurrent() : t.setDefault());
        values[ALERTS].setText(alertStatus(this, t));
    }

    private void chooseHome() {
        if (isHome(this)) {
            // Already the Home app: OK opens the TV's list to change it, and focus stays on this row.
            pending = MANAGE;
            if (!openHomeSettings()) note.setText(t.homeUnavailable());
            return;
        }
        pending = HOME;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            RoleManager roles = getSystemService(RoleManager.class);
            if (roles != null && roles.isRoleAvailable(RoleManager.ROLE_HOME)) {
                try {
                    startActivityForResult(roles.createRequestRoleIntent(RoleManager.ROLE_HOME), HOME);
                    return;
                } catch (android.content.ActivityNotFoundException | SecurityException ignored) {
                    // Older TV firmware may only offer the default apps page.
                }
            }
        }
        if (!openHomeSettings()) {
            pending = -1;
            note.setText(t.homeUnavailable());
        }
    }

    private boolean openHomeSettings() {
        return tryLaunch(new Intent(Settings.ACTION_HOME_SETTINGS), new Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS));
    }

    /** Connected, Needs attention (on in the TV's settings, but not running), Skipped or Set up. */
    static String alertStatus(Context c, Text t) {
        return RemoteKeys.connected() ? t.alertsOn() : RemoteKeys.listed(c) ? t.alertsBroken()
            : Prefs.of(c).getBoolean(ALERTS_SKIPPED, false) ? t.alertsSkipped() : t.setupEnable();
    }

    private void chooseAlerts() {
        if (RemoteKeys.connected()) {
            pending = MANAGE;
            if (!openAccessibility()) note.setText(t.settingMissing());
            return;
        }
        promptAlerts(() -> pending = ALERTS, () -> {
            prefs().edit().putBoolean(ALERTS_SKIPPED, true).apply();
            refresh();
            tiles[current = DONE].requestFocus();
        });
    }

    @Override protected void onResume() {
        super.onResume();
        refresh();
        if (pending == HOME || pending == ALERTS) {
            boolean granted = pending == HOME ? isHome(this) : RemoteKeys.connected();
            if (granted) {
                current = pending == HOME && !RemoteKeys.connected() ? ALERTS : DONE;
                note.setText(RemoteKeys.twice(this) ? t.twice() : t.setupLater());
            } else note.setText(pending == HOME ? t.homeSkipped() : t.accessHelp());
            pending = -1;
            if (chooser == null) tiles[current].requestFocus();
        } else if (pending == MANAGE) pending = -1;
    }

    @Override void onTick() {
        // Binding can finish a moment after Settings returns.
        if (RemoteKeys.connected() && !t.alertsOn().contentEquals(values[ALERTS].getText())) {
            values[ALERTS].setText(t.alertsOn());
            note.setText(RemoteKeys.twice(this) ? t.twice() : t.setupLater());
        }
    }

    @Override void onChooser(boolean open) {
        for (FocusTile tile : tiles) tile.setFocusable(!open);
        if (!open) tiles[current].requestFocus();
    }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        if (chooser != null) return chooserKey(e);
        int k = e.getKeyCode();
        if (k == KeyEvent.KEYCODE_BACK) {
            if (e.getAction() == KeyEvent.ACTION_UP) done();
            return true;
        }
        if (k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN) {
            if (e.getAction() == KeyEvent.ACTION_DOWN) {
                current = Math.max(CITY, Math.min(DONE, current + (k == KeyEvent.KEYCODE_DPAD_DOWN ? 1 : -1)));
                tiles[current].requestFocus();
            }
            return true;
        }
        return super.dispatchKeyEvent(e);
    }
}
