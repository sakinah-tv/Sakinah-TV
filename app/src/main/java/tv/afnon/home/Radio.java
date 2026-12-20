package tv.afnon.home;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.audiofx.Visualizer;
import android.net.wifi.WifiManager;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;

import java.util.ArrayList;
import java.util.List;

/**
 * Quran radio, streamed live: Cairo's إذاعة القرآن الكريم (98.2 FM) by default, or another station from
 * {@link #STATIONS} (Settings → Radio). One player for the whole app: Home's Radio and Quran cards share it,
 * the screensaver shows it, and opening another app stops it. The Quran card also plays one surah after another
 * ({@link Surahs}), which, unlike a live stream, keeps its place.
 *
 * <p>Sound: it takes the audio focus, so another app playing sound stops it; the call to prayer takes the focus
 * for a while, which pauses it, and it comes back afterwards (Settings → Radio). A dropped stream reconnects.
 *
 * <p>Standby: while it plays, the TV's "put to sleep" timer is turned off, so the screensaver can run (and dim
 * the screen) without the TV switching itself off mid-recitation; the timer is put back when the radio stops.
 */
final class Radio {
    static final class Station {
        final String id, ar, en, whereAr, whereEn, url;
        /** A reciter's around-the-clock channel rather than a broadcast station. */
        final boolean reciter;
        /** The surah this is, from {@link Surahs}; 0 for anything live. */
        final int surah;

        Station(String id, String ar, String en, String whereAr, String whereEn, String url, boolean reciter) {
            this(id, ar, en, whereAr, whereEn, url, reciter, 0);
        }

        Station(String id, String ar, String en, String whereAr, String whereEn, String url, int surah) {
            this(id, ar, en, whereAr, whereEn, url, true, surah);
        }

        private Station(String id, String ar, String en, String whereAr, String whereEn, String url, boolean reciter, int surah) {
            this.id = id;
            this.ar = ar;
            this.en = en;
            this.whereAr = whereAr;
            this.whereEn = whereEn;
            this.url = url;
            this.reciter = reciter;
            this.surah = surah;
        }

        /** A live MP3 whose bitrate changes all the time, which some TVs never start by themselves ({@link LiveMp3}). */
        boolean variable() {
            return id.equals("cairo");
        }

        static Station reciter(String id, String ar, String en) {
            return new Station(id, ar, en, "تلاوة على مدار الساعة", "Recitation, around the clock",
                "https://backup.qurango.net/radio/" + id, true);
        }
    }

    private static final String QURAN_AR = "إذاعة القرآن الكريم", QURAN_EN = "Holy Quran Radio";

