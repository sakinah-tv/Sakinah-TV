package tv.afnon.home;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import java.util.Date;

/**
 * Watches the clock from the remote buttons service, which the system keeps running whatever app is in front:
 * the reminder before each prayer (Home's own card, or a banner over other apps) and the call screen when the
 * time begins. The banner is an accessibility overlay, so it needs no overlay permission; it never takes focus
 * or touches and hides after 12 s (design/ApproachVideo.dc.html).
 */
final class PrayerWatch {
    private static final long CHECK_MS = 15_000;

    private final AccessibilityService service;
    private final Handler handler = new Handler(Looper.getMainLooper());
    /**
     * "prayer index:time" of the last reminder, call and spoken announcement, so each happens once. Saved, because
     * the system restarts this service (low memory, TCL's background manager) and a fresh one would repeat them.
     */
    private String reminded, called, announced;
    private View banner;
    /** The banner's time is up: it fades, then goes. Anything that needs its place takes it down at once. */
    private final Runnable hide = () -> {
        View was = banner;
        if (was != null) was.animate().alpha(0).setDuration(Tokens.MOTION_OVERLAY_FADE_MS).withEndAction(() -> { if (banner == was) hideBanner(); }).start();
    };

    private final Runnable check = new Runnable() {
        @Override
        public void run() {
            check();
            handler.postDelayed(this, CHECK_MS);
        }
    };

    PrayerWatch(AccessibilityService service) {
        this.service = service;
        reminded = Prefs.of(service).getString("reminded", "");
        called = Prefs.of(service).getString("called", "");
        announced = Prefs.of(service).getString("announced", "");
    }

    void start() {
        handler.removeCallbacks(check);
        handler.post(check);
    }

    void stop() {
        handler.removeCallbacksAndMessages(null);
        hideBanner();
    }

    private void check() {
        Radio.keepPlace();
        PowerManager pm = service.getSystemService(PowerManager.class);
        Date now = new Date();
        boolean asleep = pm != null && !pm.isInteractive();
        // Asleep: nothing to show, unless the radio plays with the screen off (TCL Audio Only); then the call
        // still comes, waking the screen.
        if (asleep && !Radio.on()) return;
        PrayerDay day = new PrayerDay(service, now);

        int call = Reminders.dueCall(service, day, now);
        if (call >= 0) {
            String key = call + ":" + day.times[call].getTime();
            // While Afnon's screensaver runs it wakes itself for the call; open the screen once it has gone.
            if (!key.equals(called) && !AfnonDream.running) {
                called = key;
                Prefs.of(service).edit().putString("called", key).apply();
                openCall(call, day.times[call]);
            }
            return;
        }
        // No call for a prayer whose adhan is off: just say that its time has begun (also with the screen off).
        int quiet = Reminders.dueAnnounce(service, day, now);
        if (quiet >= 0) {
            String key = quiet + ":" + day.times[quiet].getTime();
            if (!key.equals(announced)) {
                announced = key;
                Prefs.of(service).edit().putString("announced", key).apply();
                Announce.now(service, quiet, day.friday);
            }
        }
        if (asleep) return;
        if (Reminders.dueReminder(service, day, now)) {
            String key = day.nextIndex + ":" + day.nextTime.getTime();
            if (key.equals(reminded) || AfnonDream.running) return;
            reminded = key;
            Prefs.of(service).edit().putString("reminded", key).apply();
            if (Reminders.home != null) Reminders.home.showReminder();
            else showBanner(day, now);
            if (Reminders.speaks(service)) Announce.before(service, day.nextIndex, day.friday);
        }
    }

