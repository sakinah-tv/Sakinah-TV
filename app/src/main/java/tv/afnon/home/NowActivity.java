package tv.afnon.home;

import android.graphics.Bitmap;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.TransitionDrawable;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Date;

/**
 * The call to prayer, over whatever was on: the dome round an opening on the day's view, حي على الصلاة, the prayer and
 * its time, and the adhan, which starts by itself (Settings → Adhan). The focused button stops or plays it
 * again; Back or Dismiss closes, and so does leaving the screen. It closes by itself when the adhan ends, or 1, 5 or
 * 10 minutes after it opens (Settings → Adhan & sound → Close the call screen; after the adhan by default). It runs in
 * its own task, so closing returns to the app that was playing.
 */
public class NowActivity extends Screen {

    private int prayer;
    private Date time;
    private FocusTile playButton, dismissButton;
    /** Under the time: why there is no sound, when there is none. And the line under the buttons. */
    private TextView playLabel, why, hint;
    private MediaPlayer player;
    private AudioFocusRequest focus;
    private AdhanVolume volume;
    private boolean started, failed;
    /** When the screen closes by itself (uptime), or 0 when that waits for the adhan's end. */
    private long closesAt;

    private final Runnable autoClose = this::finish;

    @Override
    void build() {
        prayer = getIntent().getIntExtra("prayer", PrayerDay.DHUHR);
        time = new Date(getIntent().getLongExtra("time", System.currentTimeMillis()));
        readClockFormat();
        if (volume == null) volume = new AdhanVolume(getSystemService(AudioManager.class));
        newRoot();
        // The colours of the prayer's own moment, a second in: Maghrib's sky at Maghrib.
        Date at = new Date(time.getTime() + 1000);
        PrayerDay day = new PrayerDay(this, at);
        sky = skyAt(day, at);
        picture(day, at);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER_HORIZONTAL);
        col.setClipChildren(false);

        TextView verse = text(sacred, 50, Tokens.GOLD_400);
        verse.setText("حَيَّ عَلَى الصَّلَاةِ");
        verse.setTextDirection(View.TEXT_DIRECTION_RTL);
        TextView label = caps(text(ui400, 24, Tokens.PLASTER_100));
        label.setText(t.nowLabel());
        String[] names = t.prayerNames();
        if (prayer == PrayerDay.DHUHR && new PrayerDay(this, time).friday) names[PrayerDay.DHUHR] = t.jumuah();
        TextView name = text(displayBold, t.ar ? 120 : 132, Tokens.PLASTER_100);
        name.setText(names[prayer]);
        TextView when = text(numbers, 46, Tokens.GOLD_400);
        when.setText(displayTime(time, 0.5f));
        when.setTextDirection(rtl ? View.TEXT_DIRECTION_RTL : View.TEXT_DIRECTION_LTR);
        why = text(ui500, 26, Tokens.PLASTER_100);
        for (TextView v : new TextView[] {verse, label, name, when, why}) {
            v.setGravity(Gravity.CENTER_HORIZONTAL);
            col.addView(v, new LinearLayout.LayoutParams(-2, -2));
        }
        lineHeight(verse, 1.4f);
        ((LinearLayout.LayoutParams) label.getLayoutParams()).topMargin = Ui.ipx(14);
        lineHeight(name, 1.12f);
        ((LinearLayout.LayoutParams) when.getLayoutParams()).topMargin = Ui.ipx(16);
        lineHeight(when, 1.2f);
        ((LinearLayout.LayoutParams) why.getLayoutParams()).topMargin = Ui.ipx(6);
        why.setVisibility(View.INVISIBLE);
        place(col, Vista.EYE_X - 380, 164, 760, ViewGroup.LayoutParams.WRAP_CONTENT);

        playButton = pill();
        playLabel = (TextView) playButton.getChildAt(0);
        playButton.setOnClickListener(v -> {
            if (player != null) stopAdhan();
            else startAdhan(Math.max(AdhanVolume.ASKED, Prefs.mutedVolume(this)));
            // "When the adhan ends": stopped by hand it ends now, so the silent close takes over; played again,
            // its end closes the screen.
            if (Prefs.callCloseMinutes(this) == 0) scheduleClose();
        });
        dismissButton = pill();
        ((TextView) dismissButton.getChildAt(0)).setText(t.dismiss());
        dismissButton.setOnClickListener(v -> finish());
        placeTile(playButton, 630, 908, 400, 80);
        placeTile(dismissButton, 1060, 908, 230, 80);

        hint = text(ui400, 24, sky.hint());
        hint.setGravity(Gravity.CENTER_HORIZONTAL);
        place(hint, 0, 1008, 1920, ViewGroup.LayoutParams.WRAP_CONTENT);
        setContentView(root);
        updatePlayLabel();
        playButton.requestFocus();