    /**
     * Each station's own stream, the one its website or official player uses. All https except radiojar, which
     * redirects to plain http (allowed in network_security.xml). Qatar, Jordan and the Saudi ones are HLS; the rest
     * MP3 or AAC.
     * Reciters are mp3quran.net's 24/7 channels (its API: mp3quran.net/api/v3/radios), MP3 at 128 kbps.
     */
    static final Station[] STATIONS = {
        new Station("cairo", QURAN_AR, QURAN_EN, "القاهرة · 98٫2 إف إم", "Cairo · 98.2 FM",
            "https://stream.radiojar.com/8s5u5tpdtwzuv", false),
        new Station("nablus", QURAN_AR, QURAN_EN, "نابلس", "Nablus", "https://quran-radio.org:8899/;", false),
        new Station("shabab", "شباب إف إم · قرآن", "Shabab FM Quran", "نابلس", "Nablus",
            "https://streaming.zaytonatube.com/ShababFM.aac", false),
        new Station("qatar", QURAN_AR, QURAN_EN, "قطر", "Qatar",
            "https://live.kwikmotion.com/qmcquranradiolive/quranradio/playlist.m3u8", false),
        new Station("qatar2", QURAN_AR + " 2", QURAN_EN + " 2", "قطر", "Qatar",
            "https://live.kwikmotion.com/qmcquranradio2live/quranradio2/playlist.m3u8", false),
        // ayn.om/live/164, Mangomolo HLS.
        new Station("oman", QURAN_AR, QURAN_EN, "سلطنة عُمان · مسقط", "Oman · Muscat",
            "https://partwota.cdn.mgmlcdn.com/quranrdoorg/quranrdo.stream_aac/chunklist.m3u8", false),
        new Station("jordan", QURAN_AR, QURAN_EN, "الأردن", "Jordan",
            "https://jrtv-live.ercdn.net/jrradio/quranradio.m3u8", false),
        // The Saudi Broadcasting Authority's own audio streams, as Saudi Radio+ (radioplus.sba.sa) plays them:
        // HLS, AAC at about 192 kbps, no token.
        new Station("ksa_quran", QURAN_AR, QURAN_EN, "السعودية", "Saudi Arabia",
            "https://live.kwikmotion.com/sbrksaquranradiolive/ksaquranradio/playlist.m3u8", false),
        new Station("ksa_nida", "إذاعة نداء الإسلام", "Nida Al-Islam Radio", "السعودية", "Saudi Arabia",
            "https://live.kwikmotion.com/sbrksanedaradiolive/ksanedaradio/playlist.m3u8", false),
        // Not Sharjah: its audio stream is raw ADTS AAC, which MediaPlayer's AACExtractor scans to the end before
        // playing, so a live one never starts; its official HLS is 1080p video.
        Station.reciter("mishary_alafasi", "مشاري العفاسي", "Mishary Alafasy"),
        Station.reciter("abdulbasit_abdulsamad", "عبد الباسط عبد الصمد", "Abdul Basit Abdul Samad"),
        Station.reciter("mohammed_siddiq_alminshawi", "محمد صديق المنشاوي", "Mohamed Siddiq Al-Minshawi"),
        Station.reciter("mahmoud_khalil_alhussary", "محمود خليل الحصري", "Mahmoud Khalil Al-Husary"),
        Station.reciter("maher", "ماهر المعيقلي", "Maher Al-Muaiqly"),
        Station.reciter("saad_alghamdi", "سعد الغامدي", "Saad Al-Ghamdi"),
        Station.reciter("abdulrahman_alsudaes", "عبد الرحمن السديس", "Abdul Rahman Al-Sudais"),
        Station.reciter("yasser_aldosari", "ياسر الدوسري", "Yasser Al-Dosari"),
        Station.reciter("nasser_alqatami", "ناصر القطامي", "Nasser Al-Qatami"),
        Station.reciter("mohammad_rashad_alshareef", "محمد رشاد الشريف", "Mohammad Rashad Al-Shareef"),
    };

    static Station station(Context c) {
        String id = Prefs.of(c).getString("station", "cairo");
        if (id.equals(Surahs.ID)) return Surahs.chosen(c);
        for (Station s : STATIONS) if (s.id.equals(id)) return s;
        return STATIONS[0];
    }

    private static String choiceKey(boolean reciter) {
        return reciter ? "last_reciter" : "last_broadcast";
    }

    /** The old single station preference also seeds the matching card on upgrade. */
    static Station choice(Context c, boolean reciter) {
        String id = Prefs.of(c).getString(choiceKey(reciter), station(c).id);
        if (reciter && id.equals(Surahs.ID)) return Surahs.chosen(c);
        Station first = null;
        for (Station s : STATIONS) {
            if (s.reciter != reciter) continue;
            if (s.id.equals(id)) return s;
            if (first == null) first = s;
        }
        return first;
    }

    static boolean active(Context c, boolean reciter) {
        return wanted && station(c).reciter == reciter;
    }

    /** Changing the idle card's selection leaves the other card playing. */
    static void remember(Context c, Station s) {
        if (!active(c, !s.reciter)) {
            switchTo(c, s);
            return;
        }
        if (s.surah > 0 && !s.url.equals(Surahs.chosen(c).url)) Surahs.choose(c, s);
        Prefs.of(c).edit().putString(choiceKey(s.reciter), s.id).apply();
    }

    /** A surah picked to be heard now, from its beginning, even when it is the one playing or left halfway. */
    static void recite(Context c, Station s) {
        if (wanted) release();
        Surahs.choose(c, s);
        setStation(c, s);
        if (!wanted) start(c);
        else if (state != PAUSED) {
            failures = 0;
            connect();
        }
    }

    private static void setStation(Context c, Station s) {
        Station previous = station(c);
        Prefs.of(c).edit().putString(choiceKey(previous.reciter), previous.id)
            .putString(choiceKey(s.reciter), s.id).putString("station", s.id).apply();
    }

    static void switchTo(Context c, Station s) {
        boolean other = !station(c).url.equals(s.url);
        // Before anything is written: the surah playing now keeps its place.
        if (wanted && other) release();
        if (s.surah > 0 && !s.url.equals(Surahs.chosen(c).url)) Surahs.choose(c, s);
        setStation(c, s);
        if (wanted && other && state != PAUSED) {
            failures = 0;
            connect();
        }
    }