    void openCall(int prayer, Date time) {
        hideBanner();
        wakeScreen();
        Intent i = new Intent(service, NowActivity.class)
            .putExtra("prayer", prayer)
            .putExtra("time", time.getTime())
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            service.startActivity(i);
        } catch (RuntimeException ignored) {
            // Blocked on this firmware; the reminder and Home still show the time.
        }
    }

    /** Turns the screen back on (from TCL Audio Only or sleep) so the call can be seen; a no-op when it is on. */
    private void wakeScreen() {
        PowerManager pm = service.getSystemService(PowerManager.class);
        if (pm == null || pm.isInteractive()) return;
        try {
            @SuppressWarnings("deprecation")
            PowerManager.WakeLock wl = pm.newWakeLock(PowerManager.SCREEN_BRIGHT_WAKE_LOCK
                | PowerManager.ACQUIRE_CAUSES_WAKEUP | PowerManager.ON_AFTER_RELEASE, "afnon:call");
            wl.acquire(5000);
        } catch (RuntimeException ignored) {
            // No wake lock; the call opens when the screen next comes on.
        }
    }

    // ---------------------------------------------------------------- banner

    void showBanner(PrayerDay day, Date now) {
        hideBanner();
        Ui.init(service);
        Text t = Screen.loadText(service);
        // Over other apps too, the banner takes the palette of Settings → Display → Night mode.
        Tokens.use(Prefs.night(service));
        LinearLayout card = new LinearLayout(service);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setLayoutDirection(t.ar ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
        card.setPadding(Ui.ipx(28), Ui.ipx(24), Ui.ipx(28), 0);
        Sky sky = Sky.at(day, now, Occasion.of(day, Prefs.occasions(service)));
        Backdrop.panel(card, sky, t.ar);
        card.setClipToOutline(true);
        card.setClipToPadding(false);
        card.addView(new PrayerNotice(service, t, sky, day, now));

        // The time left before it hides, emptying toward the start side.
        FrameLayout track = new FrameLayout(service);
        track.setBackgroundColor(Tokens.BANNER_TRACK);
        View fill = new View(service);
        fill.setBackgroundColor(Tokens.GOLD_400);
        track.addView(fill, new FrameLayout.LayoutParams(-1, -1));
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(-1, Ui.ipx(6));
        tlp.topMargin = Ui.ipx(18);
        tlp.setMarginStart(-Ui.ipx(28));
        tlp.setMarginEnd(-Ui.ipx(28));
        card.addView(track, tlp);

        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
            Ui.ipx(Tokens.LAYOUT_BANNER_WIDTH), WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        // Top end: the left in Arabic, the right in English.
        lp.gravity = Gravity.TOP | (t.ar ? Gravity.LEFT : Gravity.RIGHT);
        lp.x = Ui.ipx(Tokens.SPACE_SAFE_INLINE);
        lp.y = Ui.ipx(Tokens.SPACE_SAFE_BLOCK);
        WindowManager wm = service.getSystemService(WindowManager.class);
        try {
            wm.addView(card, lp);
        } catch (RuntimeException e) {
            return;
        }
        banner = card;
        fill.post(() -> {
            fill.setPivotX(t.ar ? fill.getWidth() : 0);
            fill.animate().scaleX(0f).setDuration(Tokens.MOTION_BANNER_LIFETIME_MS).setInterpolator(null).start();
        });
        handler.postDelayed(hide, Tokens.MOTION_BANNER_LIFETIME_MS);
    }

    void hideBanner() {
        // A banner shown while another is up would otherwise go with the first one's timer.
        handler.removeCallbacks(hide);
        if (banner == null) return;
        try {
            service.getSystemService(WindowManager.class).removeView(banner);
        } catch (RuntimeException ignored) {
            // Already gone with the service.
        }
        banner = null;
    }

    // ---------------------------------------------------------------- testing

    /**
     * For checking on the TV without waiting for a prayer: the banner (with the spoken reminder, if on), the call
     * screen, or the spoken «حان الآن موعد صلاة …» for the next prayer, after a delay to switch to another app
     * first. From Home: `am start -n tv.afnon.home/.MainActivity --es test banner|call|announce`.
     */
    void test(String kind, long delayMs) {
        handler.postDelayed(() -> {
            Date now = new Date();
            PrayerDay day = new PrayerDay(service, now);
            if ("call".equals(kind)) {
                openCall(day.nextIndex, day.nextTime);
            } else if ("announce".equals(kind)) {
                Announce.now(service, day.nextIndex, day.friday);
            } else {
                showBanner(day, now);
                if (Reminders.speaks(service)) Announce.before(service, day.nextIndex, day.friday);
            }
        }, delayMs);
    }
}