        if (!started) {
            started = true;
            callAdhan();
            scheduleClose();
        }
    }

    /**
     * The auto-close from Settings: so many minutes after the screen opened, or as the adhan ends (the player's
     * completion closes it); with no adhan playing then, after {@link Tokens#MOTION_CALL_SILENT_DISMISS_MS}.
     */
    private void scheduleClose() {
        tick.removeCallbacks(autoClose);
        int minutes = Prefs.callCloseMinutes(this);
        long in = minutes > 0 ? minutes * 60_000L : player == null ? Tokens.MOTION_CALL_SILENT_DISMISS_MS : 0;
        closesAt = in == 0 ? 0 : SystemClock.uptimeMillis() + in;
        if (in > 0) tick.postDelayed(autoClose, in);
        renderHint();
    }

    /** The plain colours at once, then the dome and the day's view as soon as they are drawn. */
    private void picture(PrayerDay day, Date at) {
        Sky colours = sky;
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[] {
            Sky.mix(colours.page[0], colours.shade, 0.5f), Sky.mix(colours.page[1], colours.shade, 0.5f), Sky.mix(colours.page[2], colours.shade, 0.5f)}));
        String view = Views.of(this, at);
        boolean up = !at.before(day.times[PrayerDay.SUNRISE]) && at.before(day.times[PrayerDay.MAGHRIB]);
        FrameLayout into = root;
        new Thread(() -> {
            Bitmap b;
            try {
                b = Vista.eye(this, colours, view, day.hijriDay, up);
            } catch (OutOfMemoryError e) {
                return;   // the plain colours stay
            }
            into.post(() -> {
                TransitionDrawable fade = new TransitionDrawable(new Drawable[] {into.getBackground(), new BitmapDrawable(getResources(), b)});
                into.setBackground(fade);
                fade.startTransition((int) Tokens.MOTION_OVERLAY_FADE_MS);
            });
        }, "call").start();
    }

    /** One of the two buttons under the opening. */
    private FocusTile pill() {
        FocusTile b = new FocusTile(this, 40);
        b.setRest(Sky.alpha(sky.card(), 0.92f), sky.line(), 2);
        TextView v = text(ui500, 28, Tokens.PLASTER_100);
        v.setGravity(Gravity.CENTER);
        b.addView(v, new FrameLayout.LayoutParams(-1, -1));
        b.setLook(f -> v.setTextColor(f ? Tokens.FOCUS_TEXT : Tokens.PLASTER_100));
        return b;
    }

    /** The window itself is see-through, by day or night; the picture covers it. */
    @Override
    int nightTheme() {
        return 0;
    }

    @Override
    void onTick() {
        renderHint();
        // Muted or unmuted with the remote meanwhile.
        if (player == null) updatePlayLabel();
    }

    // ---------------------------------------------------------------- adhan

    /** The adhan by itself: not when every sound is silenced, nor on a muted TV unless Settings says otherwise. */
    private void callAdhan() {
        if (Prefs.silenceAll(this) || Prefs.sound(this, prayer) != Prefs.FULL) return;
        int muted = Prefs.mutedVolume(this);
        if (volume.silent() && muted == 0) return;
        startAdhan(muted);
    }

    /** percent: how loud on a muted TV. */
    private void startAdhan(int percent) {
        stopAdhan();
        AudioManager am = getSystemService(AudioManager.class);
        // Takes the sound from the video underneath, which pauses or ducks until the call is closed.
        focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
            .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).build())
            .build();
        if (am != null) am.requestAudioFocus(focus);
        if (volume.silent()) volume.raise(percent);
        player = Adhans.play(this, Prefs.voice(this, prayer == PrayerDay.FAJR));
        failed = player == null;
        if (failed) {
            stopAdhan();
            failed = true;
        } else {
            player.setOnCompletionListener(mp -> {
                stopAdhan();
                if (Prefs.callCloseMinutes(this) == 0) finish();
            });
            player.setOnErrorListener((mp, what, extra) -> {
                stopAdhan();
                failed = true;
                scheduleClose();
                updatePlayLabel();
                return true;
            });
        }
        updatePlayLabel();
    }

    private void stopAdhan() {
        failed = false;
        Adhans.stop(player);
        player = null;
        AudioManager am = getSystemService(AudioManager.class);
        if (am != null && focus != null) am.abandonAudioFocusRequest(focus);
        focus = null;
        volume.restore();
        updatePlayLabel();
    }

    /** The button, and the reason when nothing is playing though the adhan was due. */
    private void updatePlayLabel() {
        if (playLabel == null) return;
        playLabel.setText(player != null ? t.stop() : failed ? t.retry() : t.play());
        String reason = "";
        if (failed) reason = t.adhanFailed();
        else if (player == null && Prefs.silenceAll(this)) reason = t.silencedAll();
        else if (player == null && volume.silent()) reason = t.mutedTv();
        why.setText(reason);
        why.setVisibility(reason.isEmpty() ? View.INVISIBLE : View.VISIBLE);
        playButton.setContentDescription(playLabel.getText() + (reason.isEmpty() ? "" : t.sep() + reason));
        renderHint();
    }

    /** "Back  Close · closes by itself in 9:41". */
    private void renderHint() {
        if (hint == null) return;
        long left = closesAt == 0 ? -1 : Math.max(0, (closesAt - SystemClock.uptimeMillis() + 999) / 1000);
        hint.setText(t.nowHint(left < 0 ? null : t.d(String.format(java.util.Locale.US, "%d:%02d", left / 60, left % 60))));
    }

    // ---------------------------------------------------------------- keys and lifetime

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode();
        if (k == KeyEvent.KEYCODE_BACK) {
            if (e.getAction() == KeyEvent.ACTION_UP) finish();
            return true;
        }
        if (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT) {
            // The adhan's button is at the start side, in either direction.
            boolean toEnd = (k == KeyEvent.KEYCODE_DPAD_RIGHT) != rtl;
            if (e.getAction() == KeyEvent.ACTION_DOWN) (toEnd ? dismissButton : playButton).requestFocus();
            return true;
        }
        if (k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN) return true;
        return super.dispatchKeyEvent(e);
    }

    /** Leaving the screen (Home, another app) ends the call: no adhan playing behind something else. */
    @Override
    protected void onStop() {
        super.onStop();
        if (!isChangingConfigurations()) finish();
    }

    @Override
    protected void onDestroy() {
        tick.removeCallbacks(autoClose);
        stopAdhan();
        super.onDestroy();
    }
}