    static void play(Context c, boolean reciter) {
        switchTo(c, choice(c, reciter));
        start(c);
    }

    static void toggle(Context c, boolean reciter) {
        if (active(c, reciter)) stop();
        else play(c, reciter);
    }

    static final int OFF = 0, CONNECTING = 1, PLAYING = 2, RETRYING = 3, PAUSED = 4;
    static final int BANDS = 5;
    /** Less than this from where a surah began or ends is its beginning or its end. */
    private static final int NEAR_MS = 4000;

    interface Listener {
        void onRadio(int state);
    }

    private static final Handler handler = new Handler(Looper.getMainLooper());
    private static final List<Listener> listeners = new ArrayList<>();
    private static Context app;
    private static MediaPlayer player;
    /** What the player reads, when it can't read the station's address itself. */
    private static LiveMp3 live;
    private static Visualizer visualizer;
    private static AudioFocusRequest focus;
    private static WifiManager.WifiLock wifiLock;
    private static int state = OFF, failures;
    /** Where in the surah this connection began. */
    private static int from;
    /** The listener asked for it; stays true through reconnects and the adhan's pause. */
    private static boolean wanted;
    /** Lowered under a short sound (a spoken reminder, an adhan being tried in Settings) until it ends. */
    private static boolean ducked;
    private static final float DUCK_VOLUME = 0.15f;

    /** Loudness per band, 0..1, from the stream itself; empty when the visualizer isn't allowed. */
    static final float[] levels = new float[BANDS];
    static volatile boolean measured;

    private static final Runnable reconnect = Radio::connect;
    /** A station that neither starts nor fails would stay on "connecting" for good. */
    private static final long START_LIMIT_MS = 30_000;
    private static final Runnable tooLong = Radio::retry;

    // Give the next in-app screen time to resume. Remote shortcuts also leave the launcher,
    // even on TVs where the accessibility service is off and the next app never requests audio.
    private static final Runnable stopInBackground = () -> {
        if (!wanted || AfnonDream.running) return;
        PowerManager power = app.getSystemService(PowerManager.class);
        if (power == null || power.isInteractive()) stop();
    };

    static void screenResumed() {
        handler.removeCallbacks(stopInBackground);
    }

    static void screenPaused() {
        if (wanted) handler.postDelayed(stopInBackground, 700);
    }

    private Radio() {}

    static int state() {
        return state;
    }

    /** On as far as the listener is concerned: playing, connecting, retrying or paused for the adhan. */
    static boolean on() {
        return wanted;
    }

    static void toggle(Context c) {
        if (wanted) stop();
        else start(c);
    }

    static void start(Context c) {
        app = c.getApplicationContext();
        if (wanted) return;
        wanted = true;
        failures = 0;
        keepAwake(true);
        AudioManager am = app.getSystemService(AudioManager.class);
        focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(attributes())
            .setOnAudioFocusChangeListener(Radio::onFocus, handler)
            .build();
        if (am != null) am.requestAudioFocus(focus);
        connect();
    }

    static void stop() {
        handler.removeCallbacks(stopInBackground);
        wanted = false;
        ducked = false;
        release();
        if (app != null) {
            AudioManager am = app.getSystemService(AudioManager.class);
            if (am != null && focus != null) am.abandonAudioFocusRequest(focus);
            keepAwake(false);
        }
        focus = null;
        set(OFF);
    }

    static void listen(Listener l) {
        if (!listeners.contains(l)) listeners.add(l);
    }

    static void unlisten(Listener l) {
        listeners.remove(l);
    }

    // ---------------------------------------------------------------- playing

    private static void connect() {
        handler.removeCallbacks(reconnect);
        if (!wanted || app == null) return;
        release();
        set(failures == 0 ? CONNECTING : RETRYING);
        MediaPlayer mp = new MediaPlayer();
        player = mp;
        mp.setAudioAttributes(attributes());
        mp.setWakeMode(app, PowerManager.PARTIAL_WAKE_LOCK);
        mp.setOnPreparedListener(p -> {
            if (p != player) return;
            handler.removeCallbacks(tooLong);
            if (live != null) live.ready();
            failures = 0;
            volume(p);
            from = station(app).surah > 0 ? Surahs.place(app) : 0;
            if (from > 0) p.seekTo(from);
            p.start();
            startVisualizer(p);
            // It has failed to attach once right after start; one more try a moment later.
            if (!measured) handler.postDelayed(() -> { if (p == player && !measured) startVisualizer(p); }, 2000);
            set(PLAYING);
        });
        mp.setOnErrorListener((p, what, extra) -> {
            if (p == player) retry();
            return true;
        });
        mp.setOnCompletionListener(p -> { if (p == player) ended(p); });
        try {
            Station s = station(app);
            if (s.variable()) mp.setDataSource(live = new LiveMp3(s.url));
            else mp.setDataSource(s.url);
            mp.prepareAsync();
            handler.postDelayed(tooLong, START_LIMIT_MS);
        } catch (Exception e) {
            retry();
        }
    }

    /**
     * A live stream never completes; if it does, the connection dropped. A surah that did end is followed by the
     * next one, and An-Nas by silence.
     */
    private static void ended(MediaPlayer p) {
        Station s = station(app);
        int at = p.getCurrentPosition();
        if (s.surah == 0 || (p.getDuration() - at > NEAR_MS && at - from > NEAR_MS)) {
            retry();
            return;
        }
        release();
        Surahs.choose(app, Surahs.station(s.surah == Surahs.COUNT ? 1 : s.surah + 1, Surahs.reciter(app)));
        if (s.surah == Surahs.COUNT) stop();
        else {
            failures = 0;
            connect();
        }
    }

    /** The surah playing is remembered with its place: as it stops, and by {@link PrayerWatch}'s timer until then. */
    static void keepPlace() {
        if (player == null || state != PLAYING || app == null || station(app).surah == 0) return;
        try {
            int at = player.getCurrentPosition();
            if (at > NEAR_MS) Surahs.keepPlace(app, at);
        } catch (IllegalStateException ignored) {
            // It failed meanwhile; the last place stands.
        }
    }

    /** Waits a little longer each time (3 s, 6 s … up to 30 s) and tries again, for as long as it is wanted. */
    private static void retry() {
        release();
        if (!wanted) return;
        failures++;
        set(RETRYING);
        handler.postDelayed(reconnect, Math.min(30_000L, 3_000L * failures));
    }

    private static void release() {
        handler.removeCallbacks(reconnect);
        handler.removeCallbacks(tooLong);
        if (live != null) live.close();
        live = null;
        keepPlace();
        stopVisualizer();
        if (player != null) {
            MediaPlayer p = player;
            player = null;
            // reset() waits for a stream that is still connecting, up to several seconds, so it runs off the main
            // thread. Its callbacks are ignored: they check p == player.
            new Thread(() -> {
                try {
                    p.reset();
                    p.release();
                } catch (RuntimeException ignored) {
                    // Already gone.
                }
            }, "radio-release").start();
        }
    }

    private static void volume(MediaPlayer p) {
        float v = ducked ? DUCK_VOLUME : 1f;
        p.setVolume(v, v);
    }

    /** Android lowers other apps' sound by itself, but never speech, nor one sound of an app under another of its own. */
    private static void duck(boolean on) {
        if (ducked == on) return;
        ducked = on;
        if (player != null) volume(player);
    }

    private static AudioAttributes attributes() {
        return new AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
            .build();
    }

    private static void onFocus(int change) {
        switch (change) {
            case AudioManager.AUDIOFOCUS_LOSS:
                // Another app is playing sound now (a video, music): the radio steps aside for good.
                stop();
                break;
            case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT:
                // The call to prayer. A live stream can't pause, so drop it and reconnect afterwards.
                duck(false);
                if (wanted) {
                    release();
                    set(PAUSED);
                }
                break;
            case AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK:
                duck(true);
                break;
            case AudioManager.AUDIOFOCUS_GAIN:
                duck(false);
                if (state == PAUSED) {
                    if (Prefs.radioResume(app)) {
                        failures = 0;
                        connect();
                    } else {
                        stop();
                    }
                }
                break;
            default:
                break;
        }
    }

    private static void set(int s) {
        state = s;
        if (s != PLAYING) java.util.Arrays.fill(levels, 0f);
        for (Listener l : new ArrayList<>(listeners)) l.onRadio(s);
    }

    // ---------------------------------------------------------------- keeping the TV on

    /**
     * While the radio plays, the TV must not switch itself off: the "put to sleep" timer (secure sleep_timeout)
     * is set to never, and put back afterwards. The screensaver still starts as usual. Also keeps Wi-Fi awake.
     */
    private static void keepAwake(boolean on) {
        if (app == null) return;
        try {
            if (on) {
                int now = Settings.Secure.getInt(app.getContentResolver(), "sleep_timeout", -1);
                if (now != -1) {
                    Prefs.of(app).edit().putInt("sleep_saved", now).apply();
                    Settings.Secure.putInt(app.getContentResolver(), "sleep_timeout", -1);
                }
            } else {
                restoreSleep(app);
            }
        } catch (SecurityException ignored) {
            // No WRITE_SECURE_SETTINGS grant: the TV's own timer stays, and may stop a long session.
        }
        WifiManager wm = app.getSystemService(WifiManager.class);
        if (on && wm != null && wifiLock == null) {
            wifiLock = wm.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "afnon:radio");
            wifiLock.setReferenceCounted(false);
            wifiLock.acquire();
        } else if (!on && wifiLock != null) {
            wifiLock.release();
            wifiLock = null;
        }
    }

    /** Puts the TV's sleep timer back if the radio left it off (also on start, after a crash or reboot). */
    static void restoreSleep(Context c) {
        if (wanted) return;
        int saved = Prefs.of(c).getInt("sleep_saved", Integer.MIN_VALUE);
        if (saved == Integer.MIN_VALUE) return;
        try {
            Settings.Secure.putInt(c.getContentResolver(), "sleep_timeout", saved);
            Prefs.of(c).edit().remove("sleep_saved").apply();
        } catch (SecurityException ignored) {
            // No grant; nothing was changed either.
        }
    }

    // ---------------------------------------------------------------- the bars

    /** The live loudness for the bars. Needs optional RECORD_AUDIO; without it the bars just breathe. */
    static void refreshVisualizer() {
        if (player != null && state() == PLAYING && !measured) startVisualizer(player);
    }

    private static void startVisualizer(MediaPlayer p) {
        stopVisualizer();
        if (app.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) return;
        try {
            Visualizer v = new Visualizer(p.getAudioSessionId());
            int[] range = Visualizer.getCaptureSizeRange();
            v.setCaptureSize(Math.max(range[0], Math.min(256, range[1])));
            v.setDataCaptureListener(new Visualizer.OnDataCaptureListener() {
                @Override
                public void onWaveFormDataCapture(Visualizer vis, byte[] wave, int rate) {
                }

                @Override
                public void onFftDataCapture(Visualizer vis, byte[] fft, int rate) {
                    bands(fft);
                }
            }, Math.min(Visualizer.getMaxCaptureRate(), 20_000), false, true);
            int enabled = v.setEnabled(true);
            visualizer = v;
            measured = enabled == Visualizer.SUCCESS;
            Prefs.of(app).edit().putString("radio_viz", "session " + p.getAudioSessionId() + " enabled " + enabled).apply();
        } catch (RuntimeException e) {
            visualizer = null;
            measured = false;
            // Kept for diagnosis: why the bars fell back to breathing.
            Prefs.of(app).edit().putString("radio_viz", String.valueOf(e)).apply();
        }
    }

    private static void stopVisualizer() {
        if (visualizer != null) {
            try {
                visualizer.setEnabled(false);
                visualizer.release();
            } catch (RuntimeException ignored) {
                // Already released with the player.
            }
            visualizer = null;
        }
        measured = false;
    }

    /** FFT bins (about 170 Hz each at 256) grouped where a voice lives, roughly 170 Hz to 7 kHz, log-spaced. */
    private static final int[][] BINS = {{1, 2}, {3, 4}, {5, 8}, {9, 16}, {17, 40}};

    private static final float[] peak = new float[BANDS], floor = new float[BANDS];

    private static void bands(byte[] fft) {
        int n = fft.length / 2;
        for (int b = 0; b < BANDS; b++) {
            float sum = 0;
            int count = 0;
            for (int k = BINS[b][0]; k <= BINS[b][1] && k < n; k++) {
                float re = fft[2 * k], im = fft[2 * k + 1];
                sum += (float) Math.hypot(re, im);
                count++;
            }
            float mag = count == 0 ? 0 : sum / count;
            float db = (float) (20 * Math.log10(1 + mag));
            // Each band tracks its own loud and quiet points (fast to widen, slow to narrow), so the bars use their
            // whole height whatever the station's level or the voice's range.
            if (peak[b] == 0 && floor[b] == 0) { peak[b] = db + 1; floor[b] = db - 1; }
            peak[b] = Math.max(db, peak[b] - 0.06f);
            floor[b] = Math.min(db, floor[b] + 0.03f);
            float level = Math.max(0f, Math.min(1f, (db - floor[b]) / Math.max(8f, peak[b] - floor[b])));
            // Rise at once, fall slowly, so the bars move like a meter rather than flicker.
            levels[b] = Math.max(level, levels[b] * 0.82f);
        }
    }
}
